package com.medilink.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * One place for MediLink's colours, fonts and button styles, so every
 * screen looks consistent. Pine green echoes the pharmacy cross.
 */
public final class Theme {

    public static final Color PRIMARY       = new Color(0x1F5C4A);
    public static final Color PRIMARY_DARK  = new Color(0x15412F);
    public static final Color PRIMARY_LIGHT = new Color(0xE2EEE9);
    public static final Color SURFACE       = new Color(0xF4F7F6);
    public static final Color CARD          = Color.WHITE;
    public static final Color BORDER        = new Color(0xD8E0DD);
    public static final Color INK           = new Color(0x1C2422);
    public static final Color MUTED         = new Color(0x5E6B67);
    public static final Color WARNING       = new Color(0xA8670F);
    public static final Color DANGER        = new Color(0xB3261E);
    public static final Color SUCCESS       = new Color(0x2E7D4F);

    private Theme() { }

    /** Installs FlatLaf if it is on the classpath, otherwise the system look. */
    public static void install() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Throwable t) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
        }
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusColor", PRIMARY);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Button.default.background", PRIMARY);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.default.focusedBackground", PRIMARY);
        UIManager.put("Button.default.hoverBackground", PRIMARY_DARK);
        UIManager.put("Button.default.pressedBackground", PRIMARY_DARK);
        UIManager.put("Button.default.borderColor", PRIMARY);
        UIManager.put("Button.default.focusedBorderColor", PRIMARY_DARK);
        UIManager.put("Button.default.hoverBorderColor", PRIMARY_DARK);
        UIManager.put("Button.default.boldText", true);
        UIManager.put("Button.focusedBorderColor", PRIMARY);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("TableHeader.height", 32);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
    }

    public static Font font(int style, float size) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) base = new Font("Segoe UI", Font.PLAIN, 13);
        return base.deriveFont(style, size);
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 20f));
        l.setForeground(INK);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 13f));
        l.setForeground(MUTED);
        return l;
    }

    public static JButton primaryButton(String text) {
        JButton b = baseButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = baseButton(text);
        b.setBackground(CARD);
        b.setForeground(INK);
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = baseButton(text);
        b.setBackground(CARD);
        b.setForeground(DANGER);
        return b;
    }

    private static JButton baseButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 13f));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 14, 6, 14));
        return b;
    }

    /** White panel with a thin border, used for cards and forms. */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 16, 16, 16)));
        return p;
    }
}
