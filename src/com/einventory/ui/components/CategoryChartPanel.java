package com.einventory.ui.components;

import com.einventory.util.CurrencyUtil;
import com.einventory.util.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clean Java2D horizontal bar chart visualizing revenue breakdown by product category.
 */
public class CategoryChartPanel extends JPanel {
    private Map<String, Double> data = new LinkedHashMap<>();

    public CategoryChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(380, 210));
    }

    public void setData(Map<String, Double> data) {
        this.data = data != null ? new LinkedHashMap<>(data) : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (data.isEmpty()) {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_BODY);
            g2.drawString("No completed sales data available yet.", 16, h / 2);
            g2.dispose();
            return;
        }

        double maxVal = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxVal <= 0) {
            maxVal = 1.0;
        }

        int labelWidth = 100;
        int valueWidth = 78;
        int barAreaWidth = Math.max(60, w - labelWidth - valueWidth - 28);
        int rowCount = data.size();
        int rowHeight = Math.min(36, Math.max(24, (h - 16) / Math.max(1, rowCount)));
        int y = 10;

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String category = entry.getKey();
            double value = entry.getValue();
            Color barColor = Theme.categoryColor(category);

            // Category label
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(category, 4, y + (rowHeight + fm.getAscent()) / 2 - 3);

            // Track background
            int trackY = y + (rowHeight - 14) / 2;
            g2.setColor(Theme.BG_SUBTLE);
            g2.fillRoundRect(labelWidth, trackY, barAreaWidth, 14, 8, 8);

            // Filled bar
            int filledW = (int) Math.max(8, Math.round((value / maxVal) * barAreaWidth));
            g2.setColor(barColor);
            g2.fillRoundRect(labelWidth, trackY, filledW, 14, 8, 8);

            // Currency value
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.TEXT_PRIMARY);
            String valStr = CurrencyUtil.formatMoney(value);
            g2.drawString(valStr, labelWidth + barAreaWidth + 12, y + (rowHeight + fm.getAscent()) / 2 - 3);

            y += rowHeight;
        }
        g2.dispose();
    }
}
