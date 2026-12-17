package com.einventory.service;

import com.einventory.model.CartItem;
import com.einventory.model.Product;
import com.einventory.model.Promotion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Manages the active customer's shopping cart, stock checks, promo code state, and totals.
 */
public class CartService {
    public static final double TAX_RATE = 0.08; // 8% sales tax

    private final PromotionService promotionService;
    private final List<CartItem> items = new ArrayList<>();
    private Promotion appliedPromotion;

    public CartService(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    /**
     * Adds a product to the cart while enforcing live stock limits.
     */
    public void addItem(Product product, int quantityToAdd) {
        if (product == null || !product.isActive()) {
            throw new IllegalArgumentException("This product is currently unavailable.");
        }
        if (quantityToAdd <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (product.isOutOfStock()) {
            throw new IllegalArgumentException(product.getName() + " is currently out of stock.");
        }

        Optional<CartItem> existing = findItem(product.getId());
        int currentQty = existing.map(CartItem::getQuantity).orElse(0);
        int requestedTotal = currentQty + quantityToAdd;

        if (requestedTotal > product.getStockQuantity()) {
            throw new IllegalArgumentException("Only " + product.getStockQuantity()
                    + " unit(s) of " + product.getName() + " available in stock.");
        }

        if (existing.isPresent()) {
            existing.get().setQuantity(requestedTotal);
        } else {
            items.add(new CartItem(product, quantityToAdd));
        }
    }

    /**
     * Updates the quantity of an existing cart item, or removes it if quantity <= 0.
     */
    public void updateQuantity(String productId, int newQuantity) {
        Optional<CartItem> existing = findItem(productId);
        if (existing.isEmpty()) {
            return;
        }
        if (newQuantity <= 0) {
            items.remove(existing.get());
            revalidatePromotionSilently();
            return;
        }
        Product product = existing.get().getProduct();
        if (newQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException("Only " + product.getStockQuantity()
                    + " unit(s) of " + product.getName() + " available in stock.");
        }
        existing.get().setQuantity(newQuantity);
        revalidatePromotionSilently();
    }

    public void removeItem(String productId) {
        items.removeIf(item -> item.getProduct().getId().equals(productId));
        revalidatePromotionSilently();
    }

    public void clear() {
        items.clear();
        appliedPromotion = null;
    }

    /**
     * Applies a promo code to the cart, throwing an informative error if invalid.
     */
    public Promotion applyPromoCode(String code) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Add items to your cart before applying a promo code.");
        }
        Promotion promo = promotionService.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Promo code '" + code + "' not found."));
        // Validate eligibility against current cart
        promotionService.calculateDiscount(promo, items);
        this.appliedPromotion = promo;
        return promo;
    }

    public void removePromotion() {
        this.appliedPromotion = null;
    }

    public Promotion getAppliedPromotion() {
        return appliedPromotion;
    }

    public double getSubtotal() {
        double sum = items.stream().mapToDouble(CartItem::getLineTotal).sum();
        return round(sum);
    }

    public double getDiscountAmount() {
        if (appliedPromotion == null || items.isEmpty()) {
            return 0.0;
        }
        try {
            return promotionService.calculateDiscount(appliedPromotion, items);
        } catch (IllegalArgumentException e) {
            appliedPromotion = null;
            return 0.0;
        }
    }

    public double getTaxAmount() {
        double taxable = Math.max(0.0, getSubtotal() - getDiscountAmount());
        return round(taxable * TAX_RATE);
    }

    public double getGrandTotal() {
        double total = Math.max(0.0, getSubtotal() - getDiscountAmount()) + getTaxAmount();
        return round(total);
    }

    private Optional<CartItem> findItem(String productId) {
        return items.stream().filter(i -> i.getProduct().getId().equals(productId)).findFirst();
    }

    private void revalidatePromotionSilently() {
        if (appliedPromotion != null) {
            if (items.isEmpty()) {
                appliedPromotion = null;
                return;
            }
            try {
                promotionService.calculateDiscount(appliedPromotion, items);
            } catch (IllegalArgumentException e) {
                appliedPromotion = null;
            }
        }
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
