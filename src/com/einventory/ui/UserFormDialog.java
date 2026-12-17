package com.einventory.ui;

import com.einventory.model.Role;
import com.einventory.service.AuthService;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Modal dialog allowing administrators to provision new Customer or Administrator accounts.
 */
public class UserFormDialog extends JDialog {
    private final AuthService authService;
    private boolean saved = false;

    private final JTextField fullNameField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<Role> roleBox = new JComboBox<>(Role.values());
    private final JCheckBox activeCheck = new JCheckBox("Account Active", true);
    private final JLabel errorLabel = new JLabel(" ");

    public UserFormDialog(Frame owner, AuthService authService) {
        super(owner, "Add User Account", true);
        this.authService = authService;
        initUi();
    }

    private void initUi() {
        setSize(440, 480);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel title = new JLabel("Create User Account");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        TableStyler.styleTextField(fullNameField);
        TableStyler.styleTextField(usernameField);
        TableStyler.styleTextField(emailField);
        TableStyler.styleTextField(passwordField);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);
        form.add(labeled("Full Name", fullNameField));
        form.add(labeled("Username", usernameField));
        form.add(labeled("Email Address", emailField));
        form.add(labeled("Initial Password (min 6 chars)", passwordField));
        form.add(labeled("Assigned Role", roleBox));
        activeCheck.setOpaque(false);
        activeCheck.setFont(Theme.FONT_BODY);
        form.add(activeCheck);

        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        form.add(errorLabel);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());
        ModernButton saveBtn = new ModernButton("Create User", ModernButton.Variant.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(140, 38));
        saveBtn.addActionListener(e -> handleCreate());
        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);
    }

    private JPanel labeled(String text, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void handleCreate() {
        try {
            authService.createUser(
                    fullNameField.getText(),
                    usernameField.getText(),
                    emailField.getText(),
                    new String(passwordField.getPassword()),
                    (Role) roleBox.getSelectedItem(),
                    activeCheck.isSelected()
            );
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
