package org.example.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.ContactInfo;
import org.example.model.RecoveryLink;
import org.example.model.Session;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private final UserService users = new UserService();

    private void registerAli() {
        users.registerCustomer("Ali Karimi", ContactInfo.of("ali@shop.test", "09121234567"), "pw");
    }

    @Test
    void us1RegisteredCustomerCanLogInWithEmailOrPhone() {
        registerAli();

        assertTrue(users.login("ali@shop.test", "pw").isActive());
        assertTrue(users.login("09121234567", "pw").isActive());
    }

    @Test
    void us1DuplicateEmailOrPhoneIsRejected() {
        registerAli();

        assertThrows(IllegalArgumentException.class, () -> users.registerCustomer(
                "Other", ContactInfo.of("ALI@shop.test", ""), "pw"));
        assertThrows(IllegalArgumentException.class, () -> users.registerCustomer(
                "Other", ContactInfo.of("", "09121234567"), "pw"));
    }

    @Test
    void us1EmptyPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> users.registerCustomer(
                "Ali", ContactInfo.of("ali@shop.test", ""), " "));
    }

    @Test
    void us2EmptyLoginFieldsAreRejected() {
        registerAli();

        assertThrows(IllegalArgumentException.class, () -> users.login("", "pw"));
        assertThrows(IllegalArgumentException.class, () -> users.login("ali@shop.test", ""));
    }

    @Test
    void us2WrongPasswordAndUnknownUserGiveTheSameError() {
        registerAli();

        String wrongPassword = assertThrows(IllegalArgumentException.class, () ->
                users.login("ali@shop.test", "nope")).getMessage();
        String unknownUser = assertThrows(IllegalArgumentException.class, () ->
                users.login("nobody@shop.test", "pw")).getMessage();

        assertEquals(wrongPassword, unknownUser);
    }

    @Test
    void us3AfterLogoutTheSessionHasNoAccess() {
        registerAli();
        Session session = users.login("ali@shop.test", "pw");

        users.logout(session);

        assertThrows(IllegalStateException.class, () -> users.getProfile(session));
    }

    @Test
    void us4RecoveryChangesThePasswordAndLinkWorksOnce() {
        registerAli();
        RecoveryLink link = users.requestPasswordRecovery("ali@shop.test");

        users.resetPassword(link.token(), "new-pw");

        assertDoesNotThrow(() -> users.login("ali@shop.test", "new-pw"));
        assertThrows(IllegalArgumentException.class, () -> users.login("ali@shop.test", "pw"));
        assertThrows(IllegalArgumentException.class, () ->
                users.resetPassword(link.token(), "again"));
    }

    @Test
    void us4RecoveryRequiresARegisteredContact() {
        assertThrows(IllegalArgumentException.class, () ->
                users.requestPasswordRecovery("nobody@shop.test"));
    }

    @Test
    void us6ProfileEditValidatesAndRejectsAnothersContact() {
        registerAli();
        users.registerCustomer("Mina", ContactInfo.of("mina@shop.test", ""), "pw");
        Session ali = users.login("ali@shop.test", "pw");

        assertThrows(IllegalArgumentException.class, () ->
                users.updateProfile(ali, "Ali", ContactInfo.of("mina@shop.test", "")));
        assertThrows(IllegalArgumentException.class, () ->
                users.updateProfile(ali, " ", ContactInfo.of("ali@shop.test", "")));

        users.updateProfile(ali, "Ali New", ContactInfo.of("ali@shop.test", ""));
        assertEquals("Ali New", users.getProfile(ali).getFullName());
    }

    @Test
    void us7CustomersManageOnlyTheirOwnAddresses() {
        registerAli();
        users.registerCustomer("Mina", ContactInfo.of("mina@shop.test", ""), "pw");
        Session ali = users.login("ali@shop.test", "pw");
        Session mina = users.login("mina@shop.test", "pw");

        long addressId = users.addAddress(ali, TestShop.address());

        assertTrue(users.getAddresses(mina).isEmpty());
        assertFalse(users.getAddresses(ali).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> users.removeAddress(mina, addressId));
    }
}
