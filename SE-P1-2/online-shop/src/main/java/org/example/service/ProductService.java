package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;
import org.example.model.SearchTerm;
import org.example.model.Session;
import org.example.model.User;
import org.example.model.Validation;

public class ProductService {

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private final Map<Long, Category> categories = new LinkedHashMap<>();
    private long nextProductId = 1;
    private long nextCategoryId = 1;

    public Category createCategory(String name, boolean active) {
        Category category = new Category(nextCategoryId, name, active);
        categories.put(nextCategoryId, category);
        nextCategoryId++;
        return category;
    }

    public List<Category> getActiveCategories() {
        return categories.values().stream().filter(Category::isActive).toList();
    }

    public Category getCategory(long categoryId) {
        Category category = categories.get(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Category " + categoryId + " does not exist");
        }
        return category;
    }

    public Product getProduct(long productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product " + productId + " does not exist");
        }
        return product;
    }

    public List<Product> getActiveProducts() {
        return activeProductsMatching(product -> true);
    }

    public List<Product> searchProducts(String searchText) {
        SearchTerm term = new SearchTerm(searchText);
        return activeProductsMatching(term::matches);
    }

    public List<Product> filterProducts(ProductFilter filter) {
        return activeProductsMatching(filter::matches);
    }

    public List<Product> getActiveProductsSorted(ProductSortOption sortOption) {
        return sortOption.sort(getActiveProducts());
    }

    public List<Product> getActiveProductsInCategory(long categoryId) {
        Category category = getCategory(categoryId);
        return activeProductsMatching(product -> category.equals(product.getCategory()));
    }

    public List<Product> getAllProducts(Session session) {
        session.requireManager();
        return List.copyOf(products.values());
    }

    public Product createProduct(Session session, ProductDetails details, int initialStock) {
        session.requireManager();
        Product product = new Product(nextProductId, details, initialStock);
        products.put(nextProductId, product);
        nextProductId++;
        return product;
    }

    public void updateProduct(
            Session session, long productId, ProductDetails details, int newStock) {
        User manager = session.requireManager();
        Validation.requireNonNull(details, "Product details");
        Product product = getProduct(productId);
        product.changeStockTo(newStock, manager.getId());
        product.updateDetails(details);
    }

    public void deactivateProduct(Session session, long productId) {
        session.requireManager();
        getProduct(productId).deactivate();
    }

    private List<Product> activeProductsMatching(Predicate<Product> condition) {
        return products.values().stream()
                .filter(Product::isActive)
                .filter(condition)
                .toList();
    }
}
