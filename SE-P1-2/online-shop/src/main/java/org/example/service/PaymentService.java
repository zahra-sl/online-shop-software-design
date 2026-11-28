package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.Session;

public class PaymentService {

    private final OrderService orderService;
    private final PaymentGateway gateway;
    private final Map<Long, Payment> payments = new LinkedHashMap<>();
    private long nextPaymentId = 1;

    public PaymentService(OrderService orderService, PaymentGateway gateway) {
        this.orderService = orderService;
        this.gateway = gateway;
    }

    public Payment payOrder(Session session, long orderId) {
        Order order = orderService.getMyOrder(session, orderId);
        order.ensurePayable();
        Payment payment = new Payment(nextPaymentId, order);
        payments.put(nextPaymentId, payment);
        nextPaymentId++;
        payment.applyResult(gateway.charge(payment));
        if (payment.isSuccessful()) {
            order.markPaid();
        } else {
            order.markPaymentFailed();
        }
        return payment;
    }

    public List<Payment> getPaymentsOfOrder(Session session, long orderId) {
        orderService.getMyOrder(session, orderId);
        return payments.values().stream()
                .filter(payment -> payment.getOrderId() == orderId)
                .toList();
    }
}
