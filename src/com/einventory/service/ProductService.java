package com.einventory.service;

import com.einventory.model.Product;
import com.einventory.repository.DataStore;
import com.einventory.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Manages product catalog CRUD operations, search/filtering, and inventory restocking.
 */
public class ProductService {
    private final DataStore store;

    public ProductService(DataStore store) {
        this.store = store;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(store.getProducts());
    }

    /**
     * Returns all active products visible to customers in the shopping portal.
     */
    public List<Product> getActiveProducts() {
        return store.getProducts().stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Searches and filters products by query, category, status, and optional sort order.
     */
    public List<Product> filterProducts(String query, String category, String statusFilter,
                                        boolean activeOnly, String sortBy) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Product> filtered = store.getProducts().stream()
                .filter(p -> !activeOnly || p.isActive())
                .filter(p -> category == null || category.equalsIgnoreCase("All") || category.isBlank()
                        || p.getCategory().equalsIgnoreCase(category))
                .filter(p -> {
                    if (statusFilter == null || statusFilter.equalsIgnoreCase("All") || statusFilter.isBlank()) {
                        return true;
                    }
                    return p.getStockStatusLabel().equalsIgnoreCase(statusFilter);
                })
                .filter(p -> q.isEmpty()
                        || p.getName().toLowerCase().contains(q)
                        || p.getSku().toLowerCase().contains(q)
                        || p.getCategory().toLowerCase().contains(q)
                        || p.getDescription().toLowerCase().contains(q))
                .collect(Collectors.toList());

        if (sortBy != null) {
            switch (sortBy) {
                case "Price: Low to High" -> filtered.sort(Comparator.comparingDouble(Product::getPrice));
                case "Price: High to Low" -> filtered.sort(Comparator.comparingDouble(Product::getPrice).reversed());
                case "Stock: Low to High" -> filtered.sort(Comparator.comparingInt(Product::getStockQuantity));
                case "Name (A-Z)" -> filtered.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
                default -> { }
            }
        }
        return filtered;
    }

    /**
     * Returns all distinct product categories including "All" as the first option.
     */
    public List<String> getCategoriesWithAll() {
        Set<String> categories = new LinkedHashSet<>();
        categories.add("All");
        for (Product p : store.getProducts()) {
            categories.add(p.getCategory());
        }
        return new ArrayList<>(categories);
    }

    public List<String> getCategories() {
        Set<String> categories = new LinkedHashSet<>();
        for (Product p : store.getProducts()) {
            categories.add(p.getCategory());
        }
        return new ArrayList<>(categories);
    }

    public List<Product> getLowOrOutOfStockProducts() {
        return store.getProducts().stream()
                .filter(p -> p.isActive() && (p.isLowStock() || p.isOutOfStock()))
                .sorted(Comparator.comparingInt(Product::getStockQuantity))
                .collect(Collectors.toList());
    }

    public Product addProduct(String sku, String name, String category, String description,
                              double price, int stockQuantity, int lowStockThreshold, boolean active) {
        validateProductFields(sku, name, category, price, stockQuantity, lowStockThreshold);

        String trimmedSku = sku.trim().toUpperCase();
        boolean skuExists = store.getProducts().stream()
                .anyMatch(p -> p.getSku().equalsIgnoreCase(trimmedSku));
        if (skuExists) {
            throw new IllegalArgumentException("SKU '" + trimmedSku + "' already exists.");
        }

        Product product = new Product(store.nextProductId(), trimmedSku, name.trim(), category.trim(),
                description == null ? "" : description.trim(), price, stockQuantity, lowStockThreshold, active);
        store.getProducts().add(product);
        store.saveProducts();
        return product;
    }

    public Product updateProduct(String productId, String sku, String name, String category,
                                 String description, double price, int stockQuantity,
                                 int lowStockThreshold, boolean active) {
        validateProductFields(sku, name, category, price, stockQuantity, lowStockThreshold);

        Product target = store.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        String trimmedSku = sku.trim().toUpperCase();
        boolean duplicateSku = store.getProducts().stream()
                .anyMatch(p -> !p.getId().equals(productId) && p.getSku().equalsIgnoreCase(trimmedSku));
        if (duplicateSku) {
            throw new IllegalArgumentException("SKU '" + trimmedSku + "' is already used by another product.");
        }

        target.setSku(trimmedSku);
        target.setName(name.trim());
        target.setCategory(category.trim());
        target.setDescription(description == null ? "" : description.trim());
        target.setPrice(price);
        target.setStockQuantity(stockQuantity);
        target.setLowStockThreshold(lowStockThreshold);
        target.setActive(active);
        store.saveProducts();
        return target;
    }

    /**
     * Increases inventory for a specific product by a positive delta.
     */
    public Product increaseInventory(String productId, int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Restock quantity must be a positive number.");
        }
        Product target = store.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        target.setStockQuantity(target.getStockQuantity() + delta);
        store.saveProducts();
        return target;
    }

    /**
     * Adjusts inventory directly to a new non-negative stock level.
     */
    public Product setInventory(String productId, int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Inventory cannot be negative.");
        }
        Product target = store.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        target.setStockQuantity(newQuantity);
        store.saveProducts();
        return target;
    }

    /**
     * Permanently removes a product from the catalog.
     */
    public void removeProduct(String productId) {
        Product target = store.findProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        store.getProducts().remove(target);
        store.saveProducts();
    }

    private void validateProductFields(String sku, String name, String category,
                                       double price, int stockQuantity, int lowStockThreshold) {
        if (!ValidationUtil.isNonBlank(sku)) {
            throw new IllegalArgumentException("Product SKU is required.");
        }
        if (!ValidationUtil.isNonBlank(name)) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (!ValidationUtil.isNonBlank(category)) {
            throw new IllegalArgumentException("Product category is required.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than $0.00.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (lowStockThreshold < 1) {
            throw new IllegalArgumentException("Low-stock alert threshold must be at least 1.");
        }
    }
}
