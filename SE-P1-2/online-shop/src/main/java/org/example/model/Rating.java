package org.example.model;

public record Rating(int value) {

    private static final int MIN_VALUE = 1;
    private static final int MAX_VALUE = 5;

    public Rating {
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Rating must be between " + MIN_VALUE + " and " + MAX_VALUE);
        }
    }
}
