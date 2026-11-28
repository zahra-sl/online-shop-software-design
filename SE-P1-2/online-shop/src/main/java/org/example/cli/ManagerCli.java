package org.example.cli;

import java.util.Arrays;
import java.util.List;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.Session;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.ProductService;

public class ManagerCli {

    private final ConsoleIO io;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    public ManagerCli(
            ConsoleIO io,
            ProductService productService,
            InventoryService inventoryService,
            OrderService orderService) {
        this.io = io;
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
    }

    public void run(Session session) {
        io.runMenu(this::printMenu, choice -> handleChoice(choice, session));
    }

    private void printMenu() {
        io.printHeader("Manager Panel");
        io.printLine("1. View inventory");
        io.printLine("2. Increase or decrease stock");
        io.printLine("3. Stock change history");
        io.printLine("4. Create product");
        io.printLine("5. Edit product");
        io.printLine("6. Deactivate product");
        io.printLine("7. All orders");
        io.printLine("8. Filter orders by status");
        io.printLine("9. Order details");
        io.printLine("0. Log out");
    }

    private void handleChoice(int choice, Session session) {
        switch (choice) {
            case 1 -> showInventory(session);
            case 2 -> adjustStock(session);
            case 3 -> showStockHistory(session);
            case 4 -> createProduct(session);
            case 5 -> editProduct(session);
            case 6 -> deactivateProduct(session);
            case 7 -> listAllOrders(session);
            case 8 -> filterOrdersByStatus(session);
            case 9 -> showOrder(session);
            default -> io.printUnknownOption();
        }
    }

    private void showInventory(Session session) {
        List<String> lines = inventoryService.getInventory(session).stream()
                .map(product -> "#" + product.getId() + " " + product.getName()
                        + " | stock: " + product.getStock()
                        + " | active: " + product.isActive())
                .toList();
        io.printList(lines, "There are no products.");
    }

    private void adjustStock(Session session) {
        long productId = io.readLong("Product id");
        int delta = io.readInt("Change (for example 5 or -3)");
        inventoryService.adjustStock(session, productId, delta);
        io.printLine("New stock: " + productService.getProduct(productId).getStock());
    }

    private void showStockHistory(Session session) {
        List<String> changes = inventoryService.getStockHistory(session, io.readLong("Product id"))
                .stream()
                .map(change -> change.changedAt().toLocalDate()
                        + ": " + change.previousStock() + " -> " + change.newStock()
                        + " by manager #" + change.managerId())
                .toList();
        io.printList(changes, "No stock changes have been recorded for this product.");
    }

    private void createProduct(Session session) {
        ProductDetails details = readProductDetails();
        Product product = productService.createProduct(session, details, io.readInt("Stock"));
        io.printLine("Product #" + product.getId() + " has been created.");
    }

    private void editProduct(Session session) {
        long productId = io.readLong("Product id");
        io.printLine(ViewFormatter.productSummary(productService.getProduct(productId)));
        ProductDetails details = readProductDetails();
        productService.updateProduct(session, productId, details, io.readInt("Stock"));
        io.printLine("The product has been updated.");
    }

    private void deactivateProduct(Session session) {
        productService.deactivateProduct(session, io.readLong("Product id"));
        io.printLine("The product has been deactivated. Past orders are kept.");
    }

    private void listAllOrders(Session session) {
        io.printList(
                ViewFormatter.orderSummaries(orderService.getAllOrders(session)),
                "There are no orders.");
    }

    private void filterOrdersByStatus(Session session) {
        OrderStatus status = io.chooseOption("Status", OrderStatus.values(), OrderStatus::name);
        io.printList(
                ViewFormatter.orderSummaries(orderService.getOrdersByStatus(session, status)),
                "There are no orders with this status.");
    }

    private void showOrder(Session session) {
        long orderId = io.readLong("Order id");
        io.printLine(ViewFormatter.orderDetails(orderService.getOrderForManager(session, orderId)));
    }

    private ProductDetails readProductDetails() {
        String name = io.readLine("Name");
        String description = io.readLine("Description");
        String brand = io.readLine("Brand");
        Category category = productService.getCategory(io.readLong("Category id"));
        Money price = Money.of(io.readLine("Price"));
        String imageUrls = io.readLine("Image addresses, separated by commas");
        return new ProductDetails(
                name, description, brand, category, price, parseImageUrls(imageUrls));
    }

    private static List<String> parseImageUrls(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(url -> !url.isEmpty())
                .toList();
    }
}
