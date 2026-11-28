package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValueObjectsTest {

    @Test
    void moneyEqualityIgnoresHowTheAmountWasWritten() {
        assertEquals(Money.of("10"), Money.of("10.00"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "1.234", "abc", ""})
    void moneyRejectsInvalidAmounts(String text) {
        assertThrows(IllegalArgumentException.class, () -> Money.of(text));
    }

    @Test
    void moneyAddsAndMultiplies() {
        assertEquals(Money.of("35.50"), Money.of("10.50").add(Money.of("25")));
        assertEquals(Money.of("31.50"), Money.of("10.50").multiply(3));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void quantityMustBeAtLeastOne(int value) {
        assertThrows(IllegalArgumentException.class, () -> new Quantity(value));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6, -1})
    void ratingOutsideOneToFiveIsRejected(int value) {
        assertThrows(IllegalArgumentException.class, () -> new Rating(value));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5})
    void ratingBoundariesAreAccepted(int value) {
        assertEquals(value, new Rating(value).value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"no-at-sign", "a@b", "@shop.test", "a b@shop.test"})
    void emailWithWrongFormatIsRejected(String text) {
        assertThrows(IllegalArgumentException.class, () -> new Email(text));
    }

    @Test
    void emailIsNormalizedSoDuplicatesAreDetected() {
        assertEquals(new Email("a@shop.test"), new Email("  A@Shop.TEST "));
    }

    @Test
    void contactInfoNeedsEmailOrPhone() {
        assertThrows(IllegalArgumentException.class, () -> ContactInfo.of("", " "));
    }

    @Test
    void contactInfoAcceptsEitherEmailOrPhoneAlone() {
        assertTrue(ContactInfo.of("a@shop.test", "").matches("A@shop.test"));
        assertTrue(ContactInfo.of("", "09121234567").matches("09121234567"));
    }

    @Test
    void passwordIsNotStoredInPlainText() {
        PasswordHash hash = PasswordHash.fromPlainText("secret");

        assertTrue(hash.matches("secret"));
        assertFalse(hash.matches("wrong"));
        assertFalse(hash.toString().contains("secret"));
    }

    @Test
    void samePasswordGetsDifferentSalts() {
        PasswordHash first = PasswordHash.fromPlainText("secret");
        PasswordHash second = PasswordHash.fromPlainText("secret");

        assertFalse(first.equals(second));
    }

    @Test
    void addressRejectsInvalidPostalCodeAndEmptyFields() {
        PhoneNumber phone = new PhoneNumber("09121234567");

        assertThrows(IllegalArgumentException.class, () ->
                new Address("Home", "Ali", phone, "Iran", "Tehran", "St 1", "12"));
        assertThrows(IllegalArgumentException.class, () ->
                new Address(" ", "Ali", phone, "Iran", "Tehran", "St 1", "12345"));
    }

    @Test
    void addressesWithSameValuesAreEqual() {
        PhoneNumber phone = new PhoneNumber("09121234567");

        assertEquals(
                new Address("Home", "Ali", phone, "Iran", "Tehran", "St 1", "12345"),
                new Address("Home", "Ali", phone, "Iran", "Tehran", "St 1", "12345"));
    }

    @Test
    void searchTermMayHaveExactlyOneHundredCharacters() {
        assertEquals(100, new SearchTerm("x".repeat(100)).value().length());
        assertThrows(IllegalArgumentException.class, () -> new SearchTerm("x".repeat(101)));
        assertThrows(IllegalArgumentException.class, () -> new SearchTerm(" "));
    }

    @Test
    void entitiesAreIdentifiedByIdNotByAttributes() {
        assertEquals(new Category(1, "Books", true), new Category(1, "Renamed", false));
        assertFalse(new Category(1, "Books", true).equals(new Category(2, "Books", true)));
    }
}
