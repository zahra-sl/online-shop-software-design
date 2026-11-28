package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProductAndCartTest {

    private static final long MANAGER_ID = 99;

    private final Category books = new Category(1, "Books", true);
    private final Product product = productWithStock(1, 5);

    private Product productWithStock(long id, int stock) {
        ProductDetails details = new ProductDetails(
                "Book " + id, "desc", "Brand", books, Money.of("100"), List.of());
        return new Product(id, details, stock);
    }

    @Test
    void productDetailsRequireNameAndCategory() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductDetails(" ", "", "", books, Money.ZERO, List.of()));
        assertThrows(IllegalArgumentException.class, () ->
                new ProductDetails("Name", "", "", null, Money.ZERO, List.of()));
    }

    @Test
    void newProductCannotHaveNegativeStock() {
        assertThrows(IllegalArgumentException.class, () -> productWithStock(2, -1));
    }

    @Test
    void stockCannotGoBelowZeroAndFailedChangeIsNotRecorded() {
        assertThrows(IllegalArgumentException.class, () -> product.adjustStock(-6, MANAGER_ID));

        assertEquals(5, product.getStock());
        assertTrue(product.getStockHistory().isEmpty());
    }

    @Test
    void stockCanReachExactlyZero() {
        product.adjustStock(-5, MANAGER_ID);

        assertEquals(0, product.getStock());
        assertFalse(product.isAvailable());
    }

    @Test
    void everyStockChangeIsRecorded() {
        product.adjustStock(3, MANAGER_ID);

        InventoryChange change = product.getStockHistory().get(0);
        assertEquals(5, change.previousStock());
        assertEquals(8, change.newStock());
        assertEquals(MANAGER_ID, change.managerId());
    }

    @Test
    void zeroStockChangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> product.adjustStock(0, MANAGER_ID));
    }

    @Test
    void settingTheSameStockRecordsNothing() {
        product.changeStockTo(5, MANAGER_ID);

        assertTrue(product.getStockHistory().isEmpty());
    }

    @Test
    void returnedListsCannotChangeTheProduct() {
        assertThrows(UnsupportedOperationException.class, () ->
                product.getStockHistory().add(null));
        assertThrows(UnsupportedOperationException.class, () -> product.getReviews().clear());
    }

    @Test
    void inactiveProductCannotBeBought() {
        product.deactivate();

        assertThrows(IllegalArgumentException.class, () ->
                product.ensurePurchasable(new Quantity(1)));
    }

    @Test
    void repeatedRatingReplacesThePreviousOne() {
        product.rate(1, new Rating(1));
        product.rate(1, new Rating(5));
        product.rate(2, new Rating(3));

        assertEquals(2, product.getRatingCount());
        assertEquals(4.0, product.getAverageRating());
    }

    @Test
    void addingAProductAlreadyInCartIncreasesItsQuantity() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(2));
        cart.addItem(product, new Quantity(1));

        assertEquals(1, cart.getItems().size());
        assertEquals(new Quantity(3), cart.getItems().get(0).getQuantity());
    }

    @Test
    void cartQuantityCannotExceedStockEvenWhenSummed() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(4));

        assertThrows(IllegalArgumentException.class, () ->
                cart.addItem(product, new Quantity(2)));
        assertEquals(new Quantity(4), cart.getItems().get(0).getQuantity());
    }

    @Test
    void changeQuantityChecksStockAndPresence() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(1));

        cart.changeQuantity(1, new Quantity(5));
        assertEquals(Money.of("500"), cart.getTotal());
        assertThrows(IllegalArgumentException.class, () ->
                cart.changeQuantity(1, new Quantity(6)));
        assertThrows(IllegalArgumentException.class, () ->
                cart.changeQuantity(404, new Quantity(1)));
    }

    @Test
    void removingAProductNotInCartIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> new Cart(1).removeItem(1));
    }

    @Test
    void clearingTheCartLeavesNoItemsAndZeroTotal() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(2));

        cart.clear();

        assertTrue(cart.isEmpty());
        assertEquals(Money.ZERO, cart.getTotal());
    }

    @Test
    void cartTotalFollowsTheCurrentProductPrice() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(2));

        product.updateDetails(
                new ProductDetails("Book", "", "", books, Money.of("150"), List.of()));

        assertEquals(Money.of("300"), cart.getTotal());
    }

    @Test
    void returnedCartItemsCannotChangeTheCart() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(1));

        assertThrows(UnsupportedOperationException.class, () -> cart.getItems().clear());
    }

    @Test
    void emptyCartIsNotReadyForCheckout() {
        assertThrows(IllegalStateException.class, () -> new Cart(1).ensureReadyForCheckout());
    }

    @Test
    void cartIsNotReadyWhenAProductBecameUnavailable() {
        Cart cart = new Cart(1);
        cart.addItem(product, new Quantity(5));

        product.adjustStock(-1, MANAGER_ID);

        assertThrows(IllegalArgumentException.class, cart::ensureReadyForCheckout);
    }

    @Test
    void filterRejectsMinimumAboveMaximum() {
        ProductFilter filter = ProductFilter.none();

        assertThrows(IllegalArgumentException.class, () ->
                filter.withPriceRange(Money.of("10"), Money.of("5")));
    }

    @Test
    void filterMatchesPriceBoundariesInclusively() {
        ProductFilter filter =
                ProductFilter.none().withPriceRange(Money.of("100"), Money.of("100"));

        assertTrue(filter.matches(product));
        assertFalse(ProductFilter.none()
                .withPriceRange(Money.of("101"), null).matches(product));
    }

    @Test
    void filterCombinesItsCriteria() {
        product.rate(1, new Rating(4));
        ProductFilter matching = ProductFilter.none()
                .withCategory(books)
                .withBrand("brand")
                .withMinRating(new Rating(4))
                .onlyInStock();

        assertTrue(matching.matches(product));
        assertFalse(matching.withMinRating(new Rating(5)).matches(product));
        assertFalse(matching.matches(productWithStock(3, 0)));
    }

    @Test
    void sortingLeavesItsInputUnchanged() {
        Product cheap = new Product(2,
                new ProductDetails("Cheap", "", "", books, Money.of("1"), List.of()), 1);
        List<Product> input = List.of(product, cheap);

        assertEquals(List.of(cheap, product), ProductSortOption.CHEAPEST.sort(input));
        assertEquals(List.of(product, cheap), input);
    }
}
