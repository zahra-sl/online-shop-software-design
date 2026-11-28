package org.example.model;

public final class CartItem {

    private final Product product;
    private final Quantity quantity;

    CartItem(Product product, Quantity quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public long getProductId() {
        return product.getId();
    }

    public String getProductName() {
        return product.getName();
    }

    public Money getUnitPrice() {
        return product.getPrice();
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public Money getLineTotal() {
        return product.getPrice().multiply(quantity.value());
    }

    CartItem withQuantity(Quantity newQuantity) {
        return new CartItem(product, newQuantity);
    }

    void ensureAvailable() {
        product.ensurePurchasable(quantity);
    }
}
