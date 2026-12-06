package com.medilink.ui;

import com.medilink.dao.DAOException;
import com.medilink.util.ValidationException;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Dialog helpers and a safety net so no action can crash the app. */
public final class UIUtil {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Like Runnable, but allowed to throw. */
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    private UIUtil() { }

    /**
     * Runs a button action. Expected problems (bad input, database rules,
     * illegal status moves) become friendly dialogs instead of stack traces.
     */
    public static void run(Component parent, Action action) {
        try {
            action.run();
        } catch (ValidationException | DAOException | IllegalStateException | IllegalArgumentException e) {
            showError(parent, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError(parent, "Something went wrong: " + e.getMessage());
        }
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "MediLink", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "MediLink", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String format(LocalDateTime time) {
        return time == null ? "" : time.format(DATE_TIME);
    }

    public static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    /** Escapes text for use inside an HTML JLabel. */
    public static String html(String text) {
        return orEmpty(text).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
