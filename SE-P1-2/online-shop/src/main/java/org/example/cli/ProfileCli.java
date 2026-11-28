package org.example.cli;

import java.util.Map;
import org.example.model.Address;
import org.example.model.ContactInfo;
import org.example.model.PhoneNumber;
import org.example.model.Session;
import org.example.model.User;
import org.example.service.UserService;

public class ProfileCli {

    private final ConsoleIO io;
    private final UserService userService;

    public ProfileCli(ConsoleIO io, UserService userService) {
        this.io = io;
        this.userService = userService;
    }

    public void run(Session session) {
        io.runMenu(this::printMenu, choice -> handleChoice(choice, session));
    }

    private void printMenu() {
        io.printHeader("My Profile");
        io.printLine("1. View profile");
        io.printLine("2. Edit profile");
        io.printLine("3. View addresses");
        io.printLine("4. Add address");
        io.printLine("5. Edit address");
        io.printLine("6. Remove address");
        io.printLine("7. Choose default address");
        io.printLine("0. Back");
    }

    private void handleChoice(int choice, Session session) {
        switch (choice) {
            case 1 -> showProfile(session);
            case 2 -> editProfile(session);
            case 3 -> showAddresses(session);
            case 4 -> addAddress(session);
            case 5 -> editAddress(session);
            case 6 -> removeAddress(session);
            case 7 -> chooseDefaultAddress(session);
            default -> io.printUnknownOption();
        }
    }

    private void showProfile(Session session) {
        User user = userService.getProfile(session);
        io.printLine("Name: " + user.getFullName());
        io.printLine(user.getContactInfo().describe());
        io.printLine("Member since: " + user.getCreatedAt().toLocalDate());
    }

    private void editProfile(Session session) {
        String fullName = io.readLine("New full name");
        String email = io.readLine("New email (Enter to skip)");
        String phone = io.readLine("New mobile number (Enter to skip)");
        userService.updateProfile(session, fullName, ContactInfo.of(email, phone));
        io.printLine("Your profile has been updated.");
    }

    private void showAddresses(Session session) {
        Map<Long, Address> addresses = userService.getAddresses(session);
        if (addresses.isEmpty()) {
            io.printLine("You have no addresses yet.");
        }
        User user = userService.getProfile(session);
        addresses.forEach((addressId, address) -> {
            String defaultMark = user.isDefaultAddress(addressId) ? " [default]" : "";
            io.printLine("#" + addressId + " " + address.describe() + defaultMark);
        });
    }

    private void addAddress(Session session) {
        long addressId = userService.addAddress(session, readAddress());
        io.printLine("Address #" + addressId + " has been added.");
    }

    private void editAddress(Session session) {
        long addressId = io.readLong("Address id");
        userService.updateAddress(session, addressId, readAddress());
        io.printLine("The address has been updated.");
    }

    private void removeAddress(Session session) {
        userService.removeAddress(session, io.readLong("Address id"));
        io.printLine("The address has been removed.");
    }

    private void chooseDefaultAddress(Session session) {
        userService.setDefaultAddress(session, io.readLong("Address id"));
        io.printLine("The default address has been changed.");
    }

    private Address readAddress() {
        String title = io.readLine("Title (e.g. Home)");
        String recipientName = io.readLine("Recipient name");
        String phone = io.readLine("Phone number");
        String country = io.readLine("Country");
        String city = io.readLine("City");
        String street = io.readLine("Street address");
        String postalCode = io.readLine("Postal code");
        return new Address(
                title, recipientName, new PhoneNumber(phone), country, city, street, postalCode);
    }
}
