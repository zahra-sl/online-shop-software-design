package org.example.cli;

import java.util.Map;
import org.example.model.Address;
import org.example.model.Checkout;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.Session;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.PaymentSimulatorControl;
import org.example.service.UserService;

public class OrderCli {

    private final ConsoleIO io;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final PaymentSimulatorControl paymentSimulator;
    private final UserService userService;

    public OrderCli(
            ConsoleIO io,
            OrderService orderService,
            PaymentService paymentService,
            PaymentSimulatorControl paymentSimulator,
            UserService userService) {
        this.io = io;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.paymentSimulator = paymentSimulator;
        this.userService = userService;
    }

    public void checkout(Session session) {
        io.printHeader("Checkout");
        Checkout checkout = orderService.startCheckout(session);
        checkout = chooseShippingAddress(session, checkout);
        showCheckout(checkout);
        if (!io.confirm("Place this order?")) {
            io.printLine("The order was not placed. Your cart is unchanged.");
            return;
        }
        Order order = orderService.placeOrder(session, checkout);
        io.printLine("Order #" + order.getId() + " has been placed.");
        if (io.confirm("Pay now?")) {
            pay(session, order.getId());
        }
    }

    public void runOrders(Session session) {
        io.runMenu(this::printOrdersMenu, choice -> handleOrdersChoice(choice, session));
    }

    private void printOrdersMenu() {
        io.printHeader("My Orders");
        io.printLine("1. List my orders");
        io.printLine("2. Order details");
        io.printLine("3. Pay an order");
        io.printLine("0. Back");
    }

    private void handleOrdersChoice(int choice, Session session) {
        switch (choice) {
            case 1 -> listOrders(session);
            case 2 -> showOrder(session);
            case 3 -> payExistingOrder(session);
            default -> io.printUnknownOption();
        }
    }

    private Checkout chooseShippingAddress(Session session, Checkout checkout) {
        Map<Long, Address> addresses = userService.getAddresses(session);
        if (addresses.isEmpty()) {
            throw new IllegalStateException("Add an address in My Profile before checkout");
        }
        addresses.forEach((addressId, address) ->
                io.printLine("#" + addressId + " " + address.describe()));
        return orderService.selectShippingAddress(
                session, checkout, io.readLong("Shipping address id"));
    }

    private void showCheckout(Checkout checkout) {
        checkout.getLines().forEach(line -> io.printLine(ViewFormatter.orderLine(line)));
        io.printLine("Ship to: " + checkout.getShippingAddress().describe());
        io.printLine("Final amount: " + checkout.getFinalAmount());
    }

    private void listOrders(Session session) {
        io.printList(
                ViewFormatter.orderSummaries(orderService.getMyOrders(session)),
                "You have no orders yet.");
    }

    private void showOrder(Session session) {
        long orderId = io.readLong("Order id");
        io.printLine(ViewFormatter.orderDetails(orderService.getMyOrder(session, orderId)));
        paymentService.getPaymentsOfOrder(session, orderId).forEach(payment ->
                io.printLine("  Payment #" + payment.getId() + ": " + payment.getStatus()));
    }

    private void payExistingOrder(Session session) {
        pay(session, io.readLong("Order id"));
    }

    private void pay(Session session, long orderId) {
        Order order = orderService.getMyOrder(session, orderId);
        order.ensurePayable();
        io.printLine("Amount to pay: " + order.getTotalAmount());
        if (!io.confirm("[Payment simulator] Should the gateway approve this payment?")) {
            paymentSimulator.declineNextPayment();
        }
        Payment payment = paymentService.payOrder(session, orderId);
        io.printLine("Payment status: " + payment.getStatus());
        io.printLine("Order status: " + order.getStatus());
        if (!payment.isSuccessful()) {
            io.printLine("Your order was not paid. You can try again from My Orders.");
        }
    }
}
