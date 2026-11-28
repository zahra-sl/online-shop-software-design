package org.example.service;

import java.util.List;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.model.Session;
import org.example.model.User;

public class ReviewService {

    private final ProductService productService;
    private final OrderService orderService;
    private long nextReviewId = 1;

    public ReviewService(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    public Review addReview(Session session, long productId, String text) {
        User customer = session.requireCustomer();
        Product product = productService.getProduct(productId);
        ensurePurchased(customer, productId);
        Review review = new Review(nextReviewId, customer, text);
        nextReviewId++;
        product.addReview(review);
        return review;
    }

    public void rateProduct(Session session, long productId, Rating rating) {
        User customer = session.requireCustomer();
        Product product = productService.getProduct(productId);
        ensurePurchased(customer, productId);
        product.rate(customer.getId(), rating);
    }

    public List<Review> getReviews(long productId) {
        return productService.getProduct(productId).getReviews();
    }

    private void ensurePurchased(User customer, long productId) {
        if (!orderService.hasPurchased(customer.getId(), productId)) {
            throw new IllegalStateException("You can only review products you have purchased");
        }
    }
}
