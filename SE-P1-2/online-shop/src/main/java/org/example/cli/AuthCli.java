package org.example.cli;

import java.util.Optional;
import org.example.model.ContactInfo;
import org.example.model.RecoveryLink;
import org.example.model.Session;
import org.example.service.UserService;

public class AuthCli {

    private final ConsoleIO io;
    private final UserService userService;

    public AuthCli(ConsoleIO io, UserService userService) {
        this.io = io;
        this.userService = userService;
    }

    public void register() {
        io.printHeader("Register");
        String fullName = io.readLine("Full name");
        String email = io.readLine("Email (Enter to skip)");
        String phone = io.readLine("Mobile number (Enter to skip)");
        String password = io.readLine("Password");
        userService.registerCustomer(fullName, ContactInfo.of(email, phone), password);
        io.printLine("Your account has been created. You can log in now.");
    }

    public Optional<Session> login() {
        io.printHeader("Log in");
        String identifier = io.readLine("Email or mobile number");
        String password = io.readLine("Password");
        try {
            Session session = userService.login(identifier, password);
            io.printLine("Welcome, " + session.requireUser().getPublicName() + "!");
            return Optional.of(session);
        } catch (IllegalArgumentException e) {
            io.printLine("Error: " + e.getMessage());
            return Optional.empty();
        }
    }

    public void logout(Session session) {
        userService.logout(session);
        io.printLine("You have been logged out.");
    }

    public void recoverPassword() {
        io.printHeader("Forgot password");
        String identifier = io.readLine("Registered email or mobile number");
        RecoveryLink link = userService.requestPasswordRecovery(identifier);
        io.printLine("[Simulated message] Your recovery link: https://shop.test/recover/"
                + link.token());
        String token = io.readLine("Paste the part after /recover/");
        String newPassword = io.readLine("New password");
        userService.resetPassword(token, newPassword);
        io.printLine("Your password has been changed. You can log in now.");
    }
}
