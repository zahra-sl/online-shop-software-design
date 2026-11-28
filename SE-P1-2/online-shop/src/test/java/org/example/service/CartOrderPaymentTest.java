package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.model.Checkout;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.Quantity;
import org.example.model.Rating;
import org.example.model.Session;
import org.junit.jupiter.api.Test;

class CartOrderPaymentTest {

    private final TestShop shop = new TestShop();
    private final Product laptop = shop.product("Laptop", "500", 3);
    private final Product book = shop.product("Book", "100", 10);
    private final Session ali = shop.customer("ali");

    private Checkout checkoutWithAddress(Session customer) {
        return shop.orders.selectShippingAddress(
                customer, shop.orders.startCheckout(customer), shop.onlyAddressId(customer));
    }

    @Test
    void us15To19CartOperationsWorkThroughTheService() {
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(1));
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(1));
        shop.carts.addProduct(ali, book.getId(), new Quantity(2));
        assertEquals(Money.of("1200"), shop.carts.getCart(ali).getTotal());

        shop.carts.changeQuantity(ali, laptop.getId(), new Quantity(3));
        assertEquals(Money.of("1700"), shop.carts.getCart(ali).getTotal());

        shop.carts.removeProduct(ali, book.getId());
        assertEquals(1, shop.carts.getCart(ali).getItems().size());

        shop.carts.emptyCart(ali);
        assertTrue(shop.carts.getCart(ali).isEmpty());
        assertEquals(Money.ZERO, shop.carts.getCart(ali).getTotal());
    }

    @Test
    void us15UnknownProductAndExcessQuantityAreRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                shop.carts.addProduct(ali, 404, new Quantity(1)));
        assertThrows(IllegalArgumentException.class, () ->
                shop.carts.addProduct(ali, laptop.getId(), new Quantity(4)));
    }

    @Test
    void us16CartsArePrivateToEachCustomer() {
        Session mina = shop.customer("mina");
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(1));

        assertTrue(shop.carts.getCart(mina).isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
                shop.carts.removeProduct(mina, laptop.getId()));
    }

    @Test
    void us16LoggedOutCustomerHasNoCartAccess() {
        shop.users.logout(ali);

        assertThrows(IllegalStateException.class, () -> shop.carts.getCart(ali));
    }

    @Test
    void us20CheckoutNeedsANonEmptyCartWithAvailableProducts() {
        assertThrows(IllegalStateException.class, () -> shop.orders.startCheckout(ali));

        shop.carts.addProduct(ali, laptop.getId(), new Quantity(3));
        shop.inventory.adjustStock(shop.manager, laptop.getId(), -1);
        assertThrows(IllegalArgumentException.class, () -> shop.orders.startCheckout(ali));

        shop.carts.changeQuantity(ali, laptop.getId(), new Quantity(1));
        shop.products.deactivateProduct(shop.manager, laptop.getId());
        assertThrows(IllegalArgumentException.class, () -> shop.orders.startCheckout(ali));
    }

    @Test
    void us20ManagerCannotCheckOut() {
        assertThrows(IllegalStateException.class, () -> shop.orders.startCheckout(shop.manager));
    }

    @Test
    void us21AddressMustBelongToTheCustomer() {
        Session mina = shop.customer("mina");
        shop.users.removeAddress(mina, shop.onlyAddressId(mina));
        long minasFirstAddressKey = shop.users.addAddress(mina, TestShop.address());
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(1));
        Checkout checkout = shop.orders.startCheckout(ali);

        assertEquals(2, minasFirstAddressKey);
        assertThrows(IllegalArgumentException.class, () ->
                shop.orders.selectShippingAddress(ali, checkout, minasFirstAddressKey));
    }

    @Test
    void us21OrderCannotBePlacedWithoutAnAddress() {
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(1));
        Checkout checkout = shop.orders.startCheckout(ali);

        assertThrows(IllegalStateException.class, () -> shop.orders.placeOrder(ali, checkout));
        assertEquals(3, laptop.getStock());
        assertFalse(shop.carts.getCart(ali).isEmpty());
    }

    @Test
    void us22FinalAmountIsCalculatedBySystem() {
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(2));
        shop.carts.addProduct(ali, book.getId(), new Quantity(1));

        assertEquals(Money.of("1100"), shop.orders.startCheckout(ali).getFinalAmount());
    }

    @Test
    void placingAnOrderReducesStockAndEmptiesTheCart() {
        Order order = shop.orders.placeOrder(ali, placedCheckout());

        assertEquals(1, laptop.getStock());
        assertTrue(shop.carts.getCart(ali).isEmpty());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(Money.of("1000"), order.getTotalAmount());
    }

    private Checkout placedCheckout() {
        shop.carts.addProduct(ali, laptop.getId(), new Quantity(2));
        return checkoutWithAddress(ali);
    }

    @Test
    void staleCheckoutIsRefusedAndChangesNothing() {
        Checkout checkout = placedCheckout();
        shop.carts.addProduct(ali, book.getId(), new Quantity(1));

        assertThrows(IllegalStateException.class, () -> shop.orders.placeOrder(ali, checkout));
        assertEquals(3, laptop.getStock());
    }

    @Test
    void checkoutWithChangedPriceIsRefused() {
        Checkout checkout = placedCheckout();
        shop.products.updateProduct(shop.manager, laptop.getId(), shop.details("Laptop", "1"), 3);

        assertThrows(IllegalStateException.class, () -> shop.orders.placeOrder(ali, checkout));
    }

    @Test
    void anotherCustomersCheckoutIsRefused() {
        Checkout checkout = placedCheckout();
        Session mina = shop.customer("mina");
        shop.carts.addProduct(mina, book.getId(), new Quantity(1));

        assertThrows(IllegalStateException.class, () -> shop.orders.placeOrder(mina, checkout));
    }

    @Test
    void us23SuccessfulPaymentMarksTheOrderPaidForTheOrderAmount() {
        long orderId = shop.placeOrder(ali, laptop, 2);

        Payment payment = shop.payments.payOrder(ali, orderId);

        assertEquals(PaymentStatus.SUCCESSFUL, payment.getStatus());
        assertEquals(Money.of("1000"), payment.getAmount());
        assertEquals(OrderStatus.PAID, shop.orders.getMyOrder(ali, orderId).getStatus());
    }

    @Test
    void us23PaidOrderCannotBePaidAgain() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        shop.payments.payOrder(ali, orderId);

        assertThrows(IllegalStateException.class, () -> shop.payments.payOrder(ali, orderId));
        assertEquals(1, shop.payments.getPaymentsOfOrder(ali, orderId).size());
    }

    @Test
    void us24FailedPaymentLeavesTheOrderPayableAndRetryCanSucceed() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        shop.gateway.declineNextPayment();

        Payment failed = shop.payments.payOrder(ali, orderId);

        assertEquals(PaymentStatus.FAILED, failed.getStatus());
        Order order = shop.orders.getMyOrder(ali, orderId);
        assertEquals(OrderStatus.PAYMENT_FAILED, order.getStatus());
        assertFalse(order.isPaid());

        Payment retried = shop.payments.payOrder(ali, orderId);

        assertEquals(PaymentStatus.SUCCESSFUL, retried.getStatus());
        assertTrue(order.isPaid());
        assertEquals(List.of(failed, retried), shop.payments.getPaymentsOfOrder(ali, orderId));
    }

    @Test
    void us25ApprovedPaymentWithWrongAmountDoesNotPayTheOrder() {
        PaymentGateway underpaying = payment ->
                PaymentResult.approved(Money.of("1"), "reference");
        PaymentService service = new PaymentService(shop.orders, underpaying);
        long orderId = shop.placeOrder(ali, laptop, 1);

        Payment payment = service.payOrder(ali, orderId);

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertFalse(shop.orders.getMyOrder(ali, orderId).isPaid());
    }

    @Test
    void us25APaymentResultCannotBeRecordedTwice() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        Payment payment = shop.payments.payOrder(ali, orderId);

        assertThrows(IllegalStateException.class, () ->
                payment.applyResult(PaymentResult.approved(payment.getAmount(), "again")));
    }

    @Test
    void paymentOfAnotherCustomersOrderIsRefused() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        Session mina = shop.customer("mina");

        assertThrows(IllegalArgumentException.class, () -> shop.payments.payOrder(mina, orderId));
        assertThrows(IllegalArgumentException.class, () ->
                shop.payments.getPaymentsOfOrder(mina, orderId));
    }

    @Test
    void us26CustomerSeesOnlyOwnOrdersWithStatus() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        Session mina = shop.customer("mina");

        assertEquals(1, shop.orders.getMyOrders(ali).size());
        assertEquals(OrderStatus.PENDING_PAYMENT, shop.orders.getMyOrders(ali).get(0).getStatus());
        assertTrue(shop.orders.getMyOrders(mina).isEmpty());
        assertEquals(orderId, shop.orders.getMyOrder(ali, orderId).getId());
    }

    @Test
    void us27OrderOfAnotherCustomerLooksLikeItDoesNotExist() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        Session mina = shop.customer("mina");

        String foreign = assertThrows(IllegalArgumentException.class, () ->
                shop.orders.getMyOrder(mina, orderId)).getMessage();
        String missing = assertThrows(IllegalArgumentException.class, () ->
                shop.orders.getMyOrder(mina, orderId + 100)).getMessage();

        assertEquals(foreign.replace(String.valueOf(orderId), ""),
                missing.replace(String.valueOf(orderId + 100), ""));
    }

    @Test
    void us27PastOrderIsNotAffectedByLaterAddressEdits() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        var original = shop.orders.getMyOrder(ali, orderId).getShippingAddress();

        shop.users.removeAddress(ali, shop.onlyAddressId(ali));

        assertEquals(original, shop.orders.getMyOrder(ali, orderId).getShippingAddress());
    }

    @Test
    void us35DeactivatingOrEditingAProductKeepsPastOrders() {
        long orderId = shop.placeOrder(ali, laptop, 1);

        shop.products.updateProduct(shop.manager, laptop.getId(), shop.details("Renamed", "9"), 2);
        shop.products.deactivateProduct(shop.manager, laptop.getId());

        var line = shop.orders.getMyOrder(ali, orderId).getLines().get(0);
        assertEquals("Laptop", line.productName());
        assertEquals(Money.of("500"), line.unitPrice());
    }

    @Test
    void us30And31ReviewAndRatingRequireAPaidPurchase() {
        assertThrows(IllegalStateException.class, () ->
                shop.reviews.addReview(ali, laptop.getId(), "Nice"));
        assertThrows(IllegalStateException.class, () ->
                shop.reviews.rateProduct(ali, laptop.getId(), new Rating(5)));

        long unpaidOrder = shop.placeOrder(ali, laptop, 1);
        assertThrows(IllegalStateException.class, () ->
                shop.reviews.addReview(ali, laptop.getId(), "Nice"));

        shop.payments.payOrder(ali, unpaidOrder);
        shop.reviews.addReview(ali, laptop.getId(), "Nice");
        shop.reviews.rateProduct(ali, laptop.getId(), new Rating(5));

        assertEquals(1, shop.reviews.getReviews(laptop.getId()).size());
        assertEquals(5.0, laptop.getAverageRating());
    }

    @Test
    void us30InvalidReviewTextIsRejected() {
        shop.purchase(ali, laptop);

        assertThrows(IllegalArgumentException.class, () ->
                shop.reviews.addReview(ali, laptop.getId(), " "));
        assertThrows(IllegalArgumentException.class, () ->
                shop.reviews.addReview(ali, laptop.getId(), "x".repeat(501)));
        assertTrue(shop.reviews.getReviews(laptop.getId()).isEmpty());
    }

    @Test
    void us30LoggedOutCustomerCannotReview() {
        shop.purchase(ali, laptop);
        shop.users.logout(ali);

        assertThrows(IllegalStateException.class, () ->
                shop.reviews.addReview(ali, laptop.getId(), "Nice"));
    }

    @Test
    void us32ReviewsShowOnlyThePublicName() {
        shop.purchase(ali, laptop);
        shop.reviews.addReview(ali, laptop.getId(), "Nice");

        assertEquals("ali", shop.reviews.getReviews(laptop.getId()).get(0).getAuthorName());
    }

    @Test
    void us36ManagerSeesAllOrdersAndFiltersByStatus() {
        long paid = shop.placeOrder(ali, laptop, 1);
        shop.payments.payOrder(ali, paid);
        Session mina = shop.customer("mina");
        long failed = shop.placeOrder(mina, book, 1);
        shop.gateway.declineNextPayment();
        shop.payments.payOrder(mina, failed);
        long pending = shop.placeOrder(mina, book, 1);

        assertEquals(3, shop.orders.getAllOrders(shop.manager).size());
        assertEquals(paid, onlyOrderWith(OrderStatus.PAID));
        assertEquals(failed, onlyOrderWith(OrderStatus.PAYMENT_FAILED));
        assertEquals(pending, onlyOrderWith(OrderStatus.PENDING_PAYMENT));
    }

    private long onlyOrderWith(OrderStatus status) {
        List<Order> matching = shop.orders.getOrdersByStatus(shop.manager, status);
        assertEquals(1, matching.size());
        return matching.get(0).getId();
    }

    @Test
    void us36MissingOrderIsAnErrorAndCustomerIsRefused() {
        assertThrows(IllegalArgumentException.class, () ->
                shop.orders.getOrderForManager(shop.manager, 404));
        long orderId = shop.placeOrder(ali, laptop, 1);
        assertThrows(IllegalStateException.class, () ->
                shop.orders.getOrderForManager(ali, orderId));
        assertThrows(IllegalStateException.class, () ->
                shop.orders.getOrdersByStatus(ali, OrderStatus.PAID));
    }

    @Test
    void us36PaymentsAreNotReachableByAManager() {
        long orderId = shop.placeOrder(ali, laptop, 1);
        shop.payments.payOrder(ali, orderId);

        assertThrows(IllegalStateException.class, () ->
                shop.payments.getPaymentsOfOrder(shop.manager, orderId));
    }
}
