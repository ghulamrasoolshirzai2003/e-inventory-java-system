package com.einventory.service;

import com.einventory.model.CartItem;
import com.einventory.model.Promotion;
import com.einventory.repository.DataStore;
import com.einventory.util.ValidationUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages promotional campaigns, coupon validation, and discount calculations.
 */
public class PromotionService {
    private final DataStore store;

    public PromotionService(DataStore store) {
        this.store = store;
    }

    public List<Promotion> getAllPromotions() {
        return new ArrayList<>(store.getPromotions());
    }

    public List<Promotion> getActivePromotions() {
        return store.getPromotions().stream()
                .filter(Promotion::isCurrentlyValid)
                .collect(Collectors.toList());
    }

    public Optional<Promotion> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        String normalized = code.trim().toUpperCase();
        return store.getPromotions().stream()
                .filter(p -> p.getCode().equalsIgnoreCase(normalized))
                .findFirst();
    }

    /**
     * Validates a promo code against the current cart contents and returns the computed discount.
     */
    public double calculateDiscount(Promotion promo, List<CartItem> cartItems) {
        if (promo == null || cartItems == null || cartItems.isEmpty()) {
            return 0.0;
        }
        if (!promo.isCurrentlyValid()) {
            throw new IllegalArgumentException("Promotion '" + promo.getCode() + "' is inactive or expired.");
        }

        double eligibleSubtotal = 0.0;
        for (CartItem item : cartItems) {
            boolean matchesCategory = promo.getApplicableCategory().equalsIgnoreCase("ALL")
                    || item.getProduct().getCategory().equalsIgnoreCase(promo.getApplicableCategory());
            if (matchesCategory) {
                eligibleSubtotal += item.getLineTotal();
            }
        }

        if (eligibleSubtotal <= 0.0) {
            throw new IllegalArgumentException("Promotion '" + promo.getCode()
                    + "' applies only to " + promo.getApplicableCategory() + " items.");
        }

        double totalCartSubtotal = cartItems.stream().mapToDouble(CartItem::getLineTotal).sum();
        if (totalCartSubtotal < promo.getMinOrderAmount()) {
            throw new IllegalArgumentException(String.format(
                    "Promotion '%s' requires a minimum order of $%.2f.",
                    promo.getCode(), promo.getMinOrderAmount()));
        }

        double discount;
        if (promo.getDiscountType() == Promotion.DiscountType.PERCENTAGE) {
            discount = eligibleSubtotal * (promo.getDiscountValue() / 100.0);
        } else {
            discount = Math.min(eligibleSubtotal, promo.getDiscountValue());
        }
        return Math.round(discount * 100.0) / 100.0;
    }

    public Promotion createPromotion(String code, String title, String description,
                                     Promotion.DiscountType discountType, double discountValue,
                                     double minOrderAmount, String applicableCategory,
                                     LocalDate startDate, LocalDate endDate, boolean active) {
        validatePromotionFields(code, title, discountType, discountValue, minOrderAmount, startDate, endDate);

        String normalizedCode = code.trim().toUpperCase();
        if (findByCode(normalizedCode).isPresent()) {
            throw new IllegalArgumentException("Promo code '" + normalizedCode + "' already exists.");
        }

        Promotion promo = new Promotion(store.nextPromotionId(), normalizedCode, title.trim(),
                description == null ? "" : description.trim(), discountType, discountValue,
                minOrderAmount, applicableCategory, startDate, endDate, active, 0);
        store.getPromotions().add(promo);
        store.savePromotions();
        return promo;
    }

    public Promotion updatePromotion(String promoId, String code, String title, String description,
                                     Promotion.DiscountType discountType, double discountValue,
                                     double minOrderAmount, String applicableCategory,
                                     LocalDate startDate, LocalDate endDate, boolean active) {
        validatePromotionFields(code, title, discountType, discountValue, minOrderAmount, startDate, endDate);

        Promotion target = store.findPromotionById(promoId)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found: " + promoId));

        String normalizedCode = code.trim().toUpperCase();
        boolean duplicate = store.getPromotions().stream()
                .anyMatch(p -> !p.getId().equals(promoId) && p.getCode().equalsIgnoreCase(normalizedCode));
        if (duplicate) {
            throw new IllegalArgumentException("Promo code '" + normalizedCode + "' is already in use.");
        }

        target.setCode(normalizedCode);
        target.setTitle(title.trim());
        target.setDescription(description == null ? "" : description.trim());
        target.setDiscountType(discountType);
        target.setDiscountValue(discountValue);
        target.setMinOrderAmount(minOrderAmount);
        target.setApplicableCategory(applicableCategory);
        target.setStartDate(startDate);
        target.setEndDate(endDate);
        target.setActive(active);
        store.savePromotions();
        return target;
    }

    public void toggleActive(String promoId) {
        Promotion target = store.findPromotionById(promoId)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found: " + promoId));
        target.setActive(!target.isActive());
        store.savePromotions();
    }

    public void deletePromotion(String promoId) {
        Promotion target = store.findPromotionById(promoId)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found: " + promoId));
        store.getPromotions().remove(target);
        store.savePromotions();
    }

    private void validatePromotionFields(String code, String title, Promotion.DiscountType type,
                                         double value, double minOrder, LocalDate start, LocalDate end) {
        if (!ValidationUtil.isValidPromoCode(code)) {
            throw new IllegalArgumentException("Promo code must be 3-20 alphanumeric characters.");
        }
        if (!ValidationUtil.isNonBlank(title)) {
            throw new IllegalArgumentException("Promotion title is required.");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Discount value must be greater than zero.");
        }
        if (type == Promotion.DiscountType.PERCENTAGE && value > 95) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 95%.");
        }
        if (minOrder < 0) {
            throw new IllegalArgumentException("Minimum order amount cannot be negative.");
        }
        if (start != null && end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be earlier than start date.");
        }
    }
}
