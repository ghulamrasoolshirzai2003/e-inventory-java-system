package com.einventory.ui;

import com.einventory.model.Order;
import com.einventory.model.OrderStatus;
import com.einventory.model.Product;
import com.einventory.model.Promotion;
import com.einventory.model.Role;
import com.einventory.model.User;
import com.einventory.repository.DataStore;
import com.einventory.service.AuthService;
import com.einventory.service.OrderService;
import com.einventory.service.ProductService;
import com.einventory.service.PromotionService;
import com.einventory.ui.components.BadgeLabel;
import com.einventory.ui.components.CategoryChartPanel;
import com.einventory.ui.components.IconFactory;
import com.einventory.ui.components.ModernButton;
import com.einventory.ui.components.RoundedPanel;
import com.einventory.ui.components.TableStyler;
import com.einventory.util.CurrencyUtil;
import com.einventory.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Administrator Management Suite with dark navigation sidebar and modular management views:
 * - Dashboard Overview (KPIs, Revenue by Category Chart, Low-Stock Alerts, Recent Orders)
 * - Inventory & Items (Add, Edit, Increase Inventory / Restock, Remove, Filter & Search)
 * - Promotions (Create, Edit, Activate/Deactivate, Delete coupon campaigns)
 * - Orders Management (Inspect receipts, update fulfillment status)
 * - User Management (Create accounts, switch roles, toggle status, reset passwords)
 */
public class AdminDashboardPanel extends JPanel {
    public static final String TAB_DASHBOARD = "DASHBOARD";
    public static final String TAB_INVENTORY = "INVENTORY";
    public static final String TAB_PROMOTIONS = "PROMOTIONS";
    public static final String TAB_ORDERS = "ORDERS";
    public static final String TAB_USERS = "USERS";

    private final DataStore store;
    private final AuthService authService;
    private final ProductService productService;
    private final PromotionService promotionService;
    private final OrderService orderService;
    private final Runnable onLogout;

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final CardLayout pageCards = new CardLayout();
    private final JPanel pageHost = new JPanel(pageCards);
    private final JLabel pageTitleLabel = new JLabel("Dashboard Overview");
    private final JLabel breadcrumbLabel = new JLabel("Home / Dashboard");
    private final JLabel adminNameLabel = new JLabel();

    // Dashboard KPI Labels & Chart
    private final JLabel kpiRevenueVal = new JLabel("$0.00");
    private final JLabel kpiOrdersVal = new JLabel("0");
    private final JLabel kpiProductsVal = new JLabel("0");
    private final JLabel kpiLowStockVal = new JLabel("0");
    private final JLabel kpiPromosVal = new JLabel("0");
    private final CategoryChartPanel categoryChart = new CategoryChartPanel();
    private final DefaultTableModel lowStockModel = nonEditableModel(
            "SKU", "Product", "Category", "Stock", "Status");
    private final JTable lowStockTable = new JTable(lowStockModel);
    private List<Product> lowStockProducts = List.of();

    // Inventory Tab
    private final JTextField invSearchField = new JTextField();
    private final JComboBox<String> invCategoryFilter = new JComboBox<>();
    private final JComboBox<String> invStatusFilter = new JComboBox<>(
            new String[]{"All", "In Stock", "Low Stock", "Out of Stock", "Disabled"});
    private final DefaultTableModel invTableModel = nonEditableModel(
            "SKU", "Product Name", "Category", "Unit Price", "Stock", "Alert At", "Status");
    private final JTable invTable = new JTable(invTableModel);
    private List<Product> filteredProducts = List.of();

    // Promotions Tab
    private final DefaultTableModel promoTableModel = nonEditableModel(
            "Code", "Title", "Discount", "Category", "Min Order", "Valid Window", "Uses", "Status");
    private final JTable promoTable = new JTable(promoTableModel);
    private List<Promotion> displayedPromotions = List.of();

    // Orders Tab
    private final DefaultTableModel ordersTableModel = nonEditableModel(
            "Order ID", "Date", "Customer", "Items", "Promo", "Payment", "Total", "Status");
    private final JTable ordersTable = new JTable(ordersTableModel);
    private List<Order> displayedOrders = List.of();

    // Users Tab
    private final DefaultTableModel usersTableModel = nonEditableModel(
            "User ID", "Full Name", "Username", "Email", "Role", "Status", "Created");
    private final JTable usersTable = new JTable(usersTableModel);
    private List<User> displayedUsers = List.of();

    public AdminDashboardPanel(DataStore store, AuthService authService, ProductService productService,
                               PromotionService promotionService, OrderService orderService, Runnable onLogout) {
        this.store = store;
        this.authService = authService;
        this.productService = productService;
        this.promotionService = promotionService;
        this.orderService = orderService;
        this.onLogout = onLogout;
        initUi();
    }

    private void initUi() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_CANVAS);

        add(buildSidebar(), BorderLayout.WEST);

        JPanel rightColumn = new JPanel(new BorderLayout());
        rightColumn.setBackground(Theme.BG_CANVAS);
        rightColumn.add(buildTopBar(), BorderLayout.NORTH);

        pageHost.setOpaque(false);
        pageHost.add(buildDashboardTab(), TAB_DASHBOARD);
        pageHost.add(buildInventoryTab(), TAB_INVENTORY);
        pageHost.add(buildPromotionsTab(), TAB_PROMOTIONS);
        pageHost.add(buildOrdersTab(), TAB_ORDERS);
        pageHost.add(buildUsersTab(), TAB_USERS);

        rightColumn.add(pageHost, BorderLayout.CENTER);
        add(rightColumn, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        // Top brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        brand.setOpaque(false);
        JLabel logo = new JLabel(IconFactory.logoMark(32));
        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        JLabel name = new JLabel("E-Inventory");
        name.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 17));
        name.setForeground(Color.WHITE);
        JLabel roleTag = new JLabel("Admin Management Suite");
        roleTag.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        roleTag.setForeground(Theme.SIDEBAR_MUTED);
        brandText.add(name);
        brandText.add(roleTag);
        brand.add(logo);
        brand.add(brandText);

        sidebar.add(brand, BorderLayout.NORTH);

        // Navigation links
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JLabel navHeading = new JLabel("NAVIGATION");
        navHeading.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 10));
        navHeading.setForeground(Theme.SIDEBAR_MUTED);
        navHeading.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        navHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        navList.add(navHeading);

        addNavButton(navList, TAB_DASHBOARD, "Dashboard Overview");
        addNavButton(navList, TAB_INVENTORY, "Inventory & Items");
        addNavButton(navList, TAB_PROMOTIONS, "Promotions & Coupons");
        addNavButton(navList, TAB_ORDERS, "Orders & Sales");
        addNavButton(navList, TAB_USERS, "Users & Roles");

        sidebar.add(navList, BorderLayout.CENTER);

        // Bottom actions
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);

        ModernButton resetBtn = new ModernButton("Reset Demo Data", ModernButton.Variant.SECONDARY);
        resetBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        resetBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetBtn.addActionListener(e -> confirmResetDemoData());

        ModernButton signOutBtn = new ModernButton("Sign Out", ModernButton.Variant.DANGER);
        signOutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        signOutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signOutBtn.addActionListener(e -> onLogout.run());

        footer.add(resetBtn);
        footer.add(Box.createVerticalStrut(8));
        footer.add(signOutBtn);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel container, String tabKey, String label) {
        JButton btn = new JButton(label, IconFactory.navDot(Theme.SIDEBAR_MUTED));
        btn.setIconTextGap(10);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.SIDEBAR_TEXT);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> switchTab(tabKey));

        navButtons.put(tabKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)
        ));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        pageTitleLabel.setFont(Theme.FONT_TITLE);
        pageTitleLabel.setForeground(Theme.TEXT_PRIMARY);
        pageTitleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        breadcrumbLabel.setFont(Theme.FONT_SMALL);
        breadcrumbLabel.setForeground(Theme.TEXT_MUTED);
        breadcrumbLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        left.add(pageTitleLabel);
        left.add(breadcrumbLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        adminNameLabel.setFont(Theme.FONT_BODY_BOLD);
        adminNameLabel.setForeground(Theme.TEXT_PRIMARY);
        BadgeLabel adminBadge = new BadgeLabel("ADMINISTRATOR", Theme.PURPLE, Theme.PURPLE_SOFT);
        right.add(adminNameLabel);
        right.add(adminBadge);

        top.add(left, BorderLayout.CENTER);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    // ======================== TAB 1: DASHBOARD ========================

    private JPanel buildDashboardTab() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));

        // KPI Row
        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createKpiCard("Total Revenue", kpiRevenueVal, Theme.SUCCESS));
        kpiGrid.add(createKpiCard("Completed Orders", kpiOrdersVal, Theme.PRIMARY));
        kpiGrid.add(createKpiCard("Catalog Products", kpiProductsVal, Theme.ACCENT));
        kpiGrid.add(createKpiCard("Low / Out of Stock", kpiLowStockVal, Theme.WARNING));
        kpiGrid.add(createKpiCard("Active Promotions", kpiPromosVal, Theme.PURPLE));
        root.add(kpiGrid, BorderLayout.NORTH);

        // Middle Split: Revenue Chart + Low Stock Alerts Table
        JPanel middle = new JPanel(new GridLayout(1, 2, 16, 0));
        middle.setOpaque(false);

        RoundedPanel chartCard = new RoundedPanel(new BorderLayout(0, 10), 14, Color.WHITE, Theme.BORDER);
        chartCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel chartTitle = new JLabel("Sales Revenue by Category");
        chartTitle.setFont(Theme.FONT_SUBTITLE);
        chartTitle.setForeground(Theme.TEXT_PRIMARY);
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(categoryChart, BorderLayout.CENTER);

        RoundedPanel alertCard = new RoundedPanel(new BorderLayout(0, 10), 14, Color.WHITE, Theme.BORDER);
        alertCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel alertHeader = new JPanel(new BorderLayout());
        alertHeader.setOpaque(false);
        JLabel alertTitle = new JLabel("Low Stock Alerts (Action Required)");
        alertTitle.setFont(Theme.FONT_SUBTITLE);
        alertTitle.setForeground(Theme.TEXT_PRIMARY);
        ModernButton quickRestockBtn = new ModernButton("+ Restock Selected", ModernButton.Variant.SUCCESS);
        quickRestockBtn.setFont(Theme.FONT_SMALL_BOLD);
        quickRestockBtn.addActionListener(e -> restockSelectedLowStock());
        alertHeader.add(alertTitle, BorderLayout.WEST);
        alertHeader.add(quickRestockBtn, BorderLayout.EAST);

        TableStyler.styleTable(lowStockTable);
        lowStockTable.getColumnModel().getColumn(0).setPreferredWidth(75);
        lowStockTable.getColumnModel().getColumn(1).setPreferredWidth(155);
        lowStockTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        lowStockTable.getColumnModel().getColumn(3).setPreferredWidth(52);
        lowStockTable.getColumnModel().getColumn(4).setPreferredWidth(95);
        lowStockTable.getColumnModel().getColumn(4).setCellRenderer(TableStyler.statusCellRenderer());
        JScrollPane alertScroll = new JScrollPane(lowStockTable);
        alertScroll.setBorder(null);

        alertCard.add(alertHeader, BorderLayout.NORTH);
        alertCard.add(alertScroll, BorderLayout.CENTER);

        middle.add(chartCard);
        middle.add(alertCard);
        root.add(middle, BorderLayout.CENTER);

        // Quick Actions Banner
        RoundedPanel quickBar = new RoundedPanel(new BorderLayout(), 14, Color.WHITE, Theme.BORDER);
        quickBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel quickLbl = new JLabel("Quick Admin Actions");
        quickLbl.setFont(Theme.FONT_SUBTITLE);
        quickLbl.setForeground(Theme.TEXT_PRIMARY);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quickBtns.setOpaque(false);
        ModernButton addItemQuick = new ModernButton("+ Add New Product", ModernButton.Variant.PRIMARY);
        addItemQuick.addActionListener(e -> openProductDialog(null));
        ModernButton newPromoQuick = new ModernButton("+ Create Promotion", ModernButton.Variant.SUCCESS);
        newPromoQuick.addActionListener(e -> openPromotionDialog(null));
        ModernButton goInvQuick = new ModernButton("Manage Inventory", ModernButton.Variant.SECONDARY);
        goInvQuick.addActionListener(e -> switchTab(TAB_INVENTORY));

        quickBtns.add(addItemQuick);
        quickBtns.add(newPromoQuick);
        quickBtns.add(goInvQuick);

        quickBar.add(quickLbl, BorderLayout.WEST);
        quickBar.add(quickBtns, BorderLayout.EAST);
        root.add(quickBar, BorderLayout.SOUTH);

        return root;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 6), 14, Color.WHITE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_SMALL_BOLD);
        titleLbl.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 24));
        valueLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ======================== TAB 2: INVENTORY ========================

    private JPanel buildInventoryTab() {
        JPanel root = new JPanel(new BorderLayout(16, 14));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(16, 22, 20, 22));

        // Top action bar
        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);

        JLabel subtitle = new JLabel("Add items, edit prices, increase inventory stock, or remove discontinued products.");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        ModernButton addBtn = new ModernButton("+ Add Item", ModernButton.Variant.PRIMARY);
        addBtn.addActionListener(e -> openProductDialog(null));

        ModernButton restockBtn = new ModernButton("+ Increase Stock", ModernButton.Variant.SUCCESS);
        restockBtn.addActionListener(e -> restockSelectedInventoryItem());

        ModernButton editBtn = new ModernButton("Edit Item", ModernButton.Variant.SECONDARY);
        editBtn.addActionListener(e -> editSelectedInventoryItem());

        ModernButton removeBtn = new ModernButton("Remove Item", ModernButton.Variant.DANGER);
        removeBtn.addActionListener(e -> removeSelectedInventoryItem());

        btns.add(addBtn);
        btns.add(restockBtn);
        btns.add(editBtn);
        btns.add(removeBtn);

        actionBar.add(subtitle, BorderLayout.WEST);
        actionBar.add(btns, BorderLayout.EAST);
        root.add(actionBar, BorderLayout.NORTH);

        // Main table card
        TableStyler.styleTable(invTable);
        invTable.getColumnModel().getColumn(6).setCellRenderer(TableStyler.statusCellRenderer());
        invTable.getColumnModel().getColumn(0).setPreferredWidth(78);
        invTable.getColumnModel().getColumn(1).setPreferredWidth(195);
        invTable.getColumnModel().getColumn(2).setPreferredWidth(105);
        invTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        invTable.getColumnModel().getColumn(4).setPreferredWidth(58);
        invTable.getColumnModel().getColumn(5).setPreferredWidth(64);
        invTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 14, Color.WHITE, Theme.BORDER);
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(invTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);
        root.add(tableCard, BorderLayout.CENTER);

        // Right Filter Panel (inspired by the PDF Admin POS reference!)
        RoundedPanel filterCard = new RoundedPanel(new BorderLayout(0, 12), 14, Color.WHITE, Theme.BORDER);
        filterCard.setPreferredSize(new Dimension(245, 0));
        filterCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel filterHeading = new JLabel("Filters");
        filterHeading.setFont(Theme.FONT_SUBTITLE);
        filterHeading.setForeground(Theme.TEXT_PRIMARY);
        filterCard.add(filterHeading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);

        TableStyler.styleTextField(invSearchField);
        invSearchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        invSearchField.setAlignmentX(Component.LEFT_ALIGNMENT);
        invSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshInventoryTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshInventoryTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshInventoryTable(); }
        });

        invCategoryFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        invCategoryFilter.setAlignmentX(Component.LEFT_ALIGNMENT);
        invCategoryFilter.addActionListener(e -> refreshInventoryTable());

        invStatusFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        invStatusFilter.setAlignmentX(Component.LEFT_ALIGNMENT);
        invStatusFilter.addActionListener(e -> refreshInventoryTable());

        fields.add(filterLabel("Search Name or SKU"));
        fields.add(Box.createVerticalStrut(5));
        fields.add(invSearchField);
        fields.add(Box.createVerticalStrut(14));
        fields.add(filterLabel("Category"));
        fields.add(Box.createVerticalStrut(5));
        fields.add(invCategoryFilter);
        fields.add(Box.createVerticalStrut(14));
        fields.add(filterLabel("Stock Status"));
        fields.add(Box.createVerticalStrut(5));
        fields.add(invStatusFilter);
        fields.add(Box.createVerticalStrut(18));

        ModernButton resetFilterBtn = new ModernButton("Reset Filters", ModernButton.Variant.SECONDARY);
        resetFilterBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        resetFilterBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetFilterBtn.addActionListener(e -> {
            invSearchField.setText("");
            invCategoryFilter.setSelectedIndex(0);
            invStatusFilter.setSelectedIndex(0);
            refreshInventoryTable();
        });
        fields.add(resetFilterBtn);

        filterCard.add(fields, BorderLayout.CENTER);
        root.add(filterCard, BorderLayout.EAST);
        return root;
    }

    private JLabel filterLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ======================== TAB 3: PROMOTIONS ========================

    private JPanel buildPromotionsTab() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(16, 22, 20, 22));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel sub = new JLabel("Create percentage or flat-dollar promo codes redeemable at checkout.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        ModernButton createBtn = new ModernButton("+ Create Promotion", ModernButton.Variant.PRIMARY);
        createBtn.addActionListener(e -> openPromotionDialog(null));

        ModernButton editBtn = new ModernButton("Edit", ModernButton.Variant.SECONDARY);
        editBtn.addActionListener(e -> editSelectedPromotion());

        ModernButton toggleBtn = new ModernButton("Toggle Active", ModernButton.Variant.WARNING);
        toggleBtn.addActionListener(e -> toggleSelectedPromotion());

        ModernButton deleteBtn = new ModernButton("Delete", ModernButton.Variant.DANGER);
        deleteBtn.addActionListener(e -> deleteSelectedPromotion());

        btns.add(createBtn);
        btns.add(editBtn);
        btns.add(toggleBtn);
        btns.add(deleteBtn);

        bar.add(sub, BorderLayout.WEST);
        bar.add(btns, BorderLayout.EAST);
        root.add(bar, BorderLayout.NORTH);

        TableStyler.styleTable(promoTable);
        promoTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        promoTable.getColumnModel().getColumn(1).setPreferredWidth(185);
        promoTable.getColumnModel().getColumn(2).setPreferredWidth(92);
        promoTable.getColumnModel().getColumn(3).setPreferredWidth(92);
        promoTable.getColumnModel().getColumn(4).setPreferredWidth(82);
        promoTable.getColumnModel().getColumn(5).setPreferredWidth(180);
        promoTable.getColumnModel().getColumn(6).setPreferredWidth(52);
        promoTable.getColumnModel().getColumn(7).setPreferredWidth(85);
        promoTable.getColumnModel().getColumn(7).setCellRenderer(TableStyler.statusCellRenderer());

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 14, Color.WHITE, Theme.BORDER);
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(promoTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);
        root.add(tableCard, BorderLayout.CENTER);
        return root;
    }

    // ======================== TAB 4: ORDERS ========================

    private JPanel buildOrdersTab() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(16, 22, 20, 22));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel sub = new JLabel("Monitor all customer checkouts, inspect receipts, and update fulfillment status.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        ModernButton viewReceiptBtn = new ModernButton("Inspect Receipt", ModernButton.Variant.PRIMARY);
        viewReceiptBtn.addActionListener(e -> inspectSelectedOrder());

        ModernButton updateStatusBtn = new ModernButton("Update Status", ModernButton.Variant.SECONDARY);
        updateStatusBtn.addActionListener(e -> updateSelectedOrderStatus());

        btns.add(viewReceiptBtn);
        btns.add(updateStatusBtn);

        bar.add(sub, BorderLayout.WEST);
        bar.add(btns, BorderLayout.EAST);
        root.add(bar, BorderLayout.NORTH);

        TableStyler.styleTable(ordersTable);
        ordersTable.getColumnModel().getColumn(7).setCellRenderer(TableStyler.statusCellRenderer());

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 14, Color.WHITE, Theme.BORDER);
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);
        root.add(tableCard, BorderLayout.CENTER);
        return root;
    }

    // ======================== TAB 5: USERS ========================

    private JPanel buildUsersTab() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(16, 22, 20, 22));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel sub = new JLabel("Manage registered accounts, assign roles, reset passwords, or deactivate access.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        ModernButton addUserBtn = new ModernButton("+ Add User", ModernButton.Variant.PRIMARY);
        addUserBtn.addActionListener(e -> openAddUserDialog());

        ModernButton roleBtn = new ModernButton("Toggle Role", ModernButton.Variant.SECONDARY);
        roleBtn.addActionListener(e -> toggleSelectedUserRole());

        ModernButton statusBtn = new ModernButton("Toggle Active", ModernButton.Variant.WARNING);
        statusBtn.addActionListener(e -> toggleSelectedUserStatus());

        ModernButton resetPassBtn = new ModernButton("Reset Password", ModernButton.Variant.SECONDARY);
        resetPassBtn.addActionListener(e -> resetSelectedUserPassword());

        btns.add(addUserBtn);
        btns.add(roleBtn);
        btns.add(statusBtn);
        btns.add(resetPassBtn);

        bar.add(sub, BorderLayout.WEST);
        bar.add(btns, BorderLayout.EAST);
        root.add(bar, BorderLayout.NORTH);

        TableStyler.styleTable(usersTable);
        usersTable.getColumnModel().getColumn(5).setCellRenderer(TableStyler.statusCellRenderer());

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 14, Color.WHITE, Theme.BORDER);
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(usersTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);
        root.add(tableCard, BorderLayout.CENTER);
        return root;
    }

    // ======================== STATE & NAVIGATION ========================

    public void loadForAdmin(User admin) {
        adminNameLabel.setText(admin.getFullName());
        refreshAll();
        switchTab(TAB_DASHBOARD);
    }

    public void switchTab(String tabKey) {
        pageCards.show(pageHost, tabKey);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(tabKey);
            JButton btn = entry.getValue();
            btn.setBackground(active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_BG);
            btn.setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            btn.setIcon(IconFactory.navDot(active ? Color.WHITE : Theme.SIDEBAR_MUTED));
        }

        switch (tabKey) {
            case TAB_DASHBOARD -> {
                pageTitleLabel.setText("Dashboard Overview");
                breadcrumbLabel.setText("Home / Dashboard");
            }
            case TAB_INVENTORY -> {
                pageTitleLabel.setText("Inventory & Product Management");
                breadcrumbLabel.setText("Home / Management / Inventory");
            }
            case TAB_PROMOTIONS -> {
                pageTitleLabel.setText("Promotions & Discount Campaigns");
                breadcrumbLabel.setText("Home / Management / Promotions");
            }
            case TAB_ORDERS -> {
                pageTitleLabel.setText("Customer Orders & Fulfillment");
                breadcrumbLabel.setText("Home / Sales / Orders");
            }
            case TAB_USERS -> {
                pageTitleLabel.setText("User Accounts & Role Access");
                breadcrumbLabel.setText("Home / Security / Users");
            }
            default -> { }
        }
        refreshAll();
        revalidate();
        repaint();
    }

    public void refreshAll() {
        refreshDashboard();
        refreshCategoryFilterDropdown();
        refreshInventoryTable();
        refreshPromotionsTable();
        refreshOrdersTable();
        refreshUsersTable();
    }

    private void refreshDashboard() {
        kpiRevenueVal.setText(CurrencyUtil.formatMoney(orderService.getTotalRevenue()));
        kpiOrdersVal.setText(String.valueOf(orderService.getAllOrdersNewestFirst().size()));
        kpiProductsVal.setText(String.valueOf(productService.getAllProducts().size()));
        lowStockProducts = productService.getLowOrOutOfStockProducts();
        kpiLowStockVal.setText(String.valueOf(lowStockProducts.size()));
        kpiPromosVal.setText(String.valueOf(promotionService.getActivePromotions().size()));

        categoryChart.setData(orderService.getRevenueByCategory());

        lowStockModel.setRowCount(0);
        for (Product p : lowStockProducts) {
            lowStockModel.addRow(new Object[]{
                    p.getSku(), p.getName(), p.getCategory(), p.getStockQuantity(), p.getStockStatusLabel()
            });
        }
    }

    private void refreshCategoryFilterDropdown() {
        Object current = invCategoryFilter.getSelectedItem();
        invCategoryFilter.removeAllItems();
        for (String cat : productService.getCategoriesWithAll()) {
            invCategoryFilter.addItem(cat);
        }
        if (current != null) {
            invCategoryFilter.setSelectedItem(current);
        }
    }

    private void refreshInventoryTable() {
        String cat = invCategoryFilter.getSelectedItem() == null ? "All" : invCategoryFilter.getSelectedItem().toString();
        String status = invStatusFilter.getSelectedItem() == null ? "All" : invStatusFilter.getSelectedItem().toString();
        filteredProducts = productService.filterProducts(invSearchField.getText(), cat, status, false, "Name (A-Z)");

        invTableModel.setRowCount(0);
        for (Product p : filteredProducts) {
            invTableModel.addRow(new Object[]{
                    p.getSku(),
                    p.getName(),
                    p.getCategory(),
                    CurrencyUtil.formatMoney(p.getPrice()),
                    p.getStockQuantity(),
                    p.getLowStockThreshold(),
                    p.getStockStatusLabel()
            });
        }
    }

    private void refreshPromotionsTable() {
        displayedPromotions = promotionService.getAllPromotions();
        promoTableModel.setRowCount(0);
        for (Promotion p : displayedPromotions) {
            promoTableModel.addRow(new Object[]{
                    p.getCode(),
                    p.getTitle(),
                    p.getFormattedValue(),
                    p.getApplicableCategory(),
                    CurrencyUtil.formatMoney(p.getMinOrderAmount()),
                    CurrencyUtil.formatDate(p.getStartDate()) + " to " + CurrencyUtil.formatDate(p.getEndDate()),
                    p.getUsageCount(),
                    p.isCurrentlyValid() ? "Active" : (p.isActive() ? "Scheduled/Expired" : "Inactive")
            });
        }
    }

    private void refreshOrdersTable() {
        displayedOrders = orderService.getAllOrdersNewestFirst();
        ordersTableModel.setRowCount(0);
        for (Order o : displayedOrders) {
            ordersTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    CurrencyUtil.formatDateTime(o.getCreatedAt()),
                    o.getCustomerName(),
                    o.getTotalItemCount(),
                    o.getPromoCodeApplied().isBlank() ? "-" : o.getPromoCodeApplied(),
                    o.getPaymentMethod(),
                    CurrencyUtil.formatMoney(o.getTotalAmount()),
                    o.getStatus().getDisplayName()
            });
        }
    }

    private void refreshUsersTable() {
        displayedUsers = authService.getAllUsers();
        usersTableModel.setRowCount(0);
        for (User u : displayedUsers) {
            usersTableModel.addRow(new Object[]{
                    u.getId(),
                    u.getFullName(),
                    u.getUsername(),
                    u.getEmail(),
                    u.getRole().getDisplayName(),
                    u.isActive() ? "Active" : "Disabled",
                    CurrencyUtil.formatDateTime(u.getCreatedAt())
            });
        }
    }

    // ======================== ACTION HANDLERS ========================

    private Frame ownerFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private void openProductDialog(Product editing) {
        ProductFormDialog dialog = new ProductFormDialog(ownerFrame(), productService, editing);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshAll();
        }
    }

    private void restockSelectedLowStock() {
        int row = lowStockTable.getSelectedRow();
        if (row < 0 || row >= lowStockProducts.size()) {
            JOptionPane.showMessageDialog(this, "Select a low-stock product from the table first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        RestockDialog dialog = new RestockDialog(ownerFrame(), productService, lowStockProducts.get(row));
        dialog.setVisible(true);
        if (dialog.isUpdated()) {
            refreshAll();
        }
    }

    private void restockSelectedInventoryItem() {
        int row = invTable.getSelectedRow();
        if (row < 0 || row >= filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Select a product to increase its inventory.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        RestockDialog dialog = new RestockDialog(ownerFrame(), productService, filteredProducts.get(row));
        dialog.setVisible(true);
        if (dialog.isUpdated()) {
            refreshAll();
        }
    }

    private void editSelectedInventoryItem() {
        int row = invTable.getSelectedRow();
        if (row < 0 || row >= filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Select a product to edit.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        openProductDialog(filteredProducts.get(row));
    }

    private void removeSelectedInventoryItem() {
        int row = invTable.getSelectedRow();
        if (row < 0 || row >= filteredProducts.size()) {
            JOptionPane.showMessageDialog(this, "Select a product to remove.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Product p = filteredProducts.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Permanently remove \"" + p.getName() + "\" (" + p.getSku() + ") from the catalog?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            productService.removeProduct(p.getId());
            refreshAll();
        }
    }

    private void openPromotionDialog(Promotion editing) {
        PromotionFormDialog dialog = new PromotionFormDialog(ownerFrame(), promotionService, productService, editing);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshAll();
        }
    }

    private void editSelectedPromotion() {
        int row = promoTable.getSelectedRow();
        if (row < 0 || row >= displayedPromotions.size()) {
            JOptionPane.showMessageDialog(this, "Select a promotion to edit.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        openPromotionDialog(displayedPromotions.get(row));
    }

    private void toggleSelectedPromotion() {
        int row = promoTable.getSelectedRow();
        if (row < 0 || row >= displayedPromotions.size()) {
            JOptionPane.showMessageDialog(this, "Select a promotion to enable or disable.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        promotionService.toggleActive(displayedPromotions.get(row).getId());
        refreshAll();
        revalidate();
        repaint();
    }

    private void deleteSelectedPromotion() {
        int row = promoTable.getSelectedRow();
        if (row < 0 || row >= displayedPromotions.size()) {
            JOptionPane.showMessageDialog(this, "Select a promotion to delete.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Promotion p = displayedPromotions.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete promotion \"" + p.getCode() + "\"?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            promotionService.deletePromotion(p.getId());
            refreshAll();
        }
    }

    private void inspectSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= displayedOrders.size()) {
            JOptionPane.showMessageDialog(this, "Select an order to inspect.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new ReceiptDialog(ownerFrame(), displayedOrders.get(row)).setVisible(true);
    }

    private void updateSelectedOrderStatus() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= displayedOrders.size()) {
            JOptionPane.showMessageDialog(this, "Select an order to update.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Order order = displayedOrders.get(row);
        OrderStatus chosen = (OrderStatus) JOptionPane.showInputDialog(
                this,
                "Select new status for " + order.getOrderId() + ":",
                "Update Order Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                OrderStatus.values(),
                order.getStatus()
        );
        if (chosen != null) {
            orderService.updateOrderStatus(order.getOrderId(), chosen);
            refreshAll();
        }
    }

    private void openAddUserDialog() {
        UserFormDialog dialog = new UserFormDialog(ownerFrame(), authService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshAll();
        }
    }

    private void toggleSelectedUserRole() {
        int row = usersTable.getSelectedRow();
        if (row < 0 || row >= displayedUsers.size()) {
            JOptionPane.showMessageDialog(this, "Select a user first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        User u = displayedUsers.get(row);
        Role nextRole = u.getRole() == Role.ADMIN ? Role.USER : Role.ADMIN;
        try {
            authService.updateUserRoleAndStatus(u.getId(), nextRole, u.isActive());
            refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void toggleSelectedUserStatus() {
        int row = usersTable.getSelectedRow();
        if (row < 0 || row >= displayedUsers.size()) {
            JOptionPane.showMessageDialog(this, "Select a user first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        User u = displayedUsers.get(row);
        try {
            authService.updateUserRoleAndStatus(u.getId(), u.getRole(), !u.isActive());
            refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resetSelectedUserPassword() {
        int row = usersTable.getSelectedRow();
        if (row < 0 || row >= displayedUsers.size()) {
            JOptionPane.showMessageDialog(this, "Select a user first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        User u = displayedUsers.get(row);
        String newPass = JOptionPane.showInputDialog(this,
                "Enter a new password (min 6 characters) for " + u.getUsername() + ":",
                "Reset Password", JOptionPane.PLAIN_MESSAGE);
        if (newPass != null) {
            try {
                authService.resetUserPassword(u.getId(), newPass);
                JOptionPane.showMessageDialog(this, "Password updated for " + u.getUsername() + ".",
                        "Password Reset", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Password", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void confirmResetDemoData() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Reset all products, promotions, orders, and user accounts back to default demo data?",
                "Reset Demo Data", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            store.resetToDemoData();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Demo dataset restored.",
                    "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static DefaultTableModel nonEditableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
