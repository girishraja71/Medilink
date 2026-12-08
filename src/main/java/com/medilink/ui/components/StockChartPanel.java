package com.medilink.ui.components;

import com.medilink.model.StockItem;
import com.medilink.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Data visualization: one horizontal bar per medicine showing the quantity
 * in stock, with a marker at its reorder level. Items at or below the
 * reorder level are drawn in amber.
 */
public class StockChartPanel extends JPanel implements Refreshable {

    private static final int ROW = 36;
    private static final int LABEL_WIDTH = 210;

    private final Supplier<List<StockItem>> loader;
    private final Canvas canvas = new Canvas();
    private final JLabel summary = Theme.muted(" ");
    private List<StockItem> items = new ArrayList<>();

    public StockChartPanel(String title, String subtitle, Supplier<List<StockItem>> loader) {
        super(new BorderLayout(0, 16));
        this.loader = loader;

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.heading(title));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.muted(subtitle));
        add(titles, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(canvas);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        legend.setOpaque(false);
        legend.add(swatch(Theme.PRIMARY, "In stock"));
        legend.add(swatch(Theme.WARNING, "At or below reorder level"));
        legend.add(swatch(Theme.INK, "Reorder level marker"));
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(legend, BorderLayout.WEST);
        south.add(summary, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        items = new ArrayList<>(loader.get());
        long low = items.stream().filter(StockItem::isLowStock).count();
        summary.setText(items.size() + " medicines, " + low + " need restocking");
        canvas.revalidate();
        canvas.repaint();
    }

    private static JComponent swatch(Color color, String text) {
        JLabel l = Theme.muted(text);
        l.setIcon(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y + 2, 12, 12);
            }
            public int getIconWidth() { return 12; }
            public int getIconHeight() { return 16; }
        });
        return l;
    }

    private class Canvas extends JPanel {
        Canvas() { setBackground(Theme.CARD); }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(600, Math.max(200, items.size() * ROW + 48));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (items.isEmpty()) {
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 14f));
                g2.drawString("No stock records yet.", 24, 40);
                g2.dispose();
                return;
            }

            int max = 1;
            for (StockItem s : items) max = Math.max(max, Math.max(s.getQuantity(), s.getReorderLevel()));
            int barArea = Math.max(100, getWidth() - LABEL_WIDTH - 90);
            Font labelFont = Theme.font(Font.PLAIN, 13f);
            Font valueFont = Theme.font(Font.BOLD, 12f);

            int y = 24;
            for (StockItem s : items) {
                g2.setFont(labelFont);
                g2.setColor(Theme.INK);
                g2.drawString(fit(g2, s.getMedicineName(), LABEL_WIDTH - 24), 20, y + 17);

                int barWidth = (int) Math.round((double) s.getQuantity() / max * barArea);
                g2.setColor(s.isLowStock() ? Theme.WARNING : Theme.PRIMARY);
                g2.fillRoundRect(LABEL_WIDTH, y + 4, Math.max(barWidth, 2), 18, 6, 6);

                int marker = LABEL_WIDTH + (int) Math.round((double) s.getReorderLevel() / max * barArea);
                g2.setColor(Theme.INK);
                g2.fillRect(marker - 1, y, 3, 26);

                g2.setFont(valueFont);
                g2.setColor(s.isLowStock() ? Theme.WARNING : Theme.MUTED);
                g2.drawString(String.valueOf(s.getQuantity()), LABEL_WIDTH + Math.max(barWidth, marker - LABEL_WIDTH) + 10, y + 17);
                y += ROW;
            }
            g2.dispose();
        }

        private String fit(Graphics2D g2, String text, int width) {
            String t = text == null ? "" : text;
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(t) <= width) return t;
            while (t.length() > 1 && fm.stringWidth(t + "...") > width) t = t.substring(0, t.length() - 1);
            return t + "...";
        }
    }
}
