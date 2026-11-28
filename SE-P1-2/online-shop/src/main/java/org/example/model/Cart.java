package org.example.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {

    private final long customerId;
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public Cart(long customerId) {
        this.customerId = customerId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    public Money getTotal() {
        return items.values().stream()
                .map(CartItem::getLineTotal)
                .reduce(Money.ZERO, Money::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void addItem(Product product, Quantity quantity) {
        CartItem existingItem = items.get(product.getId());
        Quantity newQuantity = existingItem == null
                ? quantity
                : existingItem.getQuantity().add(quantity);
        product.ensurePurchasable(newQuantity);
        items.put(product.getId(), new CartItem(product, newQuantity));
    }

    public void changeQuantity(long productId, Quantity quantity) {
        CartItem updatedItem = requireItem(productId).withQuantity(quantity);
        updatedItem.ensureAvailable();
        items.put(productId, updatedItem);
    }

    public void removeItem(long productId) {
        requireItem(productId);
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public void ensureReadyForCheckout() {
        if (items.isEmpty()) {
            throw new IllegalStateException("Your cart is empty");
        }
        items.values().forEach(CartItem::ensureAvailable);
    }

    private CartItem requireItem(long productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            throw new IllegalArgumentException("Product " + productId + " is not in your cart");
        }
        return item;
    }
}
