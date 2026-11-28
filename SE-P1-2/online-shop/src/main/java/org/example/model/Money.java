package org.example.model;

import java.math.BigDecimal;

public record Money(BigDecimal amount) implements Comparable<Money> {

    public static final Money ZERO = new Money(BigDecimal.ZERO);
    private static final int SCALE = 2;

    public Money {
        Validation.requireNonNull(amount, "Amount");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + amount);
        }
        if (amount.stripTrailingZeros().scale() > SCALE) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than " + SCALE + " decimals: " + amount);
        }
        amount = amount.setScale(SCALE);
    }

    public static Money of(String text) {
        String amountText = Validation.requireNonBlank(text, "Amount");
        try {
            return new Money(new BigDecimal(amountText));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a valid amount: " + amountText, e);
        }
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money multiply(int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
