package org.example.cli;

import java.util.List;
import java.util.Locale;
import org.example.model.Order;
import org.example.model.OrderLine;
import org.example.model.Product;

public final class ViewFormatter {

    private ViewFormatter() {
    }

    public static String productSummary(Product product) {
        return String.format(Locale.ROOT, "#%d %s | %s | price: %s | stock: %d | rating: %.1f",
                product.getId(),
                product.getName(),
                product.getCategory().getName(),
                product.getPrice(),
                product.getStock(),
                product.getAverageRating());
    }

    public static String productDetails(Product product) {
        StringBuilder details = new StringBuilder(productSummary(product))
                .append("\nBrand: ").append(product.getBrand())
                .append("\nDescription: ").append(product.getDescription())
                .append("\nImages: ").append(String.join(", ", product.getImageUrls()))
                .append("\nRatings given: ").append(product.getRatingCount())
                .append("\nCan be bought: ").append(product.isAvailable() ? "yes" : "no")
                .append("\nReviews:");
        product.getReviews().forEach(review -> details.append("\n  ")
                .append(review.getAuthorName()).append(": ").append(review.getText()));
        return details.toString();
    }

    public static String orderSummary(Order order) {
        return "Order #" + order.getId()
                + " | total: " + order.getTotalAmount()
                + " | status: " + order.getStatus();
    }

    public static String orderDetails(Order order) {
        StringBuilder details = new StringBuilder(orderSummary(order))
                .append("\nShip to: ").append(order.getShippingAddress().describe());
        order.getLines().forEach(line -> details.append("\n  ").append(orderLine(line)));
        return details.toString();
    }

    public static String orderLine(OrderLine line) {
        return line.productName()
                + " x" + line.quantity().value()
                + " @ " + line.unitPrice()
                + " = " + line.lineTotal();
    }

    public static List<String> productSummaries(List<Product> products) {
        return products.stream().map(ViewFormatter::productSummary).toList();
    }

    public static List<String> orderSummaries(List<Order> orders) {
        return orders.stream().map(ViewFormatter::orderSummary).toList();
    }
}
