package org.example.service;

import java.util.List;
import org.example.model.InventoryChange;
import org.example.model.Product;
import org.example.model.Session;
import org.example.model.User;

public class InventoryService {

    private final ProductService productService;

    public InventoryService(ProductService productService) {
        this.productService = productService;
    }

    public List<Product> getInventory(Session session) {
        return productService.getAllProducts(session);
    }

    public void adjustStock(Session session, long productId, int delta) {
        User manager = session.requireManager();
        productService.getProduct(productId).adjustStock(delta, manager.getId());
    }

    public List<InventoryChange> getStockHistory(Session session, long productId) {
        session.requireManager();
        return productService.getProduct(productId).getStockHistory();
    }
}
