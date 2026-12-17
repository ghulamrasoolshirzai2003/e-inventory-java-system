package com.einventory.ui;

import com.einventory.model.CartItem;
import com.einventory.model.Order;
import com.einventory.model.Product;
import com.einventory.model.Promotion;
import com.einventory.model.User;
import com.einventory.service.CartService;
import com.einventory.service.OrderService;
import com.einventory.service.ProductService;
import com.einventory.service.PromotionService;
import com.einventory.ui.components.BadgeLabel;
import com.einventory.ui.components.IconFactory;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.RoundedPanel;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.CurrencyUtil;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;

/**
 * Normal User interface providing full shopping platform capabilities:
 * product browsing, category & keyword filtering, live shopping cart management,
 * promotional code redemption, checkout with receipts, and personal order history.
 */
public class CustomerPortalPanel extends JPanel {
    private static final String VIEW_SHOP = "SHOP";
    private static final String VIEW_ORDERS = "ORDERS";

    private final ProductService productService;
    private final PromotionService promotionService;
    private final CartService cartService;
    private final OrderService orderService;
    private final Runnable onLogout;

    private User currentUser;
    private String selectedCategory = "All";

    // Header
    private final JLabel userGreetingLabel = new JLabel();
    private final ModernButton shopTabBtn = new ModernButton("Shop Catalog", ModernButton.Variant.PRIMARY);
    private final ModernButton ordersTabBtn = new ModernButton("My Orders", ModernButton.Variant.SECONDARY);

    // Card Switcher
    private final CardLayout contentCards = new CardLayout();
    private final JPanel contentHost = new JPanel(contentCards);

    // Promo Banner & Catalog Controls
    private final JPanel promoBannerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final JPanel categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> sortCombo = new JComboBox<>(new String[]{
            "Featured", "Price: Low to High", "Price: High to Low", "Name (A-Z)"
    });
    private final JPanel productGrid = new JPanel(new GridLayout(0, 3, 14, 14));

    // Cart Sidebar
    private final BadgeLabel cartCountBadge = new BadgeLabel("0 items", Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT);
    private final JPanel cartItemsContainer = new JPanel();
    private final JTextField promoCodeField = new JTextField();
    private final JLabel promoStatusLabel = new JLabel(" ");
    private final JLabel subtotalVal = new JLabel("$0.00");
    private final JLabel discountVal = new JLabel("-$0.00");
    private final JLabel taxVal = new JLabel("$0.00");
    private final JLabel totalVal = new JLabel("$0.00");
    private final ModernButton checkoutBtn = new ModernButton("Proceed to Checkout", ModernButton.Variant.PRIMARY);

    // Orders History Table
    private final DefaultTableModel ordersTableModel = new DefaultTableModel(
            new Object[]{"Order ID", "Date", "Items", "Promo Code", "Payment", "Total", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable ordersTable = new JTable(ordersTableModel);
    private List<Order> displayedOrders = List.of();

    public CustomerPortalPanel(ProductService productService, PromotionService promotionService,
                               CartService cartService, OrderService orderService, Runnable onLogout) {
        this.productService = productService;
        this.promotionService = promotionService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.onLogout = onLogout;
        initUi();
    }

    private void initUi() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_CANVAS);

        add(buildTopHeader(), BorderLayout.NORTH);

        contentHost.setOpaque(false);
        contentHost.add(buildShopView(), VIEW_SHOP);
        contentHost.add(buildOrdersView(), VIEW_ORDERS);
        add(contentHost, BorderLayout.CENTER);
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)
        ));

        // Left: Brand + Tabs
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel logo = new JLabel("E-Inventory Store", IconFactory.logoMark(30), JLabel.LEFT);
        logo.setIconTextGap(10);
        logo.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 17));
        logo.setForeground(Theme.TEXT_PRIMARY);
        left.add(logo);
        left.add(Box.createHorizontalStrut(12));

        shopTabBtn.addActionListener(e -> switchView(VIEW_SHOP));
        ordersTabBtn.addActionListener(e -> switchView(VIEW_ORDERS));
        left.add(shopTabBtn);
        left.add(ordersTabBtn);

        // Right: User info + Logout
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        userGreetingLabel.setFont(Theme.FONT_BODY_BOLD);
        userGreetingLabel.setForeground(Theme.TEXT_PRIMARY);
        BadgeLabel roleBadge = new BadgeLabel("CUSTOMER", Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT);
        ModernButton logoutBtn = new ModernButton("Sign Out", ModernButton.Variant.SECONDARY);
        logoutBtn.addActionListener(e -> {
            cartService.clear();
            onLogout.run();
        });

        right.add(userGreetingLabel);
        right.add(roleBadge);
        right.add(logoutBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildShopView() {
        JPanel shop = new JPanel(new BorderLayout(18, 0));
        shop.setOpaque(false);
        shop.setBorder(BorderFactory.createEmptyBorder(14, 20, 18, 20));

        // Left Catalog Area
        JPanel catalogColumn = new JPanel(new BorderLayout(0, 12));
        catalogColumn.setOpaque(false);

        // Top controls stack (Promo Banner + Category Pills + Search/Sort)
        JPanel topStack = new JPanel(new BorderLayout(0, 10));
        topStack.setOpaque(false);

        promoBannerPanel.setOpaque(true);
        promoBannerPanel.setBackground(Theme.PRIMARY_SOFT);
        promoBannerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254), 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        promoBannerPanel.setPreferredSize(new Dimension(0, 44));
        topStack.add(promoBannerPanel, BorderLayout.NORTH);

        // Two-row filter strip so all categories and search controls have generous breathing room
        JPanel filterStack = new JPanel(new BorderLayout(0, 8));
        filterStack.setOpaque(false);

        categoryBar.setOpaque(false);
        categoryBar.setPreferredSize(new Dimension(0, 38));
        filterStack.add(categoryBar, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        JLabel catalogHeading = new JLabel("Product Catalog");
        catalogHeading.setFont(Theme.FONT_SUBTITLE);
        catalogHeading.setForeground(Theme.TEXT_PRIMARY);
        searchRow.add(catalogHeading, BorderLayout.WEST);

        JPanel searchSort = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchSort.setOpaque(false);
        TableStyler.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(210, 34));
        searchField.setToolTipText("Search by product name, SKU, or description");
        searchField.putClientProperty("JTextField.placeholderText", "Search products...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshProductGrid(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshProductGrid(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshProductGrid(); }
        });

        sortCombo.setPreferredSize(new Dimension(165, 34));
        sortCombo.addActionListener(e -> refreshProductGrid());

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(Theme.FONT_SMALL_BOLD);
        searchLbl.setForeground(Theme.TEXT_SECONDARY);
        searchSort.add(searchLbl);
        searchSort.add(searchField);
        searchSort.add(sortCombo);
        searchRow.add(searchSort, BorderLayout.EAST);

        filterStack.add(searchRow, BorderLayout.SOUTH);
        topStack.add(filterStack, BorderLayout.SOUTH);
        catalogColumn.add(topStack, BorderLayout.NORTH);

        // Product Grid wrapped so cards keep clean height
        productGrid.setOpaque(false);
        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setOpaque(false);
        gridHolder.add(productGrid, BorderLayout.NORTH);

        JScrollPane catalogScroll = new JScrollPane(gridHolder);
        catalogScroll.setBorder(null);
        catalogScroll.setOpaque(false);
        catalogScroll.getViewport().setOpaque(false);
        catalogScroll.getVerticalScrollBar().setUnitIncrement(18);
        catalogColumn.add(catalogScroll, BorderLayout.CENTER);

        shop.add(catalogColumn, BorderLayout.CENTER);
        shop.add(buildCartSidebar(), BorderLayout.EAST);
        return shop;
    }

    private JPanel buildCartSidebar() {
        RoundedPanel cartCard = new RoundedPanel(new BorderLayout(0, 12), 16, Color.WHITE, Theme.BORDER);
        cartCard.setPreferredSize(new Dimension(365, 0));
        cartCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Cart Header
        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);
        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleGroup.setOpaque(false);
        JLabel cartTitle = new JLabel("Shopping Cart", IconFactory.cartIcon(20, Theme.PRIMARY), JLabel.LEFT);
        cartTitle.setIconTextGap(8);
        cartTitle.setFont(Theme.FONT_SUBTITLE);
        cartTitle.setForeground(Theme.TEXT_PRIMARY);
        titleGroup.add(cartTitle);
        titleGroup.add(cartCountBadge);

        ModernButton clearBtn = new ModernButton("Clear", ModernButton.Variant.GHOST);
        clearBtn.setFont(Theme.FONT_SMALL_BOLD);
        clearBtn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        clearBtn.addActionListener(e -> {
            cartService.clear();
            promoCodeField.setText("");
            promoStatusLabel.setText(" ");
            refreshCartPanel();
        });

        cartHeader.add(titleGroup, BorderLayout.WEST);
        cartHeader.add(clearBtn, BorderLayout.EAST);
        cartCard.add(cartHeader, BorderLayout.NORTH);

        // Cart Items List
        cartItemsContainer.setLayout(new BoxLayout(cartItemsContainer, BoxLayout.Y_AXIS));
        cartItemsContainer.setBackground(Color.WHITE);

        JScrollPane cartScroll = new JScrollPane(cartItemsContainer);
        cartScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.BORDER));
        cartScroll.getViewport().setBackground(Color.WHITE);
        cartScroll.getVerticalScrollBar().setUnitIncrement(14);
        cartCard.add(cartScroll, BorderLayout.CENTER);

        // Bottom Promo + Totals + Checkout Button
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JLabel promoLbl = new JLabel("Promo Code");
        promoLbl.setFont(Theme.FONT_SMALL_BOLD);
        promoLbl.setForeground(Theme.TEXT_SECONDARY);
        promoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(promoLbl);
        bottom.add(Box.createVerticalStrut(5));

        JPanel promoInputRow = new JPanel(new BorderLayout(8, 0));
        promoInputRow.setOpaque(false);
        promoInputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        promoInputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        TableStyler.styleTextField(promoCodeField);
        ModernButton applyPromoBtn = new ModernButton("Apply", ModernButton.Variant.SECONDARY);
        applyPromoBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        applyPromoBtn.addActionListener(e -> applyPromo(promoCodeField.getText()));
        promoInputRow.add(promoCodeField, BorderLayout.CENTER);
        promoInputRow.add(applyPromoBtn, BorderLayout.EAST);
        bottom.add(promoInputRow);
        bottom.add(Box.createVerticalStrut(4));

        promoStatusLabel.setFont(Theme.FONT_SMALL_BOLD);
        promoStatusLabel.setForeground(Theme.SUCCESS);
        promoStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(promoStatusLabel);
        bottom.add(Box.createVerticalStrut(8));

        // Totals Grid
        JPanel totals = new JPanel(new GridLayout(4, 2, 4, 5));
        totals.setOpaque(false);
        totals.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));
        totals.setAlignmentX(Component.LEFT_ALIGNMENT);

        addTotalLine(totals, "Subtotal", subtotalVal, Theme.TEXT_PRIMARY, false);
        addTotalLine(totals, "Discount", discountVal, Theme.SUCCESS, false);
        addTotalLine(totals, "Sales Tax (8%)", taxVal, Theme.TEXT_SECONDARY, false);
        addTotalLine(totals, "Total", totalVal, Theme.PRIMARY_DARK, true);
        bottom.add(totals);
        bottom.add(Box.createVerticalStrut(12));

        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        checkoutBtn.setPreferredSize(new Dimension(320, 44));
        checkoutBtn.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 14));
        checkoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkoutBtn.addActionListener(e -> openCheckoutDialog());
        bottom.add(checkoutBtn);

        cartCard.add(bottom, BorderLayout.SOUTH);
        return cartCard;
    }

    private void addTotalLine(JPanel grid, String title, JLabel valLabel, Color valColor, boolean isGrand) {
        JLabel t = new JLabel(title);
        t.setFont(isGrand ? Theme.FONT_SUBTITLE : Theme.FONT_BODY);
        t.setForeground(isGrand ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY);
        valLabel.setHorizontalAlignment(JLabel.RIGHT);
        valLabel.setFont(isGrand ? Theme.FONT_SUBTITLE : Theme.FONT_BODY_BOLD);
        valLabel.setForeground(valColor);
        grid.add(t);
        grid.add(valLabel);
    }

    private JPanel buildOrdersView() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Order History");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        ModernButton receiptBtn = new ModernButton("View Selected Receipt", ModernButton.Variant.PRIMARY);
        receiptBtn.addActionListener(e -> viewSelectedReceipt());

        top.add(title, BorderLayout.WEST);
        top.add(receiptBtn, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        TableStyler.styleTable(ordersTable);
        ordersTable.getColumnModel().getColumn(6).setCellRenderer(TableStyler.statusCellRenderer());

        RoundedPanel tableWrap = new RoundedPanel(new BorderLayout(), 14, Color.WHITE, Theme.BORDER);
        tableWrap.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(null);
        tableWrap.add(scroll, BorderLayout.CENTER);
        panel.add(tableWrap, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Loads the portal for a signed-in Normal User and refreshes all live data.
     */
    public void loadForUser(User user) {
        this.currentUser = user;
        this.selectedCategory = "All";
        this.searchField.setText("");
        this.promoCodeField.setText("");
        this.promoStatusLabel.setText(" ");
        this.cartService.clear();
        userGreetingLabel.setText("Welcome, " + user.getFullName());
        switchView(VIEW_SHOP);
        refreshAll();
    }

    public void switchView(String viewName) {
        contentCards.show(contentHost, viewName);
        boolean isShop = VIEW_SHOP.equals(viewName);
        shopTabBtn.setVariant(isShop ? ModernButton.Variant.PRIMARY : ModernButton.Variant.SECONDARY);
        ordersTabBtn.setVariant(isShop ? ModernButton.Variant.SECONDARY : ModernButton.Variant.PRIMARY);
        if (!isShop) {
            refreshOrdersTable();
        }
    }

    public void refreshAll() {
        refreshPromoBanner();
        refreshCategoryBar();
        refreshProductGrid();
        refreshCartPanel();
        refreshOrdersTable();
    }

    private void refreshPromoBanner() {
        promoBannerPanel.removeAll();
        List<Promotion> active = promotionService.getActivePromotions();
        if (active.isEmpty()) {
            JLabel lbl = new JLabel("Browse our latest inventory — free pickup on all orders.");
            lbl.setFont(Theme.FONT_SMALL_BOLD);
            lbl.setForeground(Theme.PRIMARY_DARK);
            promoBannerPanel.add(lbl);
        } else {
            JLabel lbl = new JLabel("Active Promotions (Click to Apply):");
            lbl.setFont(Theme.FONT_SMALL_BOLD);
            lbl.setForeground(Theme.PRIMARY_DARK);
            promoBannerPanel.add(lbl);
            for (Promotion p : active) {
                ModernButton chip = new ModernButton(p.getCode() + " • " + p.getFormattedValue(),
                        ModernButton.Variant.SECONDARY);
                chip.setFont(Theme.FONT_BADGE);
                chip.setRadius(14);
                chip.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                chip.setToolTipText(p.getDescription());
                chip.addActionListener(e -> {
                    promoCodeField.setText(p.getCode());
                    applyPromo(p.getCode());
                });
                promoBannerPanel.add(chip);
            }
        }
        promoBannerPanel.revalidate();
        promoBannerPanel.repaint();
    }

    private void refreshCategoryBar() {
        categoryBar.removeAll();
        for (String cat : productService.getCategoriesWithAll()) {
            boolean active = cat.equalsIgnoreCase(selectedCategory);
            ModernButton btn = new ModernButton(cat,
                    active ? ModernButton.Variant.PRIMARY : ModernButton.Variant.SECONDARY);
            btn.setFont(Theme.FONT_SMALL_BOLD);
            btn.setRadius(16);
            btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
            btn.addActionListener(e -> {
                selectedCategory = cat;
                refreshCategoryBar();
                refreshProductGrid();
            });
            categoryBar.add(btn);
        }
        categoryBar.revalidate();
        categoryBar.repaint();
    }

    private void refreshProductGrid() {
        productGrid.removeAll();
        String sortBy = (String) sortCombo.getSelectedItem();
        List<Product> products = productService.filterProducts(
                searchField.getText(), selectedCategory, "All", true, sortBy);

        if (products.isEmpty()) {
            productGrid.setLayout(new BorderLayout());
            JLabel empty = new JLabel("No products match your search criteria.", JLabel.CENTER);
            empty.setFont(Theme.FONT_SUBTITLE);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(48, 0, 48, 0));
            productGrid.add(empty, BorderLayout.CENTER);
        } else {
            productGrid.setLayout(new GridLayout(0, 3, 14, 14));
            for (Product product : products) {
                productGrid.add(createProductCard(product));
            }
        }
        productGrid.revalidate();
        productGrid.repaint();
    }

    private JPanel createProductCard(Product product) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), 14, Color.WHITE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setPreferredSize(new Dimension(235, 206));

        // Top row: Category Icon + Stock Badge
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        Color catColor = Theme.categoryColor(product.getCategory());
        JPanel iconAndCat = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        iconAndCat.setOpaque(false);
        iconAndCat.add(new JLabel(IconFactory.categoryGlyph(product.getCategory(), 36, catColor)));
        JPanel meta = new JPanel();
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setOpaque(false);
        JLabel catLbl = new JLabel(product.getCategory().toUpperCase());
        catLbl.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 10));
        catLbl.setForeground(catColor);
        JLabel skuLbl = new JLabel(product.getSku());
        skuLbl.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        skuLbl.setForeground(Theme.TEXT_MUTED);
        meta.add(catLbl);
        meta.add(skuLbl);
        iconAndCat.add(meta);

        BadgeLabel stockBadge;
        if (product.isOutOfStock()) {
            stockBadge = new BadgeLabel("Out of Stock", Theme.DANGER, Theme.DANGER_SOFT);
        } else if (product.isLowStock()) {
            stockBadge = new BadgeLabel("Only " + product.getStockQuantity() + " left", Theme.WARNING, Theme.WARNING_SOFT);
        } else {
            stockBadge = new BadgeLabel("In Stock (" + product.getStockQuantity() + ")", Theme.SUCCESS, Theme.SUCCESS_SOFT);
        }
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        badgeWrap.setOpaque(false);
        badgeWrap.add(stockBadge);

        topRow.add(iconAndCat, BorderLayout.WEST);
        topRow.add(badgeWrap, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        // Center: Name & description
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel nameLbl = new JLabel(product.getName());
        nameLbl.setFont(Theme.FONT_SUBTITLE);
        nameLbl.setForeground(Theme.TEXT_PRIMARY);
        JLabel descLbl = new JLabel("<html><body style='width:190px'>" + product.getDescription() + "</body></html>");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.TEXT_MUTED);
        info.add(nameLbl);
        info.add(Box.createVerticalStrut(4));
        info.add(descLbl);
        card.add(info, BorderLayout.CENTER);

        // Bottom: Price + Add to Cart button
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        JLabel priceLbl = new JLabel(CurrencyUtil.formatMoney(product.getPrice()));
        priceLbl.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 17));
        priceLbl.setForeground(Theme.TEXT_PRIMARY);

        ModernButton addBtn = new ModernButton(
                product.isOutOfStock() ? "Sold Out" : "+ Add",
                product.isOutOfStock() ? ModernButton.Variant.SECONDARY : ModernButton.Variant.PRIMARY);
        addBtn.setEnabled(!product.isOutOfStock());
        addBtn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        addBtn.addActionListener(e -> addToCart(product));

        footer.add(priceLbl, BorderLayout.WEST);
        footer.add(addBtn, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    public void addToCart(Product product) {
        try {
            cartService.addItem(product, 1);
            refreshCartPanel();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock Limit", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void applyPromo(String code) {
        try {
            Promotion promo = cartService.applyPromoCode(code);
            promoStatusLabel.setForeground(Theme.SUCCESS);
            promoStatusLabel.setText("Applied: " + promo.getCode() + " (" + promo.getFormattedValue() + ")");
            refreshCartPanel();
        } catch (IllegalArgumentException ex) {
            promoStatusLabel.setForeground(Theme.DANGER);
            promoStatusLabel.setText(ex.getMessage());
            refreshCartPanel();
        }
    }

    private void refreshCartPanel() {
        cartItemsContainer.removeAll();
        int count = cartService.getTotalItemCount();
        cartCountBadge.setText(count + (count == 1 ? " item" : " items"));

        if (cartService.isEmpty()) {
            JPanel emptyWrap = new JPanel(new BorderLayout());
            emptyWrap.setOpaque(false);
            emptyWrap.setBorder(BorderFactory.createEmptyBorder(48, 12, 48, 12));
            JLabel emptyLbl = new JLabel("<html><center><b>Your cart is empty</b><br><span style='color:#64748B'>Click '+ Add' on any product to start shopping.</span></center></html>", JLabel.CENTER);
            emptyLbl.setFont(Theme.FONT_BODY);
            emptyWrap.add(emptyLbl, BorderLayout.CENTER);
            cartItemsContainer.add(emptyWrap);
        } else {
            for (CartItem item : cartService.getItems()) {
                cartItemsContainer.add(createCartRow(item));
            }
            cartItemsContainer.add(Box.createVerticalGlue());
        }

        if (cartService.getAppliedPromotion() == null && promoStatusLabel.getForeground().equals(Theme.SUCCESS)) {
            promoStatusLabel.setText(" ");
        }

        subtotalVal.setText(CurrencyUtil.formatMoney(cartService.getSubtotal()));
        discountVal.setText("-" + CurrencyUtil.formatMoney(cartService.getDiscountAmount()));
        taxVal.setText(CurrencyUtil.formatMoney(cartService.getTaxAmount()));
        totalVal.setText(CurrencyUtil.formatMoney(cartService.getGrandTotal()));
        checkoutBtn.setEnabled(!cartService.isEmpty());

        cartItemsContainer.revalidate();
        cartItemsContainer.repaint();
    }

    private JPanel createCartRow(CartItem item) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BG_CANVAS),
                BorderFactory.createEmptyBorder(10, 4, 10, 4)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel name = new JLabel(item.getProduct().getName());
        name.setFont(Theme.FONT_BODY_BOLD);
        name.setForeground(Theme.TEXT_PRIMARY);
        JLabel unit = new JLabel(CurrencyUtil.formatMoney(item.getProduct().getPrice()) + " each");
        unit.setFont(Theme.FONT_SMALL);
        unit.setForeground(Theme.TEXT_MUTED);
        left.add(name);
        left.add(unit);

        // Quantity stepper + line total
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        controls.setOpaque(false);

        ModernButton minus = new ModernButton("-", ModernButton.Variant.SECONDARY);
        minus.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        minus.addActionListener(e -> {
            cartService.updateQuantity(item.getProduct().getId(), item.getQuantity() - 1);
            refreshCartPanel();
        });

        JLabel qtyLbl = new JLabel(String.valueOf(item.getQuantity()), JLabel.CENTER);
        qtyLbl.setPreferredSize(new Dimension(24, 24));
        qtyLbl.setFont(Theme.FONT_BODY_BOLD);

        ModernButton plus = new ModernButton("+", ModernButton.Variant.SECONDARY);
        plus.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        plus.addActionListener(e -> {
            try {
                cartService.updateQuantity(item.getProduct().getId(), item.getQuantity() + 1);
                refreshCartPanel();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock Limit", JOptionPane.WARNING_MESSAGE);
            }
        });

        JLabel lineTotal = new JLabel(CurrencyUtil.formatMoney(item.getLineTotal()), JLabel.RIGHT);
        lineTotal.setPreferredSize(new Dimension(64, 24));
        lineTotal.setFont(Theme.FONT_BODY_BOLD);
        lineTotal.setForeground(Theme.TEXT_PRIMARY);

        ModernButton del = new ModernButton("x", ModernButton.Variant.GHOST);
        del.setForeground(Theme.DANGER);
        del.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        del.addActionListener(e -> {
            cartService.removeItem(item.getProduct().getId());
            refreshCartPanel();
        });

        controls.add(minus);
        controls.add(qtyLbl);
        controls.add(plus);
        controls.add(lineTotal);
        controls.add(del);

        row.add(left, BorderLayout.CENTER);
        row.add(controls, BorderLayout.SOUTH);
        return row;
    }

    private void openCheckoutDialog() {
        if (cartService.isEmpty()) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        CheckoutDialog dialog = new CheckoutDialog(owner, currentUser, cartService, orderService);
        dialog.setVisible(true);
        Order order = dialog.getCompletedOrder();
        if (order != null) {
            promoCodeField.setText("");
            promoStatusLabel.setText(" ");
            refreshAll();
            ReceiptDialog receipt = new ReceiptDialog(owner, order);
            receipt.setVisible(true);
        }
    }

    private void refreshOrdersTable() {
        ordersTableModel.setRowCount(0);
        if (currentUser == null) {
            return;
        }
        displayedOrders = orderService.getOrdersForUser(currentUser.getId());
        for (Order o : displayedOrders) {
            ordersTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    CurrencyUtil.formatDateTime(o.getCreatedAt()),
                    o.getTotalItemCount() + " item(s)",
                    o.getPromoCodeApplied().isBlank() ? "-" : o.getPromoCodeApplied(),
                    o.getPaymentMethod(),
                    CurrencyUtil.formatMoney(o.getTotalAmount()),
                    o.getStatus().getDisplayName()
            });
        }
    }

    private void viewSelectedReceipt() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= displayedOrders.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order to view its receipt.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        ReceiptDialog dialog = new ReceiptDialog(owner, displayedOrders.get(row));
        dialog.setVisible(true);
    }
}
