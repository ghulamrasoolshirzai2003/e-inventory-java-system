package com.einventory.ui.components;

import com.einventory.util.Theme;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Generates crisp anti-aliased Java2D vector icons so the interface renders sharply
 * at any scale without external image assets or platform-dependent emoji glyphs.
 */
public final class IconFactory {

    private IconFactory() {
    }

    public static Icon logoMark(int size) {
        return new VectorIcon(size, size, (g2, w, h) -> {
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(0, 0, w, h, w / 3, h / 3);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(2f, w / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int pad = w / 4;
            int boxW = w - pad * 2;
            int boxH = h - pad * 2;
            // Stylized cube / inventory box
            g2.drawRoundRect(pad, pad + boxH / 6, boxW, boxH - boxH / 6, 4, 4);
            g2.drawLine(pad, pad + boxH / 2, pad + boxW, pad + boxH / 2);
            g2.drawLine(w / 2, pad + boxH / 6, w / 2, pad + boxH);
        });
    }

    public static Icon cartIcon(int size, Color color) {
        return new VectorIcon(size, size, (g2, w, h) -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Double();
            p.moveTo(w * 0.12, h * 0.22);
            p.lineTo(w * 0.28, h * 0.22);
            p.lineTo(w * 0.38, h * 0.68);
            p.lineTo(w * 0.82, h * 0.68);
            p.lineTo(w * 0.90, h * 0.34);
            p.lineTo(w * 0.31, h * 0.34);
            g2.draw(p);
            g2.fillOval((int) (w * 0.38), (int) (h * 0.76), Math.max(3, w / 6), Math.max(3, h / 6));
            g2.fillOval((int) (w * 0.72), (int) (h * 0.76), Math.max(3, w / 6), Math.max(3, h / 6));
        });
    }

    public static Icon categoryGlyph(String category, int size, Color color) {
        return new VectorIcon(size, size, (g2, w, h) -> {
            // Soft circular background
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 28));
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            String c = category == null ? "" : category.toLowerCase();
            if (c.contains("beverage")) {
                // Cup with lid & straw
                g2.drawRoundRect((int) (w * 0.30), (int) (h * 0.34), (int) (w * 0.40), (int) (h * 0.44), 5, 5);
                g2.drawLine((int) (w * 0.24), (int) (h * 0.34), (int) (w * 0.76), (int) (h * 0.34));
                g2.drawLine((int) (w * 0.56), (int) (h * 0.34), (int) (w * 0.64), (int) (h * 0.18));
            } else if (c.contains("snack")) {
                // Package / cookie
                g2.drawOval((int) (w * 0.24), (int) (h * 0.24), (int) (w * 0.52), (int) (h * 0.52));
                g2.fillOval((int) (w * 0.38), (int) (h * 0.38), 4, 4);
                g2.fillOval((int) (w * 0.56), (int) (h * 0.44), 4, 4);
                g2.fillOval((int) (w * 0.44), (int) (h * 0.56), 4, 4);
            } else if (c.contains("electronic")) {
                // Monitor / device
                g2.draw(new RoundRectangle2D.Double(w * 0.20, h * 0.24, w * 0.60, h * 0.42, 6, 6));
                g2.drawLine((int) (w * 0.50), (int) (h * 0.66), (int) (w * 0.50), (int) (h * 0.78));
                g2.drawLine((int) (w * 0.34), (int) (h * 0.78), (int) (w * 0.66), (int) (h * 0.78));
            } else if (c.contains("accessor")) {
                // Tag / bag
                g2.draw(new RoundRectangle2D.Double(w * 0.24, h * 0.36, w * 0.52, h * 0.44, 6, 6));
                g2.draw(new Arc2D.Double(w * 0.36, h * 0.22, w * 0.28, h * 0.28, 0, 180, Arc2D.OPEN));
            } else {
                // Notebook / essentials
                g2.draw(new RoundRectangle2D.Double(w * 0.26, h * 0.20, w * 0.48, h * 0.60, 5, 5));
                g2.drawLine((int) (w * 0.36), (int) (h * 0.38), (int) (w * 0.64), (int) (h * 0.38));
                g2.drawLine((int) (w * 0.36), (int) (h * 0.52), (int) (w * 0.64), (int) (h * 0.52));
                g2.drawLine((int) (w * 0.36), (int) (h * 0.66), (int) (w * 0.54), (int) (h * 0.66));
            }
        });
    }

    public static Icon navDot(Color color) {
        return new VectorIcon(10, 10, (g2, w, h) -> {
            g2.setColor(color);
            g2.fillOval(2, 2, 6, 6);
        });
    }

    @FunctionalInterface
    private interface Painter {
        void paint(Graphics2D g2, int width, int height);
    }

    private static final class VectorIcon implements Icon {
        private final int width;
        private final int height;
        private final Painter painter;

        VectorIcon(int width, int height, Painter painter) {
            this.width = width;
            this.height = height;
            this.painter = painter;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            painter.paint(g2, width, height);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return width;
        }

        @Override
        public int getIconHeight() {
            return height;
        }
    }
}
