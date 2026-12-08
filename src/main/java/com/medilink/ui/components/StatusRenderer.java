package com.medilink.ui.components;

import com.medilink.model.enums.Status;
import com.medilink.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/** Colours a status so the state of each request is visible at a glance. */
public class StatusRenderer extends DefaultTableCellRenderer {

    public static Color colorFor(Status status) {
        return switch (status) {
            case PENDING -> Theme.WARNING;
            case APPROVED, IN_PROGRESS, SHIPPED -> Theme.PRIMARY;
            case COMPLETED -> Theme.SUCCESS;
            case REJECTED -> Theme.DANGER;
        };
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focused, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
        if (value instanceof Status status) {
            c.setForeground(colorFor(status));
            c.setFont(c.getFont().deriveFont(Font.BOLD));
        }
        return c;
    }
}
