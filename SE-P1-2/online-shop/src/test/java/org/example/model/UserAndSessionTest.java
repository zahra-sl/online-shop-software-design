package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class UserAndSessionTest {

    private final User user = new User(
            1,
            "Sara Ahmadi",
            ContactInfo.of("sara@shop.test", ""),
            PasswordHash.fromPlainText("secret"),
            UserRole.CUSTOMER);

    private static Address address(String title) {
        return new Address(
                title, "Sara", new PhoneNumber("09121234567"), "Iran", "Tehran", "St 1", "12345");
    }

    @Test
    void userExposesNoPasswordGetter() {
        boolean hasPasswordGetter = Arrays.stream(User.class.getMethods())
                .anyMatch(method -> method.getName().toLowerCase().contains("getpassword"));

        assertFalse(hasPasswordGetter);
    }

    @Test
    void publicNameHidesTheFamilyName() {
        assertEquals("Sara", user.getPublicName());
    }

    @Test
    void profileEditRejectsEmptyNameAndKeepsOldData() {
        assertThrows(IllegalArgumentException.class, () ->
                user.updateProfile(" ", ContactInfo.of("new@shop.test", "")));

        assertEquals("Sara Ahmadi", user.getFullName());
        assertTrue(user.getContactInfo().matches("sara@shop.test"));
    }

    @Test
    void firstAddressBecomesDefault() {
        long first = user.addAddress(address("Home"));
        long second = user.addAddress(address("Work"));

        assertTrue(user.isDefaultAddress(first));
        assertFalse(user.isDefaultAddress(second));
    }

    @Test
    void removingTheDefaultPromotesAnotherAddress() {
        long first = user.addAddress(address("Home"));
        long second = user.addAddress(address("Work"));

        user.removeAddress(first);

        assertTrue(user.isDefaultAddress(second));
    }

    @Test
    void removingTheLastAddressLeavesNoDefault() {
        long only = user.addAddress(address("Home"));

        user.removeAddress(only);

        assertTrue(user.getAddresses().isEmpty());
        assertFalse(user.isDefaultAddress(only));
    }

    @Test
    void editingAnAddressKeepsItsKeyAndDefaultMark() {
        long id = user.addAddress(address("Home"));

        user.replaceAddress(id, address("New Home"));

        assertEquals("New Home", user.getAddress(id).title());
        assertTrue(user.isDefaultAddress(id));
    }

    @Test
    void unknownAddressIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> user.getAddress(404));
        assertThrows(IllegalArgumentException.class, () -> user.removeAddress(404));
        assertThrows(IllegalArgumentException.class, () -> user.setDefaultAddress(404));
    }

    @Test
    void returnedAddressBookCannotChangeTheUser() {
        assertThrows(UnsupportedOperationException.class, () ->
                user.getAddresses().put(1L, address("Hack")));
    }

    @Test
    void endedSessionIsRefused() {
        Session session = new Session(user);

        session.end();

        assertFalse(session.isActive());
        assertThrows(IllegalStateException.class, session::requireUser);
        assertThrows(IllegalStateException.class, session::requireCustomer);
    }

    @Test
    void customerIsNotAManagerAndViceVersa() {
        User manager = new User(
                2,
                "Boss",
                ContactInfo.of("boss@shop.test", ""),
                PasswordHash.fromPlainText("secret"),
                UserRole.MANAGER);

        assertThrows(IllegalStateException.class, () -> new Session(user).requireManager());
        assertThrows(IllegalStateException.class, () -> new Session(manager).requireCustomer());
    }

    @Test
    void reviewKeepsOnlyThePublicNameAndLimitsItsLength() {
        Review review = new Review(1, user, "Good");

        assertEquals("Sara", review.getAuthorName());
        assertThrows(IllegalArgumentException.class, () -> new Review(2, user, " "));
        assertEquals(500, new Review(3, user, "x".repeat(500)).getText().length());
        assertThrows(IllegalArgumentException.class, () -> new Review(4, user, "x".repeat(501)));
    }
}
