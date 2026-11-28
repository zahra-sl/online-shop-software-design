package org.example.model;

public enum OrderStatus {
    PENDING_PAYMENT,
    PAYMENT_FAILED,
    PAID;

    public boolean isPayable() {
        return this != PAID;
    }
}
