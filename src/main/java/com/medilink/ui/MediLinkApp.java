package com.medilink.ui;

import com.medilink.db.DBConnection;

import javax.swing.*;

/** Application entry point. */
public final class MediLinkApp {

    private MediLinkApp() { }

    public static void main(String[] args) {
        // Last-resort safety net: any unexpected error becomes a dialog, never a crash.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            SwingUtilities.invokeLater(() -> UIUtil.showError(null,
                    "Something unexpected happened: " + error.getMessage()));
        });
        Runtime.getRuntime().addShutdownHook(new Thread(() -> DBConnection.getInstance().close()));

        SwingUtilities.invokeLater(() -> {
            Theme.install();
            if (!waitForDatabase()) {
                System.exit(0);
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }

    /** Lets the user start Docker and retry instead of failing on launch. */
    private static boolean waitForDatabase() {
        while (!DBConnection.getInstance().testConnection()) {
            int choice = JOptionPane.showOptionDialog(null,
                    "MediLink can't reach the database.\n\n"
                  + "Open Docker Desktop, then run this in the project folder:\n"
                  + "    docker compose up -d",
                    "Database not reachable", JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE,
                    null, new Object[]{"Try again", "Exit"}, "Try again");
            if (choice != 0) return false;
        }
        return true;
    }
}
