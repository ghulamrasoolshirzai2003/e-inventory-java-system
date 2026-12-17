package com.einventory.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a promotional discount or coupon code managed by administrators.
 */
public class Promotion {

    public enum DiscountType {
        PERCENTAGE("Percentage (%)"),
        FIXED_AMOUNT("Fixed Amount ($)");

        private final String displayName;

        DiscountType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private String id;
    private String code;
    private String title;
    private String description;
    private DiscountType discountType;
    private double discountValue;
    private double minOrderAmount;
    private String applicableCategory; // "ALL" or a specific category name
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;
    private int usageCount;

    public Promotion(String id, String code, String title, String description,
                     DiscountType discountType, double discountValue, double minOrderAmount,
                     String applicableCategory, LocalDate startDate, LocalDate endDate,
                     boolean active, int usageCount) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.code = Objects.requireNonNull(code, "code must not be null").trim().toUpperCase();
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.description = description != null ? description : "";
        this.discountType = Objects.requireNonNull(discountType, "discountType must not be null");
        this.discountValue = discountValue;
        this.minOrderAmount = Math.max(0.0, minOrderAmount);
        this.applicableCategory = (applicableCategory == null || applicableCategory.isBlank())
                ? "ALL" : applicableCategory;
        this.startDate = startDate != null ? startDate : LocalDate.now();
        this.endDate = endDate != null ? endDate : LocalDate.now().plusMonths(3);
        this.active = active;
        this.usageCount = Math.max(0, usageCount);
    }

    public String getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code.trim().toUpperCase();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(double discountValue) {
        this.discountValue = discountValue;
    }

    public double getMinOrderAmount() {
        return minOrderAmount;
    }

    public void setMinOrderAmount(double minOrderAmount) {
        this.minOrderAmount = Math.max(0.0, minOrderAmount);
    }

    public String getApplicableCategory() {
        return applicableCategory;
    }

    public void setApplicableCategory(String applicableCategory) {
        this.applicableCategory = (applicableCategory == null || applicableCategory.isBlank())
                ? "ALL" : applicableCategory;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void incrementUsageCount() {
        this.usageCount++;
    }

    /**
     * Checks whether this promotion is active and valid for the current date.
     */
    public boolean isCurrentlyValid() {
        if (!active) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    public String getFormattedValue() {
        if (discountType == DiscountType.PERCENTAGE) {
            return String.format("%.0f%% OFF", discountValue);
        }
        return String.format("$%.2f OFF", discountValue);
    }
}
