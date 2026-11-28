package org.example.model;

import java.util.List;

public record ProductDetails(
        String name,
        String description,
        String brand,
        Category category,
        Money price,
        List<String> imageUrls) {

    public ProductDetails {
        name = Validation.requireNonBlank(name, "Product name");
        description = description == null ? "" : description.trim();
        brand = brand == null ? "" : brand.trim();
        Validation.requireNonNull(category, "Category");
        Validation.requireNonNull(price, "Price");
        imageUrls = imageUrls == null ? List.of() : List.copyOf(imageUrls);
    }
}
