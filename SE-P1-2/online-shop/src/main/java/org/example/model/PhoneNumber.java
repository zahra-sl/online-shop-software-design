package org.example.model;

import java.util.regex.Pattern;

public record PhoneNumber(String value) {

    private static final Pattern FORMAT = Pattern.compile("^\\+?\\d{10,15}$");

    public PhoneNumber {
        value = Validation.requireNonBlank(value, "Phone number");
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Phone number is not valid: " + value);
        }
    }
}
