package com.einventory.ui;

import com.einventory.model.Role;
import com.einventory.model.User;
import com.einventory.repository.DataStore;
import com.einventory.service.AuthService;
import com.einventory.service.CartService;
import com.einventory.service.OrderService;
import com.einventory.service.ProductService;
import com.einventory.service.PromotionService;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

/**
 * Main application window coordinating role-based screen transitions between
 * the Login screen, the Customer Shopping Portal, and the Administrator Console.
 */
public class AppFrame extends JFrame {
    public static final String SCREEN_LOGIN = "LOGIN";
    public static final String SCREEN_CUSTOMER = "CUSTOMER";
    public static final String SCREEN_ADMIN = "ADMIN";

    private final AuthService authService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootContainer = new JPanel(cardLayout);

    private final LoginPanel loginPanel;
    private final CustomerPortalPanel customerPortalPanel;
    private final AdminDashboardPanel adminDashboardPanel;

    public AppFrame(DataStore store) {
        super("E-Inventory — User Authentication & Commerce System");

        this.authService = new AuthService(store);
        ProductService productService = new ProductService(store);
        PromotionService promotionService = new PromotionService(store);
        CartService cartService = new CartService(promotionService);
        OrderService orderService = new OrderService(store);

        this.loginPanel = new LoginPanel(store, authService, this::handleLoginSuccess);
        this.customerPortalPanel = new CustomerPortalPanel(
                productService, promotionService, cartService, orderService, this::handleLogout);
        this.adminDashboardPanel = new AdminDashboardPanel(
                store, authService, productService, promotionService, orderService, this::handleLogout);

        rootContainer.add(loginPanel, SCREEN_LOGIN);
        rootContainer.add(customerPortalPanel, SCREEN_CUSTOMER);
        rootContainer.add(adminDashboardPanel, SCREEN_ADMIN);

        setContentPane(rootContainer);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));
        setSize(1280, 780);
        setLocationRelativeTo(null);
        showLogin();
    }

    private void handleLoginSuccess(User user) {
        if (user.getRole() == Role.ADMIN) {
            adminDashboardPanel.loadForAdmin(user);
            cardLayout.show(rootContainer, SCREEN_ADMIN);
            setTitle("E-Inventory — Administrator Console (" + user.getFullName() + ")");
        } else {
            customerPortalPanel.loadForUser(user);
            cardLayout.show(rootContainer, SCREEN_CUSTOMER);
            setTitle("E-Inventory — Shopping Portal (" + user.getFullName() + ")");
        }
    }

    private void handleLogout() {
        authService.logout();
        showLogin();
    }

    public void showLogin() {
        loginPanel.resetForm();
        cardLayout.show(rootContainer, SCREEN_LOGIN);
        setTitle("E-Inventory — Sign In");
    }

    public LoginPanel getLoginPanel() {
        return loginPanel;
    }

    public CustomerPortalPanel getCustomerPortalPanel() {
        return customerPortalPanel;
    }

    public AdminDashboardPanel getAdminDashboardPanel() {
        return adminDashboardPanel;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public void routeToUser(User user) {
        handleLoginSuccess(user);
    }
}
