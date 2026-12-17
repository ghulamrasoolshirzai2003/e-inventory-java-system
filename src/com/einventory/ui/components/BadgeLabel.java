package com.einventory.ui.components;

import com.einventory.util.Theme;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Pill-shaped semantic status badge (e.g., In Stock, Low Stock, Active, Admin).
 */
public class BadgeLabel extends JLabel {
    private Color pillColor;

    public BadgeLabel(String text, Color textColor, Color pillColor) {
        super(text);
        this.pillColor = pillColor;
        setForeground(textColor);
        setFont(Theme.FONT_BADGE);
        setOpaque(false);
        setBorder(new EmptyBorder(3, 9, 3, 9));
    }

    public void setBadgeColors(Color textColor, Color pillColor) {
        setForeground(textColor);
        this.pillColor = pillColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pillColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
