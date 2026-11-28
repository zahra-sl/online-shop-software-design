package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;
import org.example.model.Rating;
import org.example.model.Session;
import org.junit.jupiter.api.Test;

class CatalogAndInventoryTest {

    private final TestShop shop = new TestShop();
    private final Product laptop = shop.product("Laptop Pro", "500", 3);
    private final Product book = shop.product("Java Book", "100", 0);
    private final Product hidden = shop.product("Hidden Laptop", "50", 9);

    CatalogAndInventoryTest() {
        shop.products.deactivateProduct(shop.manager, hidden.getId());
    }

    @Test
    void us8OnlyActiveProductsAreListed() {
        assertEquals(List.of(laptop, book), shop.products.getActiveProducts());
    }

    @Test
    void us9InactiveProductCanBeSeenButNotBought() {
        Product seen = shop.products.getProduct(hidden.getId());
        Session customer = shop.customer("ali");

        assertEquals("Hidden Laptop", seen.getName());
        assertThrows(IllegalArgumentException.class, () -> shop.carts.addProduct(
                customer, hidden.getId(), new org.example.model.Quantity(1)));
    }

    @Test
    void us9UnknownProductIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> shop.products.getProduct(404));
    }

    @Test
    void us10SearchIsCaseInsensitiveAndOnlyFindsActiveProducts() {
        assertEquals(List.of(laptop), shop.products.searchProducts("LAPTOP"));
    }

    @Test
    void us10NoMatchGivesAnEmptyListNotAnError() {
        assertTrue(shop.products.searchProducts("nothing-like-this").isEmpty());
    }

    @Test
    void us10TooLongSearchIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                shop.products.searchProducts("x".repeat(101)));
    }

    @Test
    void us11FilterByPriceStockAndRatingOverActiveProducts() {
        assertEquals(List.of(book), shop.products.filterProducts(
                ProductFilter.none().withPriceRange(null, Money.of("100"))));
        assertEquals(List.of(laptop), shop.products.filterProducts(
                ProductFilter.none().onlyInStock()));
        assertTrue(shop.products.filterProducts(
                ProductFilter.none().withMinRating(new Rating(1))).isEmpty());
    }

    @Test
    void us11OnlyExistingCategoriesCanBeSelected() {
        assertThrows(IllegalArgumentException.class, () -> shop.products.getCategory(404));
    }

    @Test
    void us12EverySortOptionWorks() {
        assertEquals(List.of(book, laptop),
                shop.products.getActiveProductsSorted(ProductSortOption.CHEAPEST));
        assertEquals(List.of(laptop, book),
                shop.products.getActiveProductsSorted(ProductSortOption.MOST_EXPENSIVE));
        assertEquals(List.of(book, laptop),
                shop.products.getActiveProductsSorted(ProductSortOption.NEWEST));

        shop.purchase(shop.customer("ali"), laptop);
        assertEquals(laptop,
                shop.products.getActiveProductsSorted(ProductSortOption.MOST_POPULAR).get(0));

        Product rated = shop.product("Rated", "1", 1);
        rated.rate(1, new Rating(5));
        assertEquals(rated,
                shop.products.getActiveProductsSorted(ProductSortOption.HIGHEST_RATED).get(0));
    }

    @Test
    void us13OnlyActiveCategoriesAreListed() {
        assertEquals(List.of(shop.books, shop.empty), shop.products.getActiveCategories());
        assertFalse(shop.products.getActiveCategories().contains(shop.archived));
    }

    @Test
    void us14CategoryProductsAreActiveAndEmptyCategoryGivesEmptyList() {
        assertEquals(List.of(laptop, book),
                shop.products.getActiveProductsInCategory(shop.books.getId()));
        assertTrue(shop.products.getActiveProductsInCategory(shop.empty.getId()).isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
                shop.products.getActiveProductsInCategory(404));
    }

    @Test
    void us28InventoryIncludesInactiveAndIsAlwaysUpToDate() {
        assertEquals(3, shop.inventory.getInventory(shop.manager).size());

        shop.purchase(shop.customer("ali"), laptop);

        assertEquals(2, shop.inventory.getInventory(shop.manager).get(0).getStock());
    }

    @Test
    void us29ManagerChangesStockAndTheChangeIsRecorded() {
        shop.inventory.adjustStock(shop.manager, laptop.getId(), 2);

        assertEquals(5, laptop.getStock());
        assertEquals(1, shop.inventory.getStockHistory(shop.manager, laptop.getId()).size());
    }

    @Test
    void us29StockCannotGoBelowZeroAndProductMustExist() {
        assertThrows(IllegalArgumentException.class, () ->
                shop.inventory.adjustStock(shop.manager, laptop.getId(), -4));
        assertThrows(IllegalArgumentException.class, () ->
                shop.inventory.adjustStock(shop.manager, 404, 1));
        assertEquals(3, laptop.getStock());
    }

    @Test
    void us33InvalidNewProductIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                shop.products.createProduct(shop.manager, shop.details("Name", "1"), -1));
        assertThrows(IllegalArgumentException.class, () -> shop.details(" ", "1"));
        assertThrows(IllegalArgumentException.class, () -> shop.details("Name", "-1"));
    }

    @Test
    void us33NewProductIsShownInTheShop() {
        Product created = shop.product("New", "5", 1);

        assertTrue(shop.products.getActiveProducts().contains(created));
    }

    @Test
    void us34EditChangesDetailsAndRecordsStockChange() {
        shop.products.updateProduct(
                shop.manager, laptop.getId(), shop.details("Laptop Air", "600"), 7);

        assertEquals("Laptop Air", laptop.getName());
        assertEquals(Money.of("600"), laptop.getPrice());
        assertEquals(7, laptop.getStock());
        assertEquals(1, laptop.getStockHistory().size());
    }

    @Test
    void us34FailedEditChangesNothing() {
        assertThrows(IllegalArgumentException.class, () -> shop.products.updateProduct(
                shop.manager, laptop.getId(), shop.details("Changed", "600"), -1));
        assertThrows(IllegalArgumentException.class, () -> shop.products.updateProduct(
                shop.manager, 404, shop.details("Changed", "600"), 1));

        assertEquals("Laptop Pro", laptop.getName());
        assertEquals(3, laptop.getStock());
    }

    @Test
    void managerOnlyOperationsAreRefusedForCustomers() {
        Session customer = shop.customer("ali");
        long id = laptop.getId();

        assertThrows(IllegalStateException.class, () -> shop.inventory.getInventory(customer));
        assertThrows(IllegalStateException.class, () ->
                shop.inventory.adjustStock(customer, id, 1));
        assertThrows(IllegalStateException.class, () ->
                shop.inventory.getStockHistory(customer, id));
        assertThrows(IllegalStateException.class, () ->
                shop.products.createProduct(customer, shop.details("X", "1"), 1));
        assertThrows(IllegalStateException.class, () ->
                shop.products.updateProduct(customer, id, shop.details("X", "1"), 1));
        assertThrows(IllegalStateException.class, () ->
                shop.products.deactivateProduct(customer, id));
        assertThrows(IllegalStateException.class, () -> shop.orders.getAllOrders(customer));
    }

    @Test
    void managerAccessEndsAtLogout() {
        shop.users.logout(shop.manager);

        assertThrows(IllegalStateException.class, () ->
                shop.inventory.getInventory(shop.manager));
    }
}
