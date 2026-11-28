package org.example;

import java.util.Scanner;
import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.ConsoleIO;
import org.example.cli.MainMenuCli;
import org.example.cli.ManagerCli;
import org.example.cli.OrderCli;
import org.example.cli.ProductCli;
import org.example.cli.ProfileCli;
import org.example.service.CartService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SampleDataLoader;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

public class Main {

    public static void main(String[] args) {
        UserService userService = new UserService();
        ProductService productService = new ProductService();
        InventoryService inventoryService = new InventoryService(productService);
        CartService cartService = new CartService(productService);
        OrderService orderService = new OrderService(cartService, productService);
        SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
        PaymentService paymentService = new PaymentService(orderService, gateway);
        ReviewService reviewService = new ReviewService(productService, orderService);
        new SampleDataLoader(userService, productService).load();

        ConsoleIO io = new ConsoleIO(new Scanner(System.in));
        io.printLine("Demo manager:  " + SampleDataLoader.MANAGER_EMAIL
                + " / " + SampleDataLoader.MANAGER_PASSWORD);
        io.printLine("Demo customer: " + SampleDataLoader.CUSTOMER_EMAIL
                + " / " + SampleDataLoader.CUSTOMER_PASSWORD);

        new MainMenuCli(
                io,
                new AuthCli(io, userService),
                new ProductCli(io, productService, reviewService, cartService),
                new CartCli(io, cartService),
                new OrderCli(io, orderService, paymentService, gateway, userService),
                new ProfileCli(io, userService),
                new ManagerCli(io, productService, inventoryService, orderService))
                .start();
    }
}
