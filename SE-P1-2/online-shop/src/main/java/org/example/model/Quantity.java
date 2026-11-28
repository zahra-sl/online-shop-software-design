package org.example.model;

public record Quantity(int value) {

    private static final int MIN_VALUE = 1;

    public Quantity {
        if (value < MIN_VALUE) {
            throw new IllegalArgumentException("Quantity must be at least " + MIN_VALUE);
        }
    }

    public Quantity add(Quantity other) {
        return new Quantity(value + other.value);
    }
}
