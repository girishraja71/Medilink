package com.medilink.ui.components;

import com.medilink.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** A small card showing one number and what it counts. */
public class StatCard extends JPanel {
    private final JLabel value = new JLabel("–");

    public StatCard(String label) {
        super(new BorderLayout(0, 4));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.PRIMARY),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 1, 1, Theme.BORDER),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16))));
        value.setFont(Theme.font(Font.BOLD, 28f));
        value.setForeground(Theme.INK);
        add(value, BorderLayout.CENTER);
        add(Theme.muted(label), BorderLayout.SOUTH);
    }

    public void setValue(Object v) { value.setText(String.valueOf(v)); }
}
