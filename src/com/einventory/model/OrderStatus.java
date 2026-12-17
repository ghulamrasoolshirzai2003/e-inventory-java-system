package com.einventory.model;

/**
 * Lifecycle status of a customer order.
 */
public enum OrderStatus {
    COMPLETED("Completed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    REFUNDED("Refunded");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
