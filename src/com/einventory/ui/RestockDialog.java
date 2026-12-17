package com.einventory.ui;

import com.einventory.model.Product;
import com.einventory.service.ProductService;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.RoundedPanel;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Dedicated dialog for administrators to quickly increase or set inventory stock levels.
 */
public class RestockDialog extends JDialog {
    private final ProductService productService;
    private final Product product;
    private boolean updated = false;

    private final JTextField addUnitsField = new JTextField("25");
    private final JLabel previewLabel = new JLabel();
    private final JLabel errorLabel = new JLabel(" ");

    public RestockDialog(Frame owner, ProductService productService, Product product) {
        super(owner, "Increase Inventory - " + product.getName(), true);
        this.productService = productService;
        this.product = product;
        initUi();
    }

    private void initUi() {
        setSize(430, 340);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel title = new JLabel("Increase Inventory");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        RoundedPanel info = new RoundedPanel(new GridLayout(2, 1, 0, 4), 10, Theme.BG_SUBTLE, Theme.BORDER);
        info.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        JLabel prodLbl = new JLabel(product.getName() + " (" + product.getSku() + ")");
        prodLbl.setFont(Theme.FONT_BODY_BOLD);
        JLabel curLbl = new JLabel("Current Stock: " + product.getStockQuantity() + " units  |  Status: " + product.getStockStatusLabel());
        curLbl.setFont(Theme.FONT_SMALL);
        curLbl.setForeground(Theme.TEXT_SECONDARY);
        info.add(prodLbl);
        info.add(curLbl);
        body.add(info);
        body.add(Box.createVerticalStrut(12));

        // Quick preset buttons
        JPanel presets = new JPanel(new GridLayout(1, 4, 8, 0));
        presets.setOpaque(false);
        presets.setAlignmentX(Component.LEFT_ALIGNMENT);
        presets.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        for (int qty : new int[]{10, 25, 50, 100}) {
            ModernButton b = new ModernButton("+" + qty, ModernButton.Variant.SECONDARY);
            b.setFont(Theme.FONT_SMALL_BOLD);
            b.addActionListener(e -> {
                addUnitsField.setText(String.valueOf(qty));
                updatePreview();
            });
            presets.add(b);
        }
        body.add(presets);
        body.add(Box.createVerticalStrut(12));

        JLabel lbl = new JLabel("Units to Add:");
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lbl);
        body.add(Box.createVerticalStrut(4));

        TableStyler.styleTextField(addUnitsField);
        addUnitsField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        addUnitsField.setAlignmentX(Component.LEFT_ALIGNMENT);
        addUnitsField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                updatePreview();
            }
        });
        body.add(addUnitsField);
        body.add(Box.createVerticalStrut(8));

        previewLabel.setFont(Theme.FONT_BODY_BOLD);
        previewLabel.setForeground(Theme.SUCCESS);
        previewLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(previewLabel);

        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(errorLabel);

        updatePreview();
        root.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());
        ModernButton confirmBtn = new ModernButton("Confirm Restock", ModernButton.Variant.SUCCESS);
        confirmBtn.addActionListener(e -> handleRestock());

        actions.add(cancelBtn);
        actions.add(confirmBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(confirmBtn);
    }

    private void updatePreview() {
        try {
            int add = Integer.parseInt(addUnitsField.getText().trim());
            if (add > 0) {
                previewLabel.setText("New Stock Total: " + (product.getStockQuantity() + add) + " units");
                errorLabel.setText(" ");
            } else {
                previewLabel.setText(" ");
            }
        } catch (NumberFormatException ignored) {
            previewLabel.setText(" ");
        }
    }

    private void handleRestock() {
        try {
            int delta = Integer.parseInt(addUnitsField.getText().trim());
            productService.increaseInventory(product.getId(), delta);
            updated = true;
            dispose();
        } catch (NumberFormatException ex) {
            errorLabel.setText("Enter a valid positive whole number.");
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    public boolean isUpdated() {
        return updated;
    }
}
