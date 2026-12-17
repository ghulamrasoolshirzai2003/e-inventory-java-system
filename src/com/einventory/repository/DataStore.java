package com.einventory.repository;

import com.einventory.model.Order;
import com.einventory.model.OrderItem;
import com.einventory.model.OrderStatus;
import com.einventory.model.Product;
import com.einventory.model.Promotion;
import com.einventory.model.Role;
import com.einventory.model.User;
import com.einventory.util.PasswordUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Local file-backed repository managing users, products, promotions, and orders.
 * Persists records to human-readable UTF-8 data files under the configured data directory,
 * and automatically seeds realistic starter data on first launch.
 */
public class DataStore {
    private static final String DELIM = "\t";

    private final Path dataDir;
    private final List<User> users = new CopyOnWriteArrayList<>();
    private final List<Product> products = new CopyOnWriteArrayList<>();
    private final List<Promotion> promotions = new CopyOnWriteArrayList<>();
    private final List<Order> orders = new CopyOnWriteArrayList<>();
    private String rememberedUsername = "";

    public DataStore() {
        this(Paths.get("data"));
    }

    public DataStore(Path dataDir) {
        this.dataDir = dataDir;
        loadOrSeed();
    }

    /**
     * Loads existing records from disk or initializes default demo data if none exist yet.
     */
    public synchronized void loadOrSeed() {
        users.clear();
        products.clear();
        promotions.clear();
        orders.clear();

        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to create data directory: " + dataDir, e);
        }

        Path usersFile = dataDir.resolve("users.db");
        if (!Files.exists(usersFile)) {
            seedDefaultData();
            saveAll();
        } else {
            loadUsers();
            loadProducts();
            loadPromotions();
            loadOrders();
            loadPreferences();
        }
    }

    /**
     * Resets all repositories back to the curated demo dataset.
     */
    public synchronized void resetToDemoData() {
        users.clear();
        products.clear();
        promotions.clear();
        orders.clear();
        rememberedUsername = "";
        seedDefaultData();
        saveAll();
    }

    private void seedDefaultData() {
        // Default Accounts (passwords hashed with salted SHA-256)
        addSeedUser("USR-001", "System Administrator", "admin", "admin@einventory.com", "admin123", Role.ADMIN, true);
        addSeedUser("USR-002", "John Wilson", "john", "john@einventory.com", "user123", Role.USER, true);
        addSeedUser("USR-003", "Sarah Chen", "sarah", "sarah@einventory.com", "user123", Role.USER, true);
        addSeedUser("USR-004", "Marcus Rivera", "marcus", "marcus@einventory.com", "user123", Role.USER, false);

        // Curated Retail & Cafe Inventory Catalog
        products.add(new Product("PRD-101", "BEV-001", "Artisan Cold Brew", "Beverages",
                "Slow-steeped 18-hour arabica cold brew coffee (350ml bottle).", 4.50, 42, 10, true));
        products.add(new Product("PRD-102", "BEV-002", "Sparkling Citrus Soda", "Beverages",
                "Crisp blood-orange and yuzu sparkling refreshment.", 3.25, 58, 12, true));
        products.add(new Product("PRD-103", "BEV-003", "Matcha Oat Latte", "Beverages",
                "Ceremonial-grade Kyoto matcha blended with creamy oat milk.", 5.20, 6, 10, true));
        products.add(new Product("PRD-104", "BEV-004", "Alpine Spring Water", "Beverages",
                "Naturally filtered mineral spring water (500ml).", 2.00, 90, 15, true));

        products.add(new Product("PRD-201", "SNK-001", "Sea Salt Kettle Chips", "Snacks",
                "Small-batch golden potato chips dusted with Atlantic sea salt.", 3.50, 35, 10, true));
        products.add(new Product("PRD-202", "SNK-002", "Dark Chocolate Almonds", "Snacks",
                "Roasted California almonds coated in 70% dark cocoa.", 6.75, 8, 10, true));
        products.add(new Product("PRD-203", "SNK-003", "Butter Croissant", "Snacks",
                "Flaky French-style laminated pastry baked fresh daily.", 4.10, 22, 8, true));
        products.add(new Product("PRD-204", "SNK-004", "Honey Oat Granola Bar", "Snacks",
                "Whole-grain oats, wildflower honey, and toasted pumpkin seeds.", 2.95, 0, 8, true));

        products.add(new Product("PRD-301", "ELC-001", "Wireless Ergonomic Mouse", "Electronics",
                "Silent-click dual-mode Bluetooth & 2.4GHz precision mouse.", 29.99, 18, 5, true));
        products.add(new Product("PRD-302", "ELC-002", "USB-C 65W GaN Charger", "Electronics",
                "Compact 3-port fast charger for laptops, tablets, and phones.", 39.50, 4, 6, true));
        products.add(new Product("PRD-303", "ELC-003", "ANC Studio Earbuds", "Electronics",
                "Active noise-cancelling earbuds with 30-hour charging case.", 79.00, 14, 5, true));
        products.add(new Product("PRD-304", "ELC-004", "Mechanical TKL Keyboard", "Electronics",
                "Hot-swappable tactile switches with white LED backlight.", 89.99, 9, 4, true));

        products.add(new Product("PRD-401", "ACC-001", "Insulated Steel Tumbler", "Accessories",
                "Double-wall vacuum tumbler keeps drinks cold 24h / hot 12h.", 24.00, 27, 8, true));
        products.add(new Product("PRD-402", "ACC-002", "Canvas Tech Organizer", "Accessories",
                "Water-resistant pouch for cables, adapters, and SSDs.", 19.50, 15, 5, true));
        products.add(new Product("PRD-403", "ACC-003", "Minimalist Desk Mat", "Accessories",
                "Smooth vegan-leather stitched desk pad (80x35cm).", 26.00, 11, 5, true));

        products.add(new Product("PRD-501", "ESS-001", "Hardcover Dot Notebook", "Essentials",
                "160gsm archival ivory paper, lay-flat binding (A5).", 14.50, 31, 8, true));
        products.add(new Product("PRD-502", "ESS-002", "Fine-Tip Gel Pen Set", "Essentials",
                "Pack of 6 quick-dry 0.5mm black pigment gel pens.", 8.90, 45, 10, true));

        // Active & Scheduled Promotions
        LocalDate today = LocalDate.now();
        promotions.add(new Promotion("PRM-001", "WELCOME10", "Welcome 10% Off",
                "10% off your entire cart on orders of $15 or more.",
                Promotion.DiscountType.PERCENTAGE, 10.0, 15.0, "ALL",
                today.minusDays(10), today.plusMonths(6), true, 12));
        promotions.add(new Promotion("PRM-002", "TECH20", "Tech Upgrade $20 Off",
                "$20 instant savings on Electronics orders over $75.",
                Promotion.DiscountType.FIXED_AMOUNT, 20.0, 75.0, "Electronics",
                today.minusDays(5), today.plusMonths(3), true, 5));
        promotions.add(new Promotion("PRM-003", "CAFE15", "Beverage Break 15%",
                "Save 15% on any Beverages purchase, no minimum required.",
                Promotion.DiscountType.PERCENTAGE, 15.0, 0.0, "Beverages",
                today.minusDays(3), today.plusMonths(2), true, 8));
        promotions.add(new Promotion("PRM-004", "FLASH5", "Flat $5 Loyalty Bonus",
                "$5 off orders of $25 or more across all categories.",
                Promotion.DiscountType.FIXED_AMOUNT, 5.0, 25.0, "ALL",
                today.minusDays(15), today.plusMonths(1), false, 3));

        // Seed Historical Orders so Admin Reports & Customer History are immediately rich
        List<OrderItem> ord1Items = List.of(
                new OrderItem("PRD-301", "ELC-001", "Wireless Ergonomic Mouse", "Electronics", 29.99, 1),
                new OrderItem("PRD-101", "BEV-001", "Artisan Cold Brew", "Beverages", 4.50, 2)
        );
        orders.add(new Order("ORD-1001", "USR-002", "John Wilson", ord1Items,
                38.99, "WELCOME10", 3.90, 2.81, 37.90, "Credit Card",
                OrderStatus.COMPLETED, LocalDateTime.now().minusDays(3).withHour(11).withMinute(20)));

        List<OrderItem> ord2Items = List.of(
                new OrderItem("PRD-303", "ELC-003", "ANC Studio Earbuds", "Electronics", 79.00, 1),
                new OrderItem("PRD-401", "ACC-001", "Insulated Steel Tumbler", "Accessories", 24.00, 1)
        );
        orders.add(new Order("ORD-1002", "USR-003", "Sarah Chen", ord2Items,
                103.00, "TECH20", 20.00, 6.64, 89.64, "Digital Wallet",
                OrderStatus.SHIPPED, LocalDateTime.now().minusDays(2).withHour(15).withMinute(45)));

        List<OrderItem> ord3Items = List.of(
                new OrderItem("PRD-201", "SNK-001", "Sea Salt Kettle Chips", "Snacks", 3.50, 3),
                new OrderItem("PRD-102", "BEV-002", "Sparkling Citrus Soda", "Beverages", 3.25, 2),
                new OrderItem("PRD-501", "ESS-001", "Hardcover Dot Notebook", "Essentials", 14.50, 1)
        );
        orders.add(new Order("ORD-1003", "USR-002", "John Wilson", ord3Items,
                31.50, "", 0.00, 2.52, 34.02, "Debit Card",
                OrderStatus.PROCESSING, LocalDateTime.now().minusHours(5)));
    }

    private void addSeedUser(String id, String fullName, String username, String email,
                             String plainPassword, Role role, boolean active) {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(plainPassword, salt);
        users.add(new User(id, fullName, username, email, salt, hash, role, active, LocalDateTime.now().minusDays(14)));
    }

    // --- Accessors ---

    public List<User> getUsers() {
        return users;
    }

    public List<Product> getProducts() {
        return products;
    }

    public List<Promotion> getPromotions() {
        return promotions;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public String getRememberedUsername() {
        return rememberedUsername;
    }

    public synchronized void setRememberedUsername(String username) {
        this.rememberedUsername = username == null ? "" : username.trim();
        savePreferences();
    }

    public Optional<User> findUserById(String id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    public Optional<Product> findProductById(String id) {
        return products.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public Optional<Promotion> findPromotionById(String id) {
        return promotions.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public Optional<Order> findOrderById(String id) {
        return orders.stream().filter(o -> o.getOrderId().equals(id)).findFirst();
    }

    public synchronized String nextUserId() {
        int max = users.stream().mapToInt(u -> parseSeq(u.getId(), "USR-")).max().orElse(0);
        return String.format("USR-%03d", max + 1);
    }

    public synchronized String nextProductId() {
        int max = products.stream().mapToInt(p -> parseSeq(p.getId(), "PRD-")).max().orElse(100);
        return String.format("PRD-%03d", max + 1);
    }

    public synchronized String nextPromotionId() {
        int max = promotions.stream().mapToInt(p -> parseSeq(p.getId(), "PRM-")).max().orElse(0);
        return String.format("PRM-%03d", max + 1);
    }

    public synchronized String nextOrderId() {
        int max = orders.stream().mapToInt(o -> parseSeq(o.getOrderId(), "ORD-")).max().orElse(1000);
        return String.format("ORD-%04d", max + 1);
    }

    private int parseSeq(String id, String prefix) {
        try {
            if (id != null && id.startsWith(prefix)) {
                return Integer.parseInt(id.substring(prefix.length()));
            }
        } catch (NumberFormatException ignored) {
        }
        return 0;
    }

    // --- Persistence ---

    public synchronized void saveAll() {
        saveUsers();
        saveProducts();
        savePromotions();
        saveOrders();
        savePreferences();
    }

    public synchronized void saveUsers() {
        List<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(String.join(DELIM,
                    enc(u.getId()),
                    enc(u.getFullName()),
                    enc(u.getUsername()),
                    enc(u.getEmail()),
                    enc(u.getPasswordSalt()),
                    enc(u.getPasswordHash()),
                    u.getRole().name(),
                    String.valueOf(u.isActive()),
                    u.getCreatedAt().toString()
            ));
        }
        writeLines(dataDir.resolve("users.db"), lines);
    }

    public synchronized void saveProducts() {
        List<String> lines = new ArrayList<>();
        for (Product p : products) {
            lines.add(String.join(DELIM,
                    enc(p.getId()),
                    enc(p.getSku()),
                    enc(p.getName()),
                    enc(p.getCategory()),
                    enc(p.getDescription()),
                    String.valueOf(p.getPrice()),
                    String.valueOf(p.getStockQuantity()),
                    String.valueOf(p.getLowStockThreshold()),
                    String.valueOf(p.isActive())
            ));
        }
        writeLines(dataDir.resolve("products.db"), lines);
    }

    public synchronized void savePromotions() {
        List<String> lines = new ArrayList<>();
        for (Promotion p : promotions) {
            lines.add(String.join(DELIM,
                    enc(p.getId()),
                    enc(p.getCode()),
                    enc(p.getTitle()),
                    enc(p.getDescription()),
                    p.getDiscountType().name(),
                    String.valueOf(p.getDiscountValue()),
                    String.valueOf(p.getMinOrderAmount()),
                    enc(p.getApplicableCategory()),
                    p.getStartDate().toString(),
                    p.getEndDate().toString(),
                    String.valueOf(p.isActive()),
                    String.valueOf(p.getUsageCount())
            ));
        }
        writeLines(dataDir.resolve("promotions.db"), lines);
    }

    public synchronized void saveOrders() {
        List<String> lines = new ArrayList<>();
        for (Order o : orders) {
            StringBuilder itemsEncoded = new StringBuilder();
            for (int i = 0; i < o.getItems().size(); i++) {
                OrderItem item = o.getItems().get(i);
                if (i > 0) {
                    itemsEncoded.append(";");
                }
                itemsEncoded.append(enc(item.getProductId())).append(",")
                        .append(enc(item.getProductSku())).append(",")
                        .append(enc(item.getProductName())).append(",")
                        .append(enc(item.getCategory())).append(",")
                        .append(item.getUnitPrice()).append(",")
                        .append(item.getQuantity());
            }
            lines.add(String.join(DELIM,
                    enc(o.getOrderId()),
                    enc(o.getUserId()),
                    enc(o.getCustomerName()),
                    itemsEncoded.toString(),
                    String.valueOf(o.getSubtotal()),
                    enc(o.getPromoCodeApplied()),
                    String.valueOf(o.getDiscountAmount()),
                    String.valueOf(o.getTaxAmount()),
                    String.valueOf(o.getTotalAmount()),
                    enc(o.getPaymentMethod()),
                    o.getStatus().name(),
                    o.getCreatedAt().toString()
            ));
        }
        writeLines(dataDir.resolve("orders.db"), lines);
    }

    private void savePreferences() {
        writeLines(dataDir.resolve("prefs.db"), List.of(enc(rememberedUsername)));
    }

    private void loadUsers() {
        for (String line : readLines(dataDir.resolve("users.db"))) {
            String[] p = line.split(DELIM, -1);
            if (p.length >= 9) {
                users.add(new User(
                        dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]),
                        dec(p[4]), dec(p[5]),
                        Role.valueOf(p[6]),
                        Boolean.parseBoolean(p[7]),
                        LocalDateTime.parse(p[8])
                ));
            }
        }
    }

    private void loadProducts() {
        for (String line : readLines(dataDir.resolve("products.db"))) {
            String[] p = line.split(DELIM, -1);
            if (p.length >= 9) {
                products.add(new Product(
                        dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]), dec(p[4]),
                        Double.parseDouble(p[5]),
                        Integer.parseInt(p[6]),
                        Integer.parseInt(p[7]),
                        Boolean.parseBoolean(p[8])
                ));
            }
        }
    }

    private void loadPromotions() {
        for (String line : readLines(dataDir.resolve("promotions.db"))) {
            String[] p = line.split(DELIM, -1);
            if (p.length >= 12) {
                promotions.add(new Promotion(
                        dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]),
                        Promotion.DiscountType.valueOf(p[4]),
                        Double.parseDouble(p[5]),
                        Double.parseDouble(p[6]),
                        dec(p[7]),
                        LocalDate.parse(p[8]),
                        LocalDate.parse(p[9]),
                        Boolean.parseBoolean(p[10]),
                        Integer.parseInt(p[11])
                ));
            }
        }
    }

    private void loadOrders() {
        for (String line : readLines(dataDir.resolve("orders.db"))) {
            String[] p = line.split(DELIM, -1);
            if (p.length >= 12) {
                List<OrderItem> items = new ArrayList<>();
                if (!p[3].isBlank()) {
                    for (String token : p[3].split(";")) {
                        String[] f = token.split(",", -1);
                        if (f.length >= 6) {
                            items.add(new OrderItem(
                                    dec(f[0]), dec(f[1]), dec(f[2]), dec(f[3]),
                                    Double.parseDouble(f[4]),
                                    Integer.parseInt(f[5])
                            ));
                        }
                    }
                }
                orders.add(new Order(
                        dec(p[0]), dec(p[1]), dec(p[2]), items,
                        Double.parseDouble(p[4]),
                        dec(p[5]),
                        Double.parseDouble(p[6]),
                        Double.parseDouble(p[7]),
                        Double.parseDouble(p[8]),
                        dec(p[9]),
                        OrderStatus.valueOf(p[10]),
                        LocalDateTime.parse(p[11])
                ));
            }
        }
    }

    private void loadPreferences() {
        List<String> lines = readLines(dataDir.resolve("prefs.db"));
        if (!lines.isEmpty()) {
            rememberedUsername = dec(lines.get(0));
        }
    }

    private void writeLines(Path file, List<String> lines) {
        try {
            Files.createDirectories(dataDir);
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save data file: " + file, e);
        }
    }

    private List<String> readLines(Path file) {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<String> raw = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<String> cleaned = new ArrayList<>();
            for (String line : raw) {
                if (!line.isBlank()) {
                    cleaned.add(line);
                }
            }
            return cleaned;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read data file: " + file, e);
        }
    }

    private static String enc(String value) {
        String safe = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safe.getBytes(StandardCharsets.UTF_8));
    }

    private static String dec(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return "";
        }
        return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
    }
}
