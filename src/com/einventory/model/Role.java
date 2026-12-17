package com.einventory.model;

/**
 * Defines user access roles within the E-Inventory system.
 * Determines which interface and permissions a user receives upon login.
 */
public enum Role {
    /** Standard customer role with access to the shopping portal. */
    USER("Normal User"),
    /** Administrator role with access to inventory, promotion, order, and user management. */
    ADMIN("Administrator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
