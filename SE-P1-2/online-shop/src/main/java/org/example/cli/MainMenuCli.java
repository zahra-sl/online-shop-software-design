package org.example.cli;

import java.util.NoSuchElementException;
import org.example.model.Session;
import org.example.model.UserRole;

public class MainMenuCli {

    private final ConsoleIO io;
    private final AuthCli authCli;
    private final ProductCli productCli;
    private final CartCli cartCli;
    private final OrderCli orderCli;
    private final ProfileCli profileCli;
    private final ManagerCli managerCli;

    public MainMenuCli(
            ConsoleIO io,
            AuthCli authCli,
            ProductCli productCli,
            CartCli cartCli,
            OrderCli orderCli,
            ProfileCli profileCli,
            ManagerCli managerCli) {
        this.io = io;
        this.authCli = authCli;
        this.productCli = productCli;
        this.cartCli = cartCli;
        this.orderCli = orderCli;
        this.profileCli = profileCli;
        this.managerCli = managerCli;
    }

    public void start() {
        try {
            runGuestMenu();
        } catch (NoSuchElementException e) {
            io.printLine("");
            io.printLine("Input ended.");
        }
        io.printLine("Goodbye!");
    }

    private void runGuestMenu() {
        io.runMenu(this::printGuestMenu, choice -> {
            switch (choice) {
                case 1 -> authCli.register();
                case 2 -> logInAndRouteByRole();
                case 3 -> authCli.recoverPassword();
                case 4 -> productCli.runForGuest();
                default -> io.printUnknownOption();
            }
        });
    }

    private void printGuestMenu() {
        io.printHeader("Online Shop");
        io.printLine("1. Register");
        io.printLine("2. Log in");
        io.printLine("3. Forgot password");
        io.printLine("4. Browse products");
        io.printLine("0. Exit");
    }

    private void logInAndRouteByRole() {
        authCli.login().ifPresent(session -> {
            if (session.requireUser().hasRole(UserRole.MANAGER)) {
                managerCli.run(session);
            } else {
                runCustomerMenu(session);
            }
            authCli.logout(session);
        });
    }

    private void runCustomerMenu(Session session) {
        io.runMenu(this::printCustomerMenu, choice -> {
            switch (choice) {
                case 1 -> productCli.runForCustomer(session);
                case 2 -> cartCli.run(session);
                case 3 -> orderCli.checkout(session);
                case 4 -> orderCli.runOrders(session);
                case 5 -> profileCli.run(session);
                default -> io.printUnknownOption();
            }
        });
    }

    private void printCustomerMenu() {
        io.printHeader("Customer Menu");
        io.printLine("1. Browse and shop");
        io.printLine("2. My cart");
        io.printLine("3. Checkout");
        io.printLine("4. My orders");
        io.printLine("5. My profile");
        io.printLine("0. Log out");
    }
}
