package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Payment {

    private final long id;
    private final long orderId;
    private final Money amount;
    private PaymentStatus status = PaymentStatus.PENDING;
    private String transactionReference = "";
    private final LocalDateTime createdAt;

    public Payment(long id, Order order) {
        this.id = id;
        this.orderId = order.getId();
        this.amount = order.getTotalAmount();
        this.createdAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public long getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    public void applyResult(PaymentResult result) {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment " + id + " already has a result");
        }
        if (result.confirms(amount)) {
            status = PaymentStatus.SUCCESSFUL;
            transactionReference = result.transactionReference();
        } else {
            status = PaymentStatus.FAILED;
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Payment payment && id == payment.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
