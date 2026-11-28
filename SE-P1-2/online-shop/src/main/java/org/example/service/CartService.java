package org.example.service;

import java.util.HashMap;
import java.util.Map;
import org.example.model.Cart;
import org.example.model.Quantity;
import org.example.model.Session;

public class CartService {

    private final ProductService productService;
    private final Map<Long, Cart> carts = new HashMap<>();

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public Cart getCart(Session session) {
        return carts.computeIfAbsent(session.requireCustomer().getId(), Cart::new);
    }

    public void addProduct(Session session, long productId, Quantity quantity) {
        getCart(session).addItem(productService.getProduct(productId), quantity);
    }

    public void changeQuantity(Session session, long productId, Quantity quantity) {
        getCart(session).changeQuantity(productId, quantity);
    }

    public void removeProduct(Session session, long productId) {
        getCart(session).removeItem(productId);
    }

    public void emptyCart(Session session) {
        getCart(session).clear();
    }
}
