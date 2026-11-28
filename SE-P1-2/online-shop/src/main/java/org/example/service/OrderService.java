package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Cart;
import org.example.model.Checkout;
import org.example.model.Order;
import org.example.model.OrderLine;
import org.example.model.OrderStatus;
import org.example.model.Session;
import org.example.model.User;

public class OrderService {

    private final CartService cartService;
    private final ProductService productService;
    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private long nextOrderId = 1;

    public OrderService(CartService cartService, ProductService productService) {
        this.cartService = cartService;
        this.productService = productService;
    }

    public Checkout startCheckout(Session session) {
        return Checkout.start(cartService.getCart(session));
    }

    public Checkout selectShippingAddress(Session session, Checkout checkout, long addressId) {
        return checkout.withShippingAddress(session.requireCustomer().getAddress(addressId));
    }

    public Order placeOrder(Session session, Checkout checkout) {
        User customer = session.requireCustomer();
        if (checkout.getCustomerId() != customer.getId()) {
            throw new IllegalStateException("This checkout belongs to another customer");
        }
        Cart cart = cartService.getCart(session);
        cart.ensureReadyForCheckout();
        if (!checkout.matches(cart)) {
            throw new IllegalStateException("Your cart has changed. Please start checkout again");
        }
        Order order = new Order(nextOrderId, checkout);
        sellLines(checkout);
        orders.put(nextOrderId, order);
        nextOrderId++;
        cart.clear();
        return order;
    }

    public List<Order> getMyOrders(Session session) {
        long customerId = session.requireCustomer().getId();
        return orders.values().stream().filter(order -> order.belongsTo(customerId)).toList();
    }

    public Order getMyOrder(Session session, long orderId) {
        long customerId = session.requireCustomer().getId();
        Order order = requireOrder(orderId);
        if (!order.belongsTo(customerId)) {
            throw new IllegalArgumentException("Order " + orderId + " does not exist");
        }
        return order;
    }

    public List<Order> getAllOrders(Session session) {
        session.requireManager();
        return List.copyOf(orders.values());
    }

    public List<Order> getOrdersByStatus(Session session, OrderStatus status) {
        session.requireManager();
        return orders.values().stream().filter(order -> order.getStatus() == status).toList();
    }

    public Order getOrderForManager(Session session, long orderId) {
        session.requireManager();
        return requireOrder(orderId);
    }

    public boolean hasPurchased(long customerId, long productId) {
        return orders.values().stream()
                .filter(order -> order.belongsTo(customerId))
                .filter(Order::isPaid)
                .anyMatch(order -> order.containsProduct(productId));
    }

    private Order requireOrder(long orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order " + orderId + " does not exist");
        }
        return order;
    }

    private void sellLines(Checkout checkout) {
        for (OrderLine line : checkout.getLines()) {
            productService.getProduct(line.productId()).sell(line.quantity());
        }
    }
}
