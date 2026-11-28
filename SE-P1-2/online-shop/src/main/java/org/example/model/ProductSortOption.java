package org.example.model;

import java.util.Comparator;
import java.util.List;

public enum ProductSortOption {
    CHEAPEST("Cheapest", Comparator.comparing(Product::getPrice)),
    MOST_EXPENSIVE("Most expensive", Comparator.comparing(Product::getPrice).reversed()),
    NEWEST("Newest", Comparator.comparing(Product::getCreatedAt)
            .thenComparingLong(Product::getId)
            .reversed()),
    MOST_POPULAR("Most popular", Comparator.comparingInt(Product::getUnitsSold).reversed()),
    HIGHEST_RATED("Highest rated", Comparator.comparingDouble(Product::getAverageRating)
            .reversed());

    private final String label;
    private final Comparator<Product> order;

    ProductSortOption(String label, Comparator<Product> order) {
        this.label = label;
        this.order = order;
    }

    public String getLabel() {
        return label;
    }

    public List<Product> sort(List<Product> products) {
        return products.stream().sorted(order).toList();
    }
}
