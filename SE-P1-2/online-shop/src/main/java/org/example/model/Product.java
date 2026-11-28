package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Product {

    private final long id;
    private ProductDetails details;
    private int stock;
    private int unitsSold;
    private boolean active = true;
    private final LocalDateTime createdAt;
    private final List<Review> reviews = new ArrayList<>();
    private final Map<Long, Rating> ratingsByCustomer = new HashMap<>();
    private final List<InventoryChange> stockHistory = new ArrayList<>();

    public Product(long id, ProductDetails details, int initialStock) {
        if (initialStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.id = id;
        this.details = Validation.requireNonNull(details, "Product details");
        this.stock = initialStock;
        this.createdAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return details.name();
    }

    public String getDescription() {
        return details.description();
    }

    public String getBrand() {
        return details.brand();
    }

    public Category getCategory() {
        return details.category();
    }

    public Money getPrice() {
        return details.price();
    }

    public List<String> getImageUrls() {
        return details.imageUrls();
    }

    public int getStock() {
        return stock;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isAvailable() {
        return active && stock > 0;
    }

    public double getAverageRating() {
        return ratingsByCustomer.values().stream()
                .mapToInt(Rating::value)
                .average()
                .orElse(0);
    }

    public int getRatingCount() {
        return ratingsByCustomer.size();
    }

    public List<Review> getReviews() {
        return List.copyOf(reviews);
    }

    public List<InventoryChange> getStockHistory() {
        return List.copyOf(stockHistory);
    }

    public void ensurePurchasable(Quantity quantity) {
        if (!active) {
            throw new IllegalArgumentException(getName() + " is not available for purchase");
        }
        if (quantity.value() > stock) {
            throw new IllegalArgumentException(
                    "Not enough stock for " + getName() + ": only " + stock + " left");
        }
    }

    public void updateDetails(ProductDetails newDetails) {
        details = Validation.requireNonNull(newDetails, "Product details");
    }

    public void adjustStock(int delta, long managerId) {
        if (delta == 0) {
            throw new IllegalArgumentException("Stock change cannot be zero");
        }
        if (stock + delta < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot go below zero: only " + stock + " in stock");
        }
        changeStockTo(stock + delta, managerId);
    }

    public void changeStockTo(int newStock, long managerId) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        if (newStock == stock) {
            return;
        }
        stockHistory.add(new InventoryChange(managerId, stock, newStock, LocalDateTime.now()));
        stock = newStock;
    }

    public void sell(Quantity quantity) {
        ensurePurchasable(quantity);
        stock -= quantity.value();
        unitsSold += quantity.value();
    }

    public void deactivate() {
        active = false;
    }

    public void addReview(Review review) {
        reviews.add(Validation.requireNonNull(review, "Review"));
    }

    public void rate(long customerId, Rating rating) {
        ratingsByCustomer.put(customerId, Validation.requireNonNull(rating, "Rating"));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Product product && id == product.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
