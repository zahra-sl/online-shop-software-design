package org.example.service;

import java.util.List;
import java.util.Locale;
import org.example.model.Address;
import org.example.model.Category;
import org.example.model.ContactInfo;
import org.example.model.Money;
import org.example.model.PhoneNumber;
import org.example.model.ProductDetails;
import org.example.model.Session;

public class SampleDataLoader {

    public static final String MANAGER_EMAIL = "manager@shop.test";
    public static final String MANAGER_PASSWORD = "manager123";
    public static final String CUSTOMER_EMAIL = "sara@shop.test";
    public static final String CUSTOMER_PASSWORD = "sara1234";

    private final UserService userService;
    private final ProductService productService;

    public SampleDataLoader(UserService userService, ProductService productService) {
        this.userService = userService;
        this.productService = productService;
    }

    public void load() {
        userService.createManager(
                "Shop Manager", ContactInfo.of(MANAGER_EMAIL, ""), MANAGER_PASSWORD);
        Session managerSession = userService.login(MANAGER_EMAIL, MANAGER_PASSWORD);
        loadCatalog(managerSession);
        userService.logout(managerSession);
        loadCustomer();
    }

    private void loadCustomer() {
        userService.registerCustomer(
                "Sara Ahmadi", ContactInfo.of(CUSTOMER_EMAIL, "09120000000"), CUSTOMER_PASSWORD);
        Session customerSession = userService.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
        userService.addAddress(customerSession, new Address(
                "Home",
                "Sara Ahmadi",
                new PhoneNumber("09120000000"),
                "Iran",
                "Tehran",
                "Valiasr St, No. 20",
                "1234567890"));
        userService.logout(customerSession);
    }

    private void loadCatalog(Session managerSession) {
        Category laptops = productService.createCategory("Laptops", true);
        Category phones = productService.createCategory("Phones", true);
        Category books = productService.createCategory("Books", true);
        productService.createCategory("Archived", false);
        productService.createCategory("Tablets", true);

        productService.createProduct(
                managerSession, sampleDetails("ThinkPad E14", "Lenovo", laptops, "45000.00"), 5);
        productService.createProduct(
                managerSession, sampleDetails("MacBook Air", "Apple", laptops, "90000.00"), 2);
        productService.createProduct(
                managerSession, sampleDetails("Galaxy A55", "Samsung", phones, "20000.00"), 10);
        productService.createProduct(
                managerSession, sampleDetails("Clean Code", "Prentice Hall", books, "1500.00"), 30);
        productService.createProduct(
                managerSession, sampleDetails("Sold-out Phone", "Nokia", phones, "5000.00"), 0);
    }

    private static ProductDetails sampleDetails(
            String name, String brand, Category category, String price) {
        return new ProductDetails(
                name,
                brand + " " + category.getName().toLowerCase(Locale.ROOT),
                brand,
                category,
                Money.of(price),
                List.of("images/" + name.replace(' ', '-') + ".jpg"));
    }
}
