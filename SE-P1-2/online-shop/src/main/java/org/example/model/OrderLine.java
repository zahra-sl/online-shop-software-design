package org.example.model;

public record OrderLine(long productId, String productName, Money unitPrice, Quantity quantity) {

    public static OrderLine from(CartItem item) {
        return new OrderLine(
                item.getProductId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity());
    }

    public Money lineTotal() {
        return unitPrice.multiply(quantity.value());
    }
}
