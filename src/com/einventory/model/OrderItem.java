package com.einventory.model;

import java.util.Objects;

/**
 * Immutable snapshot of a product purchased as part of an order.
 */
public class OrderItem {
    private final String productId;
    private final String productSku;
    private final String productName;
    private final String category;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String productId, String productSku, String productName,
                     String category, double unitPrice, int quantity) {
        this.productId = Objects.requireNonNull(productId);
        this.productSku = Objects.requireNonNull(productSku);
        this.productName = Objects.requireNonNull(productName);
        this.category = Objects.requireNonNull(category);
        this.unitPrice = unitPrice;
        this.quantity = Math.max(1, quantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getProductSku() {
        return productSku;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }
}
