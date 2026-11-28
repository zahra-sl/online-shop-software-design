package org.example.model;

public final class ProductFilter {

    private final Category category;
    private final Money minPrice;
    private final Money maxPrice;
    private final String brand;
    private final Rating minRating;
    private final boolean inStockOnly;

    private ProductFilter(
            Category category,
            Money minPrice,
            Money maxPrice,
            String brand,
            Rating minRating,
            boolean inStockOnly) {
        if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        this.category = category;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.brand = brand;
        this.minRating = minRating;
        this.inStockOnly = inStockOnly;
    }

    public static ProductFilter none() {
        return new ProductFilter(null, null, null, null, null, false);
    }

    public ProductFilter withCategory(Category newCategory) {
        return new ProductFilter(newCategory, minPrice, maxPrice, brand, minRating, inStockOnly);
    }

    public ProductFilter withPriceRange(Money newMinPrice, Money newMaxPrice) {
        return new ProductFilter(category, newMinPrice, newMaxPrice, brand, minRating, inStockOnly);
    }

    public ProductFilter withBrand(String newBrand) {
        return new ProductFilter(category, minPrice, maxPrice, newBrand, minRating, inStockOnly);
    }

    public ProductFilter withMinRating(Rating newMinRating) {
        return new ProductFilter(category, minPrice, maxPrice, brand, newMinRating, inStockOnly);
    }

    public ProductFilter onlyInStock() {
        return new ProductFilter(category, minPrice, maxPrice, brand, minRating, true);
    }

    public boolean matches(Product product) {
        return matchesCategory(product)
                && matchesPrice(product)
                && matchesBrand(product)
                && matchesRating(product)
                && (!inStockOnly || product.getStock() > 0);
    }

    private boolean matchesCategory(Product product) {
        return category == null || category.equals(product.getCategory());
    }

    private boolean matchesPrice(Product product) {
        Money price = product.getPrice();
        boolean aboveMinimum = minPrice == null || !minPrice.isGreaterThan(price);
        boolean belowMaximum = maxPrice == null || !price.isGreaterThan(maxPrice);
        return aboveMinimum && belowMaximum;
    }

    private boolean matchesBrand(Product product) {
        return brand == null || brand.equalsIgnoreCase(product.getBrand());
    }

    private boolean matchesRating(Product product) {
        return minRating == null || product.getAverageRating() >= minRating.value();
    }
}
