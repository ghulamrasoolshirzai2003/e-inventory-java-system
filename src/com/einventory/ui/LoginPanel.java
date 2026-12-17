package com.einventory.ui;

import com.einventory.model.User;
import com.einventory.repository.DataStore;
import com.einventory.service.AuthService;
import com.einventory.ui.components.BadgeLabel;
import com.einventory.ui.components.IconFactory;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.RoundedPanel;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.function.Consumer;

/**
 * Landing and authentication screen for E-Inventory.
 * Authenticates credentials and dispatches the user to either the Customer Shopping Portal
 * or the Administrator Management Console based on their assigned Role.
 */
public class LoginPanel extends JPanel {
    private final DataStore store;
    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private final JTextField identifierField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JCheckBox rememberCheck = new JCheckBox("Remember my username");
    private final JCheckBox showPassCheck = new JCheckBox("Show password");
    private final JLabel errorLabel = new JLabel(" ");
    private final ModernButton loginButton = new ModernButton("Log In", ModernButton.Variant.PRIMARY);

    public LoginPanel(DataStore store, AuthService authService, Consumer<User> onLoginSuccess) {
        this.store = store;
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        initUi();
        loadRemembered();
    }

    private void initUi() {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG_CANVAS);

        RoundedPanel mainCard = new RoundedPanel(new GridLayout(1, 2, 0, 0), 22, Color.WHITE, Theme.BORDER);
        mainCard.setPreferredSize(new Dimension(980, 610));

        // Left side: Authentication Form
        JPanel formSide = new JPanel();
        formSide.setLayout(new BoxLayout(formSide, BoxLayout.Y_AXIS));
        formSide.setOpaque(false);
        formSide.setBorder(BorderFactory.createEmptyBorder(34, 40, 30, 40));

        // Brand row
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel logoIcon = new JLabel(IconFactory.logoMark(36));
        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        JLabel brandName = new JLabel("E-Inventory");
        brandName.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 19));
        brandName.setForeground(Theme.TEXT_PRIMARY);
        JLabel brandSub = new JLabel("Online Inventory & Commerce System");
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(Theme.TEXT_MUTED);
        brandText.add(brandName);
        brandText.add(brandSub);
        brandRow.add(logoIcon);
        brandRow.add(brandText);

        formSide.add(brandRow);
        formSide.add(Box.createVerticalStrut(26));

        JLabel loginHeading = new JLabel("Sign In");
        loginHeading.setFont(Theme.FONT_HERO);
        loginHeading.setForeground(Theme.TEXT_PRIMARY);
        loginHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel loginSubtitle = new JLabel("Enter your credentials to open your role-based workspace.");
        loginSubtitle.setFont(Theme.FONT_BODY);
        loginSubtitle.setForeground(Theme.TEXT_MUTED);
        loginSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        formSide.add(loginHeading);
        formSide.add(Box.createVerticalStrut(4));
        formSide.add(loginSubtitle);
        formSide.add(Box.createVerticalStrut(22));

        // Username / Email input
        JLabel userLbl = new JLabel("Username or Email Address");
        userLbl.setFont(Theme.FONT_SMALL_BOLD);
        userLbl.setForeground(Theme.TEXT_SECONDARY);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formSide.add(userLbl);
        formSide.add(Box.createVerticalStrut(6));

        TableStyler.styleTextField(identifierField);
        identifierField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        identifierField.setPreferredSize(new Dimension(380, 40));
        identifierField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formSide.add(identifierField);
        formSide.add(Box.createVerticalStrut(14));

        // Password input
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(Theme.FONT_SMALL_BOLD);
        passLbl.setForeground(Theme.TEXT_SECONDARY);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formSide.add(passLbl);
        formSide.add(Box.createVerticalStrut(6));

        TableStyler.styleTextField(passwordField);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setPreferredSize(new Dimension(380, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.addActionListener(e -> performLogin());
        formSide.add(passwordField);
        formSide.add(Box.createVerticalStrut(10));

        // Options row
        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        optionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        rememberCheck.setOpaque(false);
        rememberCheck.setFont(Theme.FONT_SMALL);
        rememberCheck.setForeground(Theme.TEXT_SECONDARY);

        showPassCheck.setOpaque(false);
        showPassCheck.setFont(Theme.FONT_SMALL);
        showPassCheck.setForeground(Theme.TEXT_SECONDARY);
        char defaultEcho = passwordField.getEchoChar();
        showPassCheck.addActionListener(e ->
                passwordField.setEchoChar(showPassCheck.isSelected() ? (char) 0 : defaultEcho));

        optionsRow.add(rememberCheck, BorderLayout.WEST);
        optionsRow.add(showPassCheck, BorderLayout.EAST);
        formSide.add(optionsRow);
        formSide.add(Box.createVerticalStrut(8));

        // Error feedback
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formSide.add(errorLabel);
        formSide.add(Box.createVerticalStrut(8));

        // Primary Login button
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setPreferredSize(new Dimension(380, 44));
        loginButton.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> performLogin());
        formSide.add(loginButton);
        formSide.add(Box.createVerticalStrut(14));

        // Registration row
        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        registerRow.setOpaque(false);
        registerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel newHere = new JLabel("New customer?");
        newHere.setFont(Theme.FONT_SMALL);
        newHere.setForeground(Theme.TEXT_MUTED);
        ModernButton registerBtn = new ModernButton("Create an Account", ModernButton.Variant.GHOST);
        registerBtn.setFont(Theme.FONT_SMALL_BOLD);
        registerBtn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        registerBtn.addActionListener(e -> openRegisterDialog());
        registerRow.add(newHere);
        registerRow.add(registerBtn);
        formSide.add(registerRow);

        formSide.add(Box.createVerticalStrut(16));

        // Quick-Fill Demo Credentials Box
        RoundedPanel demoBox = new RoundedPanel(new BorderLayout(0, 8), 12, Theme.BG_SUBTLE, Theme.BORDER);
        demoBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        JLabel demoTitle = new JLabel("Quick Demo Accounts (Click to Autofill)");
        demoTitle.setFont(Theme.FONT_SMALL_BOLD);
        demoTitle.setForeground(Theme.TEXT_SECONDARY);
        demoBox.add(demoTitle, BorderLayout.NORTH);

        JPanel demoButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        demoButtons.setOpaque(false);

        ModernButton userDemoBtn = new ModernButton("Customer: john / user123", ModernButton.Variant.SECONDARY);
        userDemoBtn.setFont(Theme.FONT_SMALL_BOLD);
        userDemoBtn.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        userDemoBtn.addActionListener(e -> fillCredentials("john", "user123"));

        ModernButton adminDemoBtn = new ModernButton("Admin: admin / admin123", ModernButton.Variant.SECONDARY);
        adminDemoBtn.setFont(Theme.FONT_SMALL_BOLD);
        adminDemoBtn.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        adminDemoBtn.addActionListener(e -> fillCredentials("admin", "admin123"));

        demoButtons.add(userDemoBtn);
        demoButtons.add(adminDemoBtn);
        demoBox.add(demoButtons, BorderLayout.CENTER);

        JLabel demoHint = new JLabel("Salted SHA-256 Auth  |  Role-Based Redirection");
        demoHint.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        demoHint.setForeground(Theme.TEXT_MUTED);
        demoBox.add(demoHint, BorderLayout.SOUTH);

        formSide.add(demoBox);

        // Right side: Branded Illustration & System Overview
        JPanel heroSide = new BrandedShowcasePanel();

        mainCard.add(formSide);
        mainCard.add(heroSide);

        add(mainCard, new GridBagConstraints());
    }

    public void fillCredentials(String username, String password) {
        identifierField.setText(username);
        passwordField.setText(password);
        errorLabel.setText(" ");
    }

    public void resetForm() {
        passwordField.setText("");
        errorLabel.setText(" ");
        loadRemembered();
    }

    private void loadRemembered() {
        String remembered = store.getRememberedUsername();
        if (remembered != null && !remembered.isBlank()) {
            identifierField.setText(remembered);
            rememberCheck.setSelected(true);
        }
    }

    private void performLogin() {
        String id = identifierField.getText();
        String pass = new String(passwordField.getPassword());
        try {
            User user = authService.login(id, pass);
            if (rememberCheck.isSelected()) {
                store.setRememberedUsername(user.getUsername());
            } else {
                store.setRememberedUsername("");
            }
            errorLabel.setText(" ");
            passwordField.setText("");
            onLoginSuccess.accept(user);
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    private void openRegisterDialog() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        RegisterDialog dialog = new RegisterDialog(owner, authService);
        dialog.setVisible(true);
        if (dialog.getRegisteredUser() != null) {
            identifierField.setText(dialog.getRegisteredUser().getUsername());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            errorLabel.setText(" ");
        }
    }

    /**
     * Custom-painted right-hand showcase panel illustrating the two role-based workspaces.
     */
    private static final class BrandedShowcasePanel extends JPanel {
        BrandedShowcasePanel() {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

            JPanel content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setOpaque(false);

            BadgeLabel pill = new BadgeLabel("ROLE-BASED PLATFORM", Color.WHITE, new Color(255, 255, 255, 38));
            pill.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(pill);
            content.add(Box.createVerticalStrut(18));

            JLabel headline = new JLabel("<html><body style='width:370px'>One System.<br>Two Tailored Workspaces.</body></html>");
            headline.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 28));
            headline.setForeground(Color.WHITE);
            headline.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(headline);
            content.add(Box.createVerticalStrut(12));

            JLabel desc = new JLabel("<html><body style='width:315px'>Seamless shopping &amp; checkout for customers, paired with real-time stock, promotions, and analytics for administrators.</body></html>");
            desc.setFont(Theme.FONT_BODY);
            desc.setForeground(new Color(219, 234, 254));
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(desc);
            content.add(Box.createVerticalStrut(24));

            content.add(featureCard("Customer Shopping Portal",
                    "Browse categories, add to cart, apply promo codes, and generate instant itemized receipts."));
            content.add(Box.createVerticalStrut(14));
            content.add(featureCard("Administrator Management Suite",
                    "Restock inventory, add or remove products, launch promo campaigns, and monitor revenue."));
            content.add(Box.createVerticalStrut(14));
            content.add(featureCard("Persistent Local Storage",
                    "Salted SHA-256 password security with automatic disk synchronization across restarts."));

            add(content, BorderLayout.CENTER);
        }

        private JPanel featureCard(String title, String body) {
            RoundedPanel card = new RoundedPanel(new BorderLayout(0, 4), 14,
                    new Color(255, 255, 255, 26), new Color(255, 255, 255, 52));
            card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

            JLabel t = new JLabel(title);
            t.setFont(Theme.FONT_BODY_BOLD);
            t.setForeground(Color.WHITE);

            JLabel b = new JLabel("<html>" + body + "</html>");
            b.setFont(Theme.FONT_SMALL);
            b.setForeground(new Color(224, 242, 254));

            card.add(t, BorderLayout.NORTH);
            card.add(b, BorderLayout.CENTER);
            return card;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            GradientPaint gp = new GradientPaint(0, 0, new Color(24, 38, 68), w, h, new Color(37, 99, 235));
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, 22, 22);
            // Square off left corners so it joins seamlessly with left form side
            g2.fillRect(0, 0, 24, h);

            // Subtle geometric accents
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fillOval(w - 170, -50, 230, 230);
            g2.fillOval(-60, h - 140, 200, 200);
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawOval(w - 150, h - 180, 210, 210);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
