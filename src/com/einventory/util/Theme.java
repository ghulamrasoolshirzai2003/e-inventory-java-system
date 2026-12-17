package com.einventory.util;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

/**
 * Centralized design tokens (color palette, typography, and spacing) for the E-Inventory UI.
 * Keeps visual styling cohesive across Login, Customer Shopping Portal, and Admin Console.
 */
public final class Theme {
    // Brand & Accent Colors
    public static final Color PRIMARY = new Color(37, 99, 235);         // Royal Blue #2563EB
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);    // Deep Blue #1D4ED8
    public static final Color PRIMARY_SOFT = new Color(239, 246, 255);  // Tint Blue #EFF6FF
    public static final Color ACCENT = new Color(14, 165, 233);         // Sky #0EA5E9

    // Sidebar / Dark Surfaces (inspired by the Admin POS reference)
    public static final Color SIDEBAR_BG = new Color(24, 32, 46);       // Deep Slate #18202E
    public static final Color SIDEBAR_HOVER = new Color(36, 48, 68);    // Hover Slate #243044
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);  // Active Blue #2563EB
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225);  // Slate 300 #CBD5E1
    public static final Color SIDEBAR_MUTED = new Color(148, 163, 184); // Slate 400 #94A3B8

    // Neutral Light Surfaces
    public static final Color BG_CANVAS = new Color(244, 246, 250);     // Soft Cool Gray #F4F6FA
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_SUBTLE = new Color(248, 250, 252);     // #F8FAFC
    public static final Color BORDER = new Color(226, 232, 240);        // #E2E8F0
    public static final Color BORDER_STRONG = new Color(203, 213, 225); // #CBD5E1

    // Text Hierarchy
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // #0F172A
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);  // #475569
    public static final Color TEXT_MUTED = new Color(100, 116, 139);    // #64748B

    // Semantic Status Colors
    public static final Color SUCCESS = new Color(22, 163, 74);         // #16A34A
    public static final Color SUCCESS_SOFT = new Color(220, 252, 231);  // #DCFCE7
    public static final Color WARNING = new Color(217, 119, 6);         // #D97706
    public static final Color WARNING_SOFT = new Color(254, 243, 199);  // #FEF3C7
    public static final Color DANGER = new Color(220, 38, 38);          // #DC2626
    public static final Color DANGER_SOFT = new Color(254, 226, 226);   // #FEE2E2
    public static final Color PURPLE = new Color(124, 58, 237);         // #7C3AED
    public static final Color PURPLE_SOFT = new Color(237, 233, 254);   // #EDE9FE

    // Typography
    public static final String FONT_FAMILY = resolveFontFamily();
    public static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private Theme() {
    }

    private static String resolveFontFamily() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return "Segoe UI";
        }
        if (os.contains("mac")) {
            return "SF Pro Text";
        }
        return "SansSerif";
    }

    /**
     * Installs clean global Swing UI defaults for crisp text and consistent control styling.
     */
    public static void applyGlobalDefaults() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default L&F
        }
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_SMALL_BOLD);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("ToolTip.background", SIDEBAR_BG);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", FONT_SMALL);
    }

    /**
     * Returns a distinct accent color for each product category.
     */
    public static Color categoryColor(String category) {
        if (category == null) {
            return PRIMARY;
        }
        return switch (category.toLowerCase()) {
            case "beverages" -> new Color(14, 165, 233);
            case "snacks" -> new Color(245, 158, 11);
            case "electronics" -> new Color(99, 102, 241);
            case "accessories" -> new Color(236, 72, 153);
            case "essentials" -> new Color(16, 185, 129);
            default -> PRIMARY;
        };
    }
}
