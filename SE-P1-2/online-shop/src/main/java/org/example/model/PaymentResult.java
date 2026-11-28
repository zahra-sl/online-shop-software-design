package org.example.model;

public record PaymentResult(boolean approved, Money paidAmount, String transactionReference) {

    public static PaymentResult approved(Money paidAmount, String transactionReference) {
        return new PaymentResult(true, paidAmount, transactionReference);
    }

    public static PaymentResult declined() {
        return new PaymentResult(false, Money.ZERO, "");
    }

    public boolean confirms(Money expectedAmount) {
        return approved && paidAmount.equals(expectedAmount);
    }
}
