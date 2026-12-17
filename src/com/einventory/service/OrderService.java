package com.einventory.service;

import com.einventory.model.CartItem;
import com.einventory.model.Order;
import com.einventory.model.OrderItem;
import com.einventory.model.OrderStatus;
import com.einventory.model.Product;
import com.einventory.model.Promotion;
import com.einventory.model.User;
import com.einventory.repository.DataStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Processes customer checkouts, deducts inventory atomically, records promotion redemptions,
 * and supplies order analytics for the admin dashboard.
 */
public class OrderService {
    private final DataStore store;

    public OrderService(DataStore store) {
        this.store = store;
    }

    /**
     * Validates stock, deducts inventory, records the order, and clears the cart.
     */
    public synchronized Order checkout(User customer, CartService cart, String paymentMethod) {
        if (customer == null) {
            throw new IllegalStateException("A signed-in customer is required to check out.");
        }
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        // 1. Validate live inventory for all items before mutating anything
        for (CartItem ci : cart.getItems()) {
            Product live = store.findProductById(ci.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product no longer exists: " + ci.getProduct().getName()));
            if (!live.isActive()) {
                throw new IllegalArgumentException(live.getName() + " is no longer available.");
            }
            if (live.getStockQuantity() < ci.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for " + live.getName()
                        + " (Available: " + live.getStockQuantity() + ").");
            }
        }

        // 2. Capture totals before clearing cart
        double subtotal = cart.getSubtotal();
        double discount = cart.getDiscountAmount();
        double tax = cart.getTaxAmount();
        double total = cart.getGrandTotal();
        Promotion promo = cart.getAppliedPromotion();
        String promoCode = promo != null ? promo.getCode() : "";

        // 3. Deduct inventory and build immutable order items
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cart.getItems()) {
            Product live = store.findProductById(ci.getProduct().getId()).orElseThrow();
            live.setStockQuantity(live.getStockQuantity() - ci.getQuantity());
            orderItems.add(new OrderItem(
                    live.getId(), live.getSku(), live.getName(), live.getCategory(),
                    live.getPrice(), ci.getQuantity()
            ));
        }

        if (promo != null) {
            promo.incrementUsageCount();
            store.savePromotions();
        }

        Order order = new Order(
                store.nextOrderId(),
                customer.getId(),
                customer.getFullName(),
                orderItems,
                subtotal,
                promoCode,
                discount,
                tax,
                total,
                paymentMethod,
                OrderStatus.COMPLETED,
                LocalDateTime.now()
        );

        store.getOrders().add(order);
        store.saveProducts();
        store.saveOrders();
        cart.clear();
        return order;
    }

    public List<Order> getAllOrdersNewestFirst() {
        return store.getOrders().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public List<Order> getOrdersForUser(String userId) {
        return store.getOrders().stream()
                .filter(o -> o.getUserId().equals(userId))
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public void updateOrderStatus(String orderId, OrderStatus status) {
        Order order = store.findOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setStatus(status);
        store.saveOrders();
    }

    public double getTotalRevenue() {
        return store.getOrders().stream()
                .filter(o -> o.getStatus() != OrderStatus.REFUNDED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }

    /**
     * Aggregates gross sales revenue by product category for dashboard charting.
     */
    public Map<String, Double> getRevenueByCategory() {
        Map<String, Double> revenueMap = new LinkedHashMap<>();
        for (Order order : store.getOrders()) {
            if (order.getStatus() == OrderStatus.REFUNDED) {
                continue;
            }
            for (OrderItem item : order.getItems()) {
                revenueMap.merge(item.getCategory(), item.getLineTotal(), Double::sum);
            }
        }
        return revenueMap;
    }
}
