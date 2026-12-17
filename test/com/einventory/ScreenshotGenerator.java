package com.einventory;

import com.einventory.model.Product;
import com.einventory.model.User;
import com.einventory.repository.DataStore;
import com.einventory.ui.AdminDashboardPanel;
import com.einventory.ui.AppFrame;
import com.einventory.ui.CustomerPortalPanel;
import com.einventory.ui.ReceiptDialog;
import com.einventory.util.Theme;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Renders live Swing frames offscreen into crisp PNG screenshots demonstrating every
 * core workflow (Login, Customer Shopping + Cart + Promo, Order Receipt, Admin Dashboard,
 * Admin Inventory Management, and Admin Promotions Management).
 */
public final class ScreenshotGenerator {
    private ScreenshotGenerator() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        Path outDir = Paths.get("screenshots");
        Files.createDirectories(outDir);
        Path scratchData = Files.createTempDirectory("einventory_shots_");

        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    Theme.applyGlobalDefaults();
                    DataStore store = new DataStore(scratchData);
                    AppFrame frame = new AppFrame(store);
                    frame.setSize(1280, 780);
                    frame.addNotify();
                    frame.validate();

                    // 1. Login Screen
                    frame.getLoginPanel().fillCredentials("john", "user123");
                    captureComponent(frame.getContentPane(), 1280, 780, outDir.resolve("01_login_screen.png"));

                    // 2. Customer Shopping Portal with Cart & Applied Promo Code
                    User customer = frame.getAuthService().login("john", "user123");
                    frame.routeToUser(customer);
                    CustomerPortalPanel shop = frame.getCustomerPortalPanel();
                    List<Product> products = store.getProducts();
                    shop.addToCart(products.get(0)); // Artisan Cold Brew
                    shop.addToCart(products.get(0)); // x2
                    shop.addToCart(products.get(8)); // Wireless Ergonomic Mouse
                    shop.addToCart(products.get(12)); // Insulated Steel Tumbler
                    shop.applyPromo("WELCOME10");
                    captureComponent(frame.getContentPane(), 1280, 780, outDir.resolve("02_customer_shopping_cart.png"));

                    // 3. Customer Order Receipt Dialog
                    ReceiptDialog receipt = new ReceiptDialog(frame, store.getOrders().get(0));
                    receipt.addNotify();
                    receipt.validate();
                    captureComponent(receipt.getContentPane(), 460, 560, outDir.resolve("03_customer_order_receipt.png"));
                    receipt.dispose();

                    // 4. Admin Dashboard Overview
                    frame.getAuthService().logout();
                    User admin = frame.getAuthService().login("admin", "admin123");
                    frame.routeToUser(admin);
                    AdminDashboardPanel adminPanel = frame.getAdminDashboardPanel();
                    adminPanel.switchTab(AdminDashboardPanel.TAB_DASHBOARD);
                    captureComponent(frame.getContentPane(), 1280, 780, outDir.resolve("04_admin_dashboard.png"));

                    // 5. Admin Inventory Management
                    adminPanel.switchTab(AdminDashboardPanel.TAB_INVENTORY);
                    captureComponent(frame.getContentPane(), 1280, 780, outDir.resolve("05_admin_inventory_management.png"));

                    // 6. Admin Promotions Management
                    adminPanel.switchTab(AdminDashboardPanel.TAB_PROMOTIONS);
                    captureComponent(frame.getContentPane(), 1280, 780, outDir.resolve("06_admin_promotions.png"));

                    frame.dispose();
                    System.out.println("Generated 6 screenshots in " + outDir.toAbsolutePath());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } finally {
            Files.walk(scratchData)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> p.toFile().delete());
        }
        System.exit(0);
    }

    private static void captureComponent(java.awt.Container comp, int width, int height, Path target) throws Exception {
        comp.setSize(width, height);
        layoutRecursively(comp);
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        if (comp instanceof JComponent jc) {
            jc.paint(g2);
        } else {
            comp.printAll(g2);
        }
        g2.dispose();
        ImageIO.write(img, "png", new File(target.toString()));
    }

    private static void layoutRecursively(java.awt.Container c) {
        c.doLayout();
        for (java.awt.Component child : c.getComponents()) {
            if (child instanceof java.awt.Container sub) {
                layoutRecursively(sub);
            }
        }
    }
}
