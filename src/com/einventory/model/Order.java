package com.einventory.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a completed customer order with line items, applied promotions, tax, and payment info.
 */
public class Order {
    private final String orderId;
    private final String userId;
    private final String customerName;
    private final List<OrderItem> items;
    private final double subtotal;
    private final String promoCodeApplied;
    private final double discountAmount;
    private final double taxAmount;
    private final double totalAmount;
    private final String paymentMethod;
    private OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(String orderId, String userId, String customerName, List<OrderItem> items,
                 double subtotal, String promoCodeApplied, double discountAmount,
                 double taxAmount, double totalAmount, String paymentMethod,
                 OrderStatus status, LocalDateTime createdAt) {
        this.orderId = Objects.requireNonNull(orderId);
        this.userId = Objects.requireNonNull(userId);
        this.customerName = Objects.requireNonNull(customerName);
        this.items = new ArrayList<>(Objects.requireNonNull(items));
        this.subtotal = subtotal;
        this.promoCodeApplied = promoCodeApplied != null ? promoCodeApplied : "";
        this.discountAmount = discountAmount;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod != null ? paymentMethod : "Card";
        this.status = status != null ? status : OrderStatus.COMPLETED;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getTotalItemCount() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public String getPromoCodeApplied() {
        return promoCodeApplied;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
