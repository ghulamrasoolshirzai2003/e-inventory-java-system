package com.einventory.ui;

import com.einventory.model.Product;
import com.einventory.service.ProductService;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Modal dialog for administrators to add a new product or edit an existing product.
 */
public class ProductFormDialog extends JDialog {
    private final ProductService productService;
    private final Product editingProduct;
    private boolean saved = false;

    private final JTextField skuField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> categoryBox = new JComboBox<>(
            new String[]{"Beverages", "Snacks", "Electronics", "Accessories", "Essentials"});
    private final JTextField priceField = new JTextField();
    private final JTextField stockField = new JTextField();
    private final JTextField thresholdField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JCheckBox activeCheck = new JCheckBox("Active (visible to customers)", true);
    private final JLabel errorLabel = new JLabel(" ");

    public ProductFormDialog(Frame owner, ProductService productService, Product editingProduct) {
        super(owner, editingProduct == null ? "Add New Product" : "Edit Product - " + editingProduct.getSku(), true);
        this.productService = productService;
        this.editingProduct = editingProduct;
        initUi();
        populateIfEditing();
    }

    private void initUi() {
        setSize(490, 520);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel title = new JLabel(editingProduct == null ? "Add New Product" : "Update Product Details");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 8));
        form.setOpaque(false);

        TableStyler.styleTextField(skuField);
        TableStyler.styleTextField(nameField);
        TableStyler.styleTextField(priceField);
        TableStyler.styleTextField(stockField);
        TableStyler.styleTextField(thresholdField);
        TableStyler.styleTextField(descriptionField);
        categoryBox.setEditable(true);
        categoryBox.setFont(Theme.FONT_BODY);

        form.add(labeled("SKU Code (e.g. BEV-005)", skuField));
        form.add(labeled("Category", categoryBox));
        form.add(labeled("Product Name", nameField));
        form.add(labeled("Unit Price ($)", priceField));
        form.add(labeled("Initial / Current Stock", stockField));
        form.add(labeled("Low-Stock Alert Threshold", thresholdField));

        JPanel bottomFields = new JPanel(new GridLayout(3, 1, 0, 8));
        bottomFields.setOpaque(false);
        bottomFields.add(labeled("Short Description", descriptionField));

        activeCheck.setOpaque(false);
        activeCheck.setFont(Theme.FONT_BODY);
        activeCheck.setForeground(Theme.TEXT_PRIMARY);
        bottomFields.add(activeCheck);

        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        bottomFields.add(errorLabel);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(form, BorderLayout.NORTH);
        center.add(bottomFields, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());
        ModernButton saveBtn = new ModernButton(editingProduct == null ? "Add Product" : "Save Changes",
                ModernButton.Variant.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(145, 38));
        saveBtn.addActionListener(e -> handleSave());

        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);
    }

    private JPanel labeled(String text, java.awt.Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void populateIfEditing() {
        if (editingProduct == null) {
            thresholdField.setText("8");
            stockField.setText("20");
            return;
        }
        skuField.setText(editingProduct.getSku());
        nameField.setText(editingProduct.getName());
        categoryBox.setSelectedItem(editingProduct.getCategory());
        priceField.setText(String.format("%.2f", editingProduct.getPrice()));
        stockField.setText(String.valueOf(editingProduct.getStockQuantity()));
        thresholdField.setText(String.valueOf(editingProduct.getLowStockThreshold()));
        descriptionField.setText(editingProduct.getDescription());
        activeCheck.setSelected(editingProduct.isActive());
    }

    private void handleSave() {
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            int threshold = Integer.parseInt(thresholdField.getText().trim());
            String category = categoryBox.getEditor().getItem().toString();

            if (editingProduct == null) {
                productService.addProduct(
                        skuField.getText(), nameField.getText(), category,
                        descriptionField.getText(), price, stock, threshold, activeCheck.isSelected()
                );
            } else {
                productService.updateProduct(
                        editingProduct.getId(), skuField.getText(), nameField.getText(), category,
                        descriptionField.getText(), price, stock, threshold, activeCheck.isSelected()
                );
            }
            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            errorLabel.setText("Price must be a valid decimal and stock/threshold must be whole numbers.");
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
