package com.einventory.ui;

import com.einventory.model.Promotion;
import com.einventory.service.ProductService;
import com.einventory.service.PromotionService;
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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Modal dialog for administrators to create or edit promotional campaigns and coupon codes.
 */
public class PromotionFormDialog extends JDialog {
    private final PromotionService promotionService;
    private final ProductService productService;
    private final Promotion editingPromo;
    private boolean saved = false;

    private final JTextField codeField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JComboBox<Promotion.DiscountType> typeBox = new JComboBox<>(Promotion.DiscountType.values());
    private final JTextField valueField = new JTextField();
    private final JTextField minOrderField = new JTextField("0.00");
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField startDateField = new JTextField(LocalDate.now().toString());
    private final JTextField endDateField = new JTextField(LocalDate.now().plusMonths(2).toString());
    private final JTextField descField = new JTextField();
    private final JCheckBox activeCheck = new JCheckBox("Promotion Active", true);
    private final JLabel errorLabel = new JLabel(" ");

    public PromotionFormDialog(Frame owner, PromotionService promotionService,
                               ProductService productService, Promotion editingPromo) {
        super(owner, editingPromo == null ? "Create Promotion" : "Edit Promotion - " + editingPromo.getCode(), true);
        this.promotionService = promotionService;
        this.productService = productService;
        this.editingPromo = editingPromo;
        initUi();
        populateIfEditing();
    }

    private void initUi() {
        setSize(510, 560);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel title = new JLabel(editingPromo == null ? "Create New Promotion" : "Update Promotion");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        categoryBox.addItem("ALL");
        for (String c : productService.getCategories()) {
            categoryBox.addItem(c);
        }

        TableStyler.styleTextField(codeField);
        TableStyler.styleTextField(titleField);
        TableStyler.styleTextField(valueField);
        TableStyler.styleTextField(minOrderField);
        TableStyler.styleTextField(startDateField);
        TableStyler.styleTextField(endDateField);
        TableStyler.styleTextField(descField);

        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 8));
        grid.setOpaque(false);
        grid.add(labeled("Promo Code (e.g. SAVE15)", codeField));
        grid.add(labeled("Campaign Title", titleField));
        grid.add(labeled("Discount Type", typeBox));
        grid.add(labeled("Discount Value (% or $)", valueField));
        grid.add(labeled("Min Order Amount ($)", minOrderField));
        grid.add(labeled("Applicable Category", categoryBox));
        grid.add(labeled("Start Date (YYYY-MM-DD)", startDateField));
        grid.add(labeled("End Date (YYYY-MM-DD)", endDateField));

        JPanel bottom = new JPanel(new GridLayout(3, 1, 0, 8));
        bottom.setOpaque(false);
        bottom.add(labeled("Customer-Facing Description", descField));
        activeCheck.setOpaque(false);
        activeCheck.setFont(Theme.FONT_BODY);
        bottom.add(activeCheck);
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        bottom.add(errorLabel);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(grid, BorderLayout.NORTH);
        center.add(bottom, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());
        ModernButton saveBtn = new ModernButton(editingPromo == null ? "Create Promotion" : "Save Changes",
                ModernButton.Variant.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(160, 38));
        saveBtn.addActionListener(e -> handleSave());

        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);
    }

    private JPanel labeled(String text, Component comp) {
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
        if (editingPromo == null) {
            return;
        }
        codeField.setText(editingPromo.getCode());
        titleField.setText(editingPromo.getTitle());
        typeBox.setSelectedItem(editingPromo.getDiscountType());
        valueField.setText(String.valueOf(editingPromo.getDiscountValue()));
        minOrderField.setText(String.format("%.2f", editingPromo.getMinOrderAmount()));
        categoryBox.setSelectedItem(editingPromo.getApplicableCategory());
        startDateField.setText(editingPromo.getStartDate().toString());
        endDateField.setText(editingPromo.getEndDate().toString());
        descField.setText(editingPromo.getDescription());
        activeCheck.setSelected(editingPromo.isActive());
    }

    private void handleSave() {
        try {
            double val = Double.parseDouble(valueField.getText().trim());
            double minOrder = Double.parseDouble(minOrderField.getText().trim());
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate end = LocalDate.parse(endDateField.getText().trim());
            Promotion.DiscountType type = (Promotion.DiscountType) typeBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();

            if (editingPromo == null) {
                promotionService.createPromotion(
                        codeField.getText(), titleField.getText(), descField.getText(),
                        type, val, minOrder, category, start, end, activeCheck.isSelected()
                );
            } else {
                promotionService.updatePromotion(
                        editingPromo.getId(), codeField.getText(), titleField.getText(), descField.getText(),
                        type, val, minOrder, category, start, end, activeCheck.isSelected()
                );
            }
            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            errorLabel.setText("Discount value and minimum order must be valid numbers.");
        } catch (DateTimeParseException ex) {
            errorLabel.setText("Dates must follow YYYY-MM-DD format.");
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
