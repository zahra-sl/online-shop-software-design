package org.example.service;

import java.util.List;
import org.example.model.Address;
import org.example.model.Category;
import org.example.model.ContactInfo;
import org.example.model.Money;
import org.example.model.PhoneNumber;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.Quantity;
import org.example.model.Session;

class TestShop {

    final UserService users = new UserService();
    final ProductService products = new ProductService();
    final InventoryService inventory = new InventoryService(products);
    final CartService carts = new CartService(products);
    final OrderService orders = new OrderService(carts, products);
    final SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
    final PaymentService payments = new PaymentService(orders, gateway);
    final ReviewService reviews = new ReviewService(products, orders);

    final Category books = products.createCategory("Books", true);
    final Category archived = products.createCategory("Archived", false);
    final Category empty = products.createCategory("Empty", true);
    final Session manager;

    TestShop() {
        users.createManager("The Manager", ContactInfo.of("boss@shop.test", ""), "boss");
        manager = users.login("boss@shop.test", "boss");
    }

    ProductDetails details(String name, String price) {
        return new ProductDetails(name, "about " + name, "Acme", books, Money.of(price), List.of());
    }

    Product product(String name, String price, int stock) {
        return products.createProduct(manager, details(name, price), stock);
    }

    Session customer(String name) {
        String email = name + "@shop.test";
        users.registerCustomer(name + " Family", ContactInfo.of(email, ""), "pass");
        Session session = users.login(email, "pass");
        users.addAddress(session, address());
        return session;
    }

    static Address address() {
        return new Address(
                "Home", "Someone", new PhoneNumber("09121234567"), "Iran", "Tehran", "St", "12345");
    }

    long onlyAddressId(Session session) {
        return users.getAddresses(session).keySet().iterator().next();
    }

    long placeOrder(Session customer, Product product, int quantity) {
        carts.addProduct(customer, product.getId(), new Quantity(quantity));
        var checkout = orders.selectShippingAddress(
                customer, orders.startCheckout(customer), onlyAddressId(customer));
        return orders.placeOrder(customer, checkout).getId();
    }

    void purchase(Session customer, Product product) {
        payments.payOrder(customer, placeOrder(customer, product, 1));
    }
}
