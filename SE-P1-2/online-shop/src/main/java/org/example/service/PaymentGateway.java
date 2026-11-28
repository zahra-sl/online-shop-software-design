package org.example.service;

import org.example.model.Payment;
import org.example.model.PaymentResult;

public interface PaymentGateway {

    PaymentResult charge(Payment payment);
}
