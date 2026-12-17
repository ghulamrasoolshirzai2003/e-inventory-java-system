package com.einventory.ui;

import com.einventory.model.User;
import com.einventory.service.AuthService;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Modal dialog allowing new customers to self-register for a Normal User account.
 */
public class RegisterDialog extends JDialog {
    private final AuthService authService;
    private User registeredUser;

    private final JTextField fullNameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField confirmPasswordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");

    public RegisterDialog(Frame owner, AuthService authService) {
        super(owner, "Create Customer Account", true);
        this.authService = authService;
        initUi();
    }

    private void initUi() {
        setSize(440, 490);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Create Your Account");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Register as a Normal User to browse items and check out.");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.TEXT_MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(10, 1, 0, 5));
        form.setOpaque(false);

        TableStyler.styleTextField(fullNameField);
        TableStyler.styleTextField(usernameField);
        TableStyler.styleTextField(emailField);
        TableStyler.styleTextField(passwordField);
        TableStyler.styleTextField(confirmPasswordField);

        form.add(fieldLabel("Full Name"));
        form.add(fullNameField);
        form.add(fieldLabel("Username"));
        form.add(usernameField);
        form.add(fieldLabel("Email Address"));
        form.add(emailField);
        form.add(fieldLabel("Password (min 6 chars)"));
        form.add(passwordField);
        form.add(fieldLabel("Confirm Password"));
        form.add(confirmPasswordField);

        JPanel centerWrap = new JPanel(new BorderLayout(0, 8));
        centerWrap.setOpaque(false);
        centerWrap.add(form, BorderLayout.CENTER);

        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        centerWrap.add(errorLabel, BorderLayout.SOUTH);
        root.add(centerWrap, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());

        ModernButton createBtn = new ModernButton("Create Account", ModernButton.Variant.PRIMARY);
        createBtn.setPreferredSize(new Dimension(150, 38));
        createBtn.addActionListener(e -> handleSubmit());

        actions.add(cancelBtn);
        actions.add(createBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(createBtn);
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL_BOLD);
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }

    private void handleSubmit() {
        String pass = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());
        if (!pass.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }
        try {
            registeredUser = authService.registerCustomer(
                    fullNameField.getText(),
                    usernameField.getText(),
                    emailField.getText(),
                    pass
            );
            JOptionPane.showMessageDialog(this,
                    "Account created for " + registeredUser.getFullName() + "! You can now sign in.",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    public User getRegisteredUser() {
        return registeredUser;
    }
}
