package org.example.cli;

import java.util.List;
import org.example.model.Cart;
import org.example.model.Quantity;
import org.example.model.Session;
import org.example.service.CartService;

public class CartCli {

    private final ConsoleIO io;
    private final CartService cartService;

    public CartCli(ConsoleIO io, CartService cartService) {
        this.io = io;
        this.cartService = cartService;
    }

    public void run(Session session) {
        io.runMenu(this::printMenu, choice -> handleChoice(choice, session));
    }

    private void printMenu() {
        io.printHeader("My Cart");
        io.printLine("1. View cart");
        io.printLine("2. Change quantity");
        io.printLine("3. Remove a product");
        io.printLine("4. Empty cart");
        io.printLine("0. Back");
    }

    private void handleChoice(int choice, Session session) {
        switch (choice) {
            case 1 -> showCart(session);
            case 2 -> changeQuantity(session);
            case 3 -> removeItem(session);
            case 4 -> emptyCart(session);
            default -> io.printUnknownOption();
        }
    }

    private void showCart(Session session) {
        Cart cart = cartService.getCart(session);
        List<String> items = cart.getItems().stream()
                .map(item -> "#" + item.getProductId() + " " + item.getProductName()
                        + " x" + item.getQuantity().value()
                        + " @ " + item.getUnitPrice()
                        + " = " + item.getLineTotal())
                .toList();
        io.printList(items, "Your cart is empty.");
        io.printLine("Total: " + cart.getTotal());
    }

    private void changeQuantity(Session session) {
        long productId = io.readLong("Product id");
        Quantity quantity = new Quantity(io.readInt("New quantity"));
        cartService.changeQuantity(session, productId, quantity);
        io.printLine("The quantity has been changed.");
    }

    private void removeItem(Session session) {
        cartService.removeProduct(session, io.readLong("Product id"));
        io.printLine("The product has been removed from your cart.");
    }

    private void emptyCart(Session session) {
        cartService.emptyCart(session);
        io.printLine("Your cart is now empty.");
    }
}
