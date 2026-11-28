package org.example.model;

import java.util.Locale;

public record SearchTerm(String value) {

    private static final int MAX_LENGTH = 100;

    public SearchTerm {
        value = Validation.requireNonBlank(value, "Search term");
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Search term cannot be longer than " + MAX_LENGTH + " characters");
        }
    }

    public boolean matches(Product product) {
        String searchable = product.getName() + " " + product.getDescription() + " "
                + product.getBrand();
        return searchable.toLowerCase(Locale.ROOT).contains(value.toLowerCase(Locale.ROOT));
    }
}
