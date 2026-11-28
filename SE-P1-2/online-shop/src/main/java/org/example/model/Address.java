package org.example.model;

import java.util.regex.Pattern;

public record Address(
        String title,
        String recipientName,
        PhoneNumber phoneNumber,
        String country,
        String city,
        String street,
        String postalCode) {

    private static final Pattern POSTAL_CODE_FORMAT = Pattern.compile("^\\d{5,10}$");

    public Address {
        title = Validation.requireNonBlank(title, "Address title");
        recipientName = Validation.requireNonBlank(recipientName, "Recipient name");
        Validation.requireNonNull(phoneNumber, "Phone number");
        country = Validation.requireNonBlank(country, "Country");
        city = Validation.requireNonBlank(city, "City");
        street = Validation.requireNonBlank(street, "Street");
        postalCode = Validation.requireNonBlank(postalCode, "Postal code");
        if (!POSTAL_CODE_FORMAT.matcher(postalCode).matches()) {
            throw new IllegalArgumentException("Postal code is not valid: " + postalCode);
        }
    }

    public String describe() {
        return title + ": " + recipientName + " (" + phoneNumber.value() + "), "
                + street + ", " + city + ", " + country + ", " + postalCode;
    }
}
