package com.einventory.model;

import java.util.Objects;

/**
 * Represents a line item in a user's active shopping cart.
 */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = Objects.requireNonNull(product, "product must not be null");
        this.quantity = Math.max(1, quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(1, quantity);
    }

    public double getLineTotal() {
        return product.getPrice() * quantity;
    }
}
