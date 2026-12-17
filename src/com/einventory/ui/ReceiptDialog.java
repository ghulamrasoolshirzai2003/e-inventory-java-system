package com.einventory.ui;

import com.einventory.model.Order;
import com.einventory.model.OrderItem;
import com.einventory.ui.components.ModernButton;
import com.einventory.util.CurrencyUtil;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Displays a formatted itemized receipt for a completed order, with option to export as text.
 */
public class ReceiptDialog extends JDialog {
    private final Order order;
    private final String receiptText;

    public ReceiptDialog(Frame owner, Order order) {
        super(owner, "Order Receipt - " + order.getOrderId(), true);
        this.order = order;
        this.receiptText = buildReceiptText(order);
        initUi();
    }

    private void initUi() {
        setSize(460, 560);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        JLabel title = new JLabel("Order Confirmed — " + order.getOrderId());
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.SUCCESS);
        root.add(title, BorderLayout.NORTH);

        JTextArea area = new JTextArea(receiptText);
        area.setEditable(false);
        area.setFont(Theme.FONT_MONO);
        area.setBackground(Theme.BG_SUBTLE);
        area.setForeground(Theme.TEXT_PRIMARY);
        area.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        root.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        ModernButton saveBtn = new ModernButton("Save Receipt (.txt)", ModernButton.Variant.SECONDARY);
        saveBtn.addActionListener(e -> exportReceipt());

        ModernButton closeBtn = new ModernButton("Done", ModernButton.Variant.PRIMARY);
        closeBtn.addActionListener(e -> dispose());

        actions.add(saveBtn);
        actions.add(closeBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(closeBtn);
    }

    private void exportReceipt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(order.getOrderId() + "_receipt.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.writeString(chooser.getSelectedFile().toPath(), receiptText, StandardCharsets.UTF_8);
                JOptionPane.showMessageDialog(this, "Receipt saved successfully.",
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save receipt: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static String buildReceiptText(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================\n");
        sb.append("             E-INVENTORY STORE              \n");
        sb.append("       Online Inventory & POS System        \n");
        sb.append("============================================\n");
        sb.append(String.format("Order ID   : %s%n", order.getOrderId()));
        sb.append(String.format("Date       : %s%n", CurrencyUtil.formatDateTime(order.getCreatedAt())));
        sb.append(String.format("Customer   : %s%n", order.getCustomerName()));
        sb.append(String.format("Payment    : %s%n", order.getPaymentMethod()));
        sb.append(String.format("Status     : %s%n", order.getStatus().getDisplayName()));
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-24s %4s %12s%n", "Item", "Qty", "Amount"));
        sb.append("--------------------------------------------\n");
        for (OrderItem item : order.getItems()) {
            String name = item.getProductName();
            if (name.length() > 23) {
                name = name.substring(0, 20) + "...";
            }
            sb.append(String.format("%-24s %4d %12s%n",
                    name, item.getQuantity(), CurrencyUtil.formatMoney(item.getLineTotal())));
        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-29s %12s%n", "Subtotal:", CurrencyUtil.formatMoney(order.getSubtotal())));
        if (order.getDiscountAmount() > 0) {
            String label = order.getPromoCodeApplied().isBlank()
                    ? "Discount:"
                    : "Discount (" + order.getPromoCodeApplied() + "):";
            sb.append(String.format("%-29s %12s%n", label, "-" + CurrencyUtil.formatMoney(order.getDiscountAmount())));
        }
        sb.append(String.format("%-29s %12s%n", "Tax (8%):", CurrencyUtil.formatMoney(order.getTaxAmount())));
        sb.append("============================================\n");
        sb.append(String.format("%-29s %12s%n", "GRAND TOTAL:", CurrencyUtil.formatMoney(order.getTotalAmount())));
        sb.append("============================================\n");
        sb.append("        Thank you for shopping with us!     \n");
        return sb.toString();
    }
}
