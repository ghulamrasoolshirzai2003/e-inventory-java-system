package com.einventory.ui;

import com.einventory.model.CartItem;
import com.einventory.model.Order;
import com.einventory.model.User;
import com.einventory.service.CartService;
import com.einventory.service.OrderService;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.RoundedPanel;
import com.einventory.util.CurrencyUtil;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Checkout confirmation modal where customers review their order and select a payment method.
 */
public class CheckoutDialog extends JDialog {
    private final User customer;
    private final CartService cartService;
    private final OrderService orderService;
    private Order completedOrder;

    private String selectedPayment = "Credit Card";

    public CheckoutDialog(Frame owner, User customer, CartService cartService, OrderService orderService) {
        super(owner, "Complete Checkout", true);
        this.customer = customer;
        this.cartService = cartService;
        this.orderService = orderService;
        initUi();
    }

    private void initUi() {
        setSize(500, 520);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = new JLabel("Order Review & Payment");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Customer: " + customer.getFullName() + " (" + customer.getEmail() + ")");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // Order items list
        JPanel itemsList = new JPanel();
        itemsList.setLayout(new BoxLayout(itemsList, BoxLayout.Y_AXIS));
        itemsList.setBackground(Theme.BG_SUBTLE);
        itemsList.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        for (CartItem item : cartService.getItems()) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            JLabel name = new JLabel(item.getQuantity() + " x " + item.getProduct().getName());
            name.setFont(Theme.FONT_BODY);
            name.setForeground(Theme.TEXT_PRIMARY);
            JLabel price = new JLabel(CurrencyUtil.formatMoney(item.getLineTotal()));
            price.setFont(Theme.FONT_BODY_BOLD);
            price.setForeground(Theme.TEXT_PRIMARY);
            row.add(name, BorderLayout.WEST);
            row.add(price, BorderLayout.EAST);
            itemsList.add(row);
            itemsList.add(Box.createVerticalStrut(4));
        }

        JScrollPane itemsScroll = new JScrollPane(itemsList);
        itemsScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        itemsScroll.setPreferredSize(new Dimension(440, 145));
        itemsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(itemsScroll);
        body.add(Box.createVerticalStrut(14));

        // Payment Method Selector
        JLabel payLabel = new JLabel("Select Payment Method");
        payLabel.setFont(Theme.FONT_SMALL_BOLD);
        payLabel.setForeground(Theme.TEXT_SECONDARY);
        payLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(payLabel);
        body.add(Box.createVerticalStrut(6));

        JPanel paymentGrid = new JPanel(new GridLayout(2, 2, 10, 8));
        paymentGrid.setOpaque(false);
        paymentGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        paymentGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] methods = {"Credit Card", "Debit Card", "Digital Wallet", "Cash on Pickup"};
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < methods.length; i++) {
            String method = methods[i];
            JRadioButton rb = new JRadioButton(method, i == 0);
            rb.setFont(Theme.FONT_BODY);
            rb.setBackground(Theme.BG_SUBTLE);
            rb.setForeground(Theme.TEXT_PRIMARY);
            rb.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            rb.setBorderPainted(true);
            rb.addActionListener(e -> selectedPayment = method);
            group.add(rb);
            paymentGrid.add(rb);
        }
        body.add(paymentGrid);
        body.add(Box.createVerticalStrut(14));

        // Totals Summary Box
        RoundedPanel summary = new RoundedPanel(new GridLayout(4, 2, 4, 4), 12, Theme.BG_SUBTLE, Theme.BORDER);
        summary.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);

        addSummaryRow(summary, "Subtotal", CurrencyUtil.formatMoney(cartService.getSubtotal()), Theme.TEXT_SECONDARY, false);
        String promoLabel = cartService.getAppliedPromotion() != null
                ? "Discount (" + cartService.getAppliedPromotion().getCode() + ")"
                : "Discount";
        addSummaryRow(summary, promoLabel, "-" + CurrencyUtil.formatMoney(cartService.getDiscountAmount()), Theme.SUCCESS, false);
        addSummaryRow(summary, "Estimated Tax (8%)", CurrencyUtil.formatMoney(cartService.getTaxAmount()), Theme.TEXT_SECONDARY, false);
        addSummaryRow(summary, "Total Due", CurrencyUtil.formatMoney(cartService.getGrandTotal()), Theme.PRIMARY_DARK, true);

        body.add(summary);
        root.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Back to Cart", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());

        ModernButton confirmBtn = new ModernButton("Pay " + CurrencyUtil.formatMoney(cartService.getGrandTotal()),
                ModernButton.Variant.SUCCESS);
        confirmBtn.setPreferredSize(new Dimension(170, 40));
        confirmBtn.addActionListener(e -> confirmCheckout());

        actions.add(cancelBtn);
        actions.add(confirmBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(confirmBtn);
    }

    private void addSummaryRow(JPanel panel, String label, String value, Color valueColor, boolean bold) {
        JLabel l = new JLabel(label);
        l.setFont(bold ? Theme.FONT_SUBTITLE : Theme.FONT_BODY);
        l.setForeground(bold ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY);

        JLabel v = new JLabel(value, JLabel.RIGHT);
        v.setFont(bold ? Theme.FONT_SUBTITLE : Theme.FONT_BODY_BOLD);
        v.setForeground(valueColor);

        panel.add(l);
        panel.add(v);
    }

    private void confirmCheckout() {
        try {
            completedOrder = orderService.checkout(customer, cartService, selectedPayment);
            dispose();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Checkout Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Order getCompletedOrder() {
        return completedOrder;
    }
}
