package com.einventory.model;

import java.util.Objects;

/**
 * Represents a purchasable product tracked in the E-Inventory catalog.
 */
public class Product {
    private String id;
    private String sku;
    private String name;
    private String category;
    private String description;
    private double price;
    private int stockQuantity;
    private int lowStockThreshold;
    private boolean active;

    public Product(String id, String sku, String name, String category, String description,
                   double price, int stockQuantity, int lowStockThreshold, boolean active) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.sku = Objects.requireNonNull(sku, "sku must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.description = description != null ? description : "";
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.lowStockThreshold = Math.max(1, lowStockThreshold);
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = Math.max(0, stockQuantity);
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = Math.max(1, lowStockThreshold);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isOutOfStock() {
        return stockQuantity <= 0;
    }

    public boolean isLowStock() {
        return stockQuantity > 0 && stockQuantity <= lowStockThreshold;
    }

    public String getStockStatusLabel() {
        if (!active) {
            return "Disabled";
        }
        if (isOutOfStock()) {
            return "Out of Stock";
        }
        if (isLowStock()) {
            return "Low Stock";
        }
        return "In Stock";
    }
}
