package org.example.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Order {

    private final long id;
    private final long customerId;
    private final List<OrderLine> lines;
    private final Address shippingAddress;
    private final Money totalAmount;
    private OrderStatus status = OrderStatus.PENDING_PAYMENT;
    private final LocalDateTime createdAt;

    public Order(long id, Checkout checkout) {
        this.id = id;
        this.customerId = checkout.getCustomerId();
        this.lines = checkout.getLines();
        this.shippingAddress = checkout.getShippingAddress();
        this.totalAmount = checkout.getFinalAmount();
        this.createdAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean belongsTo(long userId) {
        return customerId == userId;
    }

    public boolean containsProduct(long productId) {
        return lines.stream().anyMatch(line -> line.productId() == productId);
    }

    public boolean isPaid() {
        return status == OrderStatus.PAID;
    }

    public void ensurePayable() {
        if (!status.isPayable()) {
            throw new IllegalStateException("Order " + id + " has already been paid");
        }
    }

    public void markPaid() {
        ensurePayable();
        status = OrderStatus.PAID;
    }

    public void markPaymentFailed() {
        ensurePayable();
        status = OrderStatus.PAYMENT_FAILED;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Order order && id == order.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
