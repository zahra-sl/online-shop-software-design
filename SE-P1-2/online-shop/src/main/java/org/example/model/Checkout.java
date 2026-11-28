package org.example.model;

import java.util.List;

public final class Checkout {

    private final long customerId;
    private final List<OrderLine> lines;
    private final Money finalAmount;
    private final Address shippingAddress;

    private Checkout(
            long customerId, List<OrderLine> lines, Money finalAmount, Address shippingAddress) {
        this.customerId = customerId;
        this.lines = lines;
        this.finalAmount = finalAmount;
        this.shippingAddress = shippingAddress;
    }

    public static Checkout start(Cart cart) {
        cart.ensureReadyForCheckout();
        return new Checkout(cart.getCustomerId(), linesOf(cart), cart.getTotal(), null);
    }

    public Checkout withShippingAddress(Address address) {
        Validation.requireNonNull(address, "Shipping address");
        return new Checkout(customerId, lines, finalAmount, address);
    }

    public boolean matches(Cart cart) {
        return lines.equals(linesOf(cart));
    }

    public long getCustomerId() {
        return customerId;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public Money getFinalAmount() {
        return finalAmount;
    }

    public Address getShippingAddress() {
        if (shippingAddress == null) {
            throw new IllegalStateException("Select a shipping address first");
        }
        return shippingAddress;
    }

    private static List<OrderLine> linesOf(Cart cart) {
        return cart.getItems().stream().map(OrderLine::from).toList();
    }
}
