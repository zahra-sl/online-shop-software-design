package org.example.service;

import java.util.UUID;
import org.example.model.Payment;
import org.example.model.PaymentResult;

public class SimulatedPaymentGateway implements PaymentGateway {

    private boolean declineNext;

    public void declineNextPayment() {
        declineNext = true;
    }

    @Override
    public PaymentResult charge(Payment payment) {
        if (declineNext) {
            declineNext = false;
            return PaymentResult.declined();
        }
        return PaymentResult.approved(payment.getAmount(), UUID.randomUUID().toString());
    }
}
