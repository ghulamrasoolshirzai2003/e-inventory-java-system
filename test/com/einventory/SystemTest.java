package com.einventory;

import com.einventory.model.Order;
import com.einventory.model.OrderStatus;
import com.einventory.model.Product;
import com.einventory.model.Promotion;
import com.einventory.model.Role;
import com.einventory.model.User;
import com.einventory.repository.DataStore;
import com.einventory.service.AuthService;
import com.einventory.service.CartService;
import com.einventory.service.OrderService;
import com.einventory.service.ProductService;
import com.einventory.service.PromotionService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Automated verification test suite covering user authentication, role checks,
 * customer shopping & checkout, admin inventory/promotion management, and disk persistence.
 */
public final class SystemTest {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("einventory_test_");
        DataStore store = new DataStore(tempDir);
        AuthService auth = new AuthService(store);
        ProductService products = new ProductService(store);
        PromotionService promos = new PromotionService(store);
        CartService cart = new CartService(promos);
        OrderService orders = new OrderService(store);

        // 1. User Authentication & Role Verification
        User admin = auth.login("admin", "admin123");
        assertTrue(admin.getRole() == Role.ADMIN, "Admin login should yield ADMIN role");
        assertTrue(auth.isAdmin(), "AuthService.isAdmin() should be true for admin");

        auth.logout();
        User customer = auth.login("john@einventory.com", "user123");
        assertTrue(customer.getRole() == Role.USER, "Email login should yield USER role");
        assertTrue(!auth.isAdmin(), "AuthService.isAdmin() should be false for normal user");

        // Invalid password & deactivated user checks
        assertThrows(() -> auth.login("john", "wrongpass"), "Invalid password must be rejected");
        assertThrows(() -> auth.login("marcus", "user123"), "Disabled user must be rejected");

        // Self-registration check
        User newCustomer = auth.registerCustomer("Emily Park", "emily", "emily@example.com", "secret99");
        assertTrue(newCustomer.getRole() == Role.USER, "Registered account must be normal USER");
        User loggedInNew = auth.login("emily", "secret99");
        assertTrue(loggedInNew.getId().equals(newCustomer.getId()), "Newly registered user should log in");

        // 2. Customer Shopping Cart, Promo Codes, and Checkout
        Product mouse = products.getAllProducts().stream()
                .filter(p -> p.getSku().equals("ELC-001")).findFirst().orElseThrow();
        Product coldBrew = products.getAllProducts().stream()
                .filter(p -> p.getSku().equals("BEV-001")).findFirst().orElseThrow();

        int mouseStockBefore = mouse.getStockQuantity();
        int brewStockBefore = coldBrew.getStockQuantity();

        cart.addItem(mouse, 1);
        cart.addItem(coldBrew, 2);
        assertEquals(38.99, cart.getSubtotal(), "Cart subtotal should match 29.99 + 2*4.50");

        Promotion applied = cart.applyPromoCode("WELCOME10");
        assertTrue(applied.getCode().equals("WELCOME10"), "WELCOME10 promo should apply");
        assertEquals(3.90, cart.getDiscountAmount(), "10% discount on $38.99 should be $3.90");
        assertTrue(cart.getGrandTotal() > 0 && cart.getGrandTotal() < cart.getSubtotal() + cart.getTaxAmount(),
                "Grand total must reflect discount and tax");

        Order order = orders.checkout(customer, cart, "Credit Card");
        assertTrue(cart.isEmpty(), "Cart must be cleared after checkout");
        assertTrue(mouse.getStockQuantity() == mouseStockBefore - 1, "Mouse stock must decrement by 1");
        assertTrue(coldBrew.getStockQuantity() == brewStockBefore - 2, "Cold Brew stock must decrement by 2");
        assertTrue(order.getStatus() == OrderStatus.COMPLETED, "New order should default to COMPLETED");

        // 3. Admin Management: Increase Inventory, Add Item, Remove Item, Create Promotion
        products.increaseInventory(mouse.getId(), 25);
        assertTrue(mouse.getStockQuantity() == mouseStockBefore - 1 + 25, "Inventory increase must persist");

        Product added = products.addProduct("ELC-099", "4K USB-C Webcam", "Electronics",
                "Ultra-sharp studio webcam with privacy shutter.", 64.00, 12, 4, true);
        assertTrue(store.findProductById(added.getId()).isPresent(), "Added product must exist in store");

        Promotion createdPromo = promos.createPromotion("SPRING25", "Spring 25% Sale",
                "25% off Snacks on orders over $10", Promotion.DiscountType.PERCENTAGE,
                25.0, 10.0, "Snacks", LocalDate.now().minusDays(1), LocalDate.now().plusDays(30), true);
        assertTrue(promos.findByCode("SPRING25").isPresent(), "Created promo must be searchable by code");

        products.removeProduct(added.getId());
        assertTrue(store.findProductById(added.getId()).isEmpty(), "Removed product must no longer exist");

        // 4. Persistence Reload Verification
        DataStore reloaded = new DataStore(tempDir);
        assertTrue(reloaded.getUsers().stream().anyMatch(u -> u.getUsername().equals("emily")),
                "Registered user must persist across reloads");
        assertTrue(reloaded.getPromotions().stream().anyMatch(p -> p.getCode().equals("SPRING25")),
                "Created promotion must persist across reloads");
        assertTrue(reloaded.getOrders().stream().anyMatch(o -> o.getOrderId().equals(order.getOrderId())),
                "Completed order must persist across reloads");
        Product reloadedMouse = reloaded.findProductById(mouse.getId()).orElseThrow();
        assertTrue(reloadedMouse.getStockQuantity() == mouseStockBefore - 1 + 25,
                "Updated inventory must persist across reloads");

        // Clean up temp test dir
        Files.walk(tempDir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(p -> p.toFile().delete());

        System.out.println("ALL " + passed + " ASSERTIONS PASSED SUCCESSFULLY!");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        passed++;
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.01) {
            throw new AssertionError("FAILED: " + message + " (expected=" + expected + ", actual=" + actual + ")");
        }
        passed++;
    }

    private static void assertThrows(Runnable action, String message) {
        try {
            action.run();
        } catch (RuntimeException expected) {
            passed++;
            return;
        }
        throw new AssertionError("FAILED (no exception thrown): " + message);
    }
}
