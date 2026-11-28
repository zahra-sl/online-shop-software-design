package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;
import org.example.model.Quantity;
import org.example.model.Rating;
import org.example.model.Session;
import org.example.service.CartService;
import org.example.service.ProductService;
import org.example.service.ReviewService;

public class ProductCli {

    private final ConsoleIO io;
    private final ProductService productService;
    private final ReviewService reviewService;
    private final CartService cartService;

    public ProductCli(
            ConsoleIO io,
            ProductService productService,
            ReviewService reviewService,
            CartService cartService) {
        this.io = io;
        this.productService = productService;
        this.reviewService = reviewService;
        this.cartService = cartService;
    }

    public void runForGuest() {
        io.runMenu(this::printBrowseMenu, this::handleBrowseChoice);
    }

    public void runForCustomer(Session session) {
        io.runMenu(this::printCustomerActions, choice -> handleCustomerChoice(choice, session));
    }

    private void printBrowseMenu() {
        io.printHeader("Products");
        io.printLine("1. List products");
        io.printLine("2. Product details");
        io.printLine("3. Search");
        io.printLine("4. Filter");
        io.printLine("5. Sort");
        io.printLine("6. Categories");
        io.printLine("7. Products of a category");
        io.printLine("0. Back");
    }

    private void printCustomerActions() {
        printBrowseMenu();
        io.printLine("8. Add a product to cart");
        io.printLine("9. Write a review");
        io.printLine("10. Rate a product");
    }

    private void handleBrowseChoice(int choice) {
        switch (choice) {
            case 1 -> listProducts();
            case 2 -> showProductDetails();
            case 3 -> search();
            case 4 -> filter();
            case 5 -> sort();
            case 6 -> listCategories();
            case 7 -> listCategoryProducts();
            default -> io.printUnknownOption();
        }
    }

    private void handleCustomerChoice(int choice, Session session) {
        switch (choice) {
            case 8 -> addToCart(session);
            case 9 -> writeReview(session);
            case 10 -> rate(session);
            default -> handleBrowseChoice(choice);
        }
    }

    private void listProducts() {
        showProducts(productService.getActiveProducts(), "No products are available.");
    }

    private void showProductDetails() {
        Product product = productService.getProduct(io.readLong("Product id"));
        io.printLine(ViewFormatter.productDetails(product));
    }

    private void search() {
        String searchText = io.readLine("Search for");
        showProducts(productService.searchProducts(searchText), "No products were found.");
    }

    private void filter() {
        showProducts(productService.filterProducts(readFilter()), "No products match the filter.");
    }

    private ProductFilter readFilter() {
        ProductFilter filter = ProductFilter.none();
        filter = applyCategory(filter);
        filter = applyPriceRange(filter);
        filter = applyBrand(filter);
        filter = applyMinRating(filter);
        return applyInStock(filter);
    }

    private ProductFilter applyCategory(ProductFilter filter) {
        OptionalInt categoryId = io.readOptionalInt("Category id");
        if (categoryId.isEmpty()) {
            return filter;
        }
        return filter.withCategory(productService.getCategory(categoryId.getAsInt()));
    }

    private ProductFilter applyPriceRange(ProductFilter filter) {
        Money minPrice = readOptionalMoney("Minimum price");
        Money maxPrice = readOptionalMoney("Maximum price");
        return filter.withPriceRange(minPrice, maxPrice);
    }

    private ProductFilter applyBrand(ProductFilter filter) {
        String brand = io.readLine("Brand (Enter to skip)");
        return brand.isEmpty() ? filter : filter.withBrand(brand);
    }

    private ProductFilter applyMinRating(ProductFilter filter) {
        OptionalInt rating = io.readOptionalInt("Minimum rating (1-5)");
        if (rating.isEmpty()) {
            return filter;
        }
        return filter.withMinRating(new Rating(rating.getAsInt()));
    }

    private ProductFilter applyInStock(ProductFilter filter) {
        return io.confirm("Only products in stock?") ? filter.onlyInStock() : filter;
    }

    private void sort() {
        ProductSortOption option = io.chooseOption(
                "Sort by", ProductSortOption.values(), ProductSortOption::getLabel);
        showProducts(
                productService.getActiveProductsSorted(option), "No products are available.");
    }

    private void listCategories() {
        List<String> categories = productService.getActiveCategories().stream()
                .map(category -> "#" + category.getId() + " " + category.getName())
                .toList();
        io.printList(categories, "No categories are available.");
    }

    private void listCategoryProducts() {
        long categoryId = io.readLong("Category id");
        showProducts(
                productService.getActiveProductsInCategory(categoryId),
                "This category has no products.");
    }

    private void addToCart(Session session) {
        long productId = io.readLong("Product id");
        Quantity quantity = new Quantity(io.readInt("Quantity"));
        cartService.addProduct(session, productId, quantity);
        io.printLine("Added to your cart.");
    }

    private void writeReview(Session session) {
        long productId = io.readLong("Product id");
        String text = io.readLine("Your review");
        reviewService.addReview(session, productId, text);
        io.printLine("Thank you for your review.");
    }

    private void rate(Session session) {
        long productId = io.readLong("Product id");
        Rating rating = new Rating(io.readInt("Rating (1-5)"));
        reviewService.rateProduct(session, productId, rating);
        io.printLine("Thank you for your rating.");
    }

    private Money readOptionalMoney(String prompt) {
        String text = io.readLine(prompt + " (Enter to skip)");
        return text.isEmpty() ? null : Money.of(text);
    }

    private void showProducts(List<Product> products, String emptyMessage) {
        io.printList(ViewFormatter.productSummaries(products), emptyMessage);
    }
}
