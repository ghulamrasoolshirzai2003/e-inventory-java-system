package com.einventory.ui.components;

import com.einventory.util.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Styled flat rounded button with smooth hover/press feedback and semantic variants.
 */
public class ModernButton extends JButton {
    public enum Variant {
        PRIMARY, SECONDARY, SUCCESS, DANGER, WARNING, GHOST
    }

    private Color baseBg;
    private Color hoverBg;
    private Color textColor;
    private Color outlineColor;
    private int radius = 10;
    private boolean hovered = false;

    public ModernButton(String text, Variant variant) {
        super(text);
        setVariant(variant);
        setFont(Theme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(8, 16, 8, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public ModernButton(String text) {
        this(text, Variant.PRIMARY);
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    public void setVariant(Variant variant) {
        switch (variant) {
            case PRIMARY -> {
                baseBg = Theme.PRIMARY;
                hoverBg = Theme.PRIMARY_DARK;
                textColor = Color.WHITE;
                outlineColor = null;
            }
            case SECONDARY -> {
                baseBg = Color.WHITE;
                hoverBg = Theme.BG_SUBTLE;
                textColor = Theme.TEXT_PRIMARY;
                outlineColor = Theme.BORDER_STRONG;
            }
            case SUCCESS -> {
                baseBg = Theme.SUCCESS;
                hoverBg = new Color(21, 128, 61);
                textColor = Color.WHITE;
                outlineColor = null;
            }
            case DANGER -> {
                baseBg = Theme.DANGER;
                hoverBg = new Color(185, 28, 28);
                textColor = Color.WHITE;
                outlineColor = null;
            }
            case WARNING -> {
                baseBg = Theme.WARNING;
                hoverBg = new Color(180, 83, 9);
                textColor = Color.WHITE;
                outlineColor = null;
            }
            case GHOST -> {
                baseBg = new Color(0, 0, 0, 0);
                hoverBg = Theme.PRIMARY_SOFT;
                textColor = Theme.PRIMARY;
                outlineColor = null;
            }
        }
        setForeground(textColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg;
        if (!isEnabled()) {
            bg = new Color(226, 232, 240);
            setForeground(Theme.TEXT_MUTED);
        } else {
            setForeground(textColor);
            if (getModel().isPressed()) {
                bg = hoverBg.darker();
            } else if (hovered) {
                bg = hoverBg;
            } else {
                bg = baseBg;
            }
        }

        if (bg.getAlpha() > 0) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        if (outlineColor != null && isEnabled()) {
            g2.setColor(outlineColor);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
