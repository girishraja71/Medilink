package com.medilink.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Main window after login: a top bar plus the work area for the user's role. */
public class MainFrame extends JFrame {

    public MainFrame(UserSession session) {
        super("MediLink - " + session.getUser().getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);   // fill the screen on any display size

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildTopBar(session), BorderLayout.NORTH);
        root.add(buildWorkArea(session), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildTopBar(UserSession session) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(10, 20, 10, 16)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel brand = new JLabel("MediLink");
        brand.setFont(Theme.font(Font.BOLD, 18f));
        brand.setForeground(Theme.PRIMARY);
        left.add(brand);
        if (session.getEnterprise() != null) {
            left.add(Theme.muted(session.getEnterprise().getName()));
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel who = new JLabel("<html><b>" + UIUtil.html(session.getUser().getFullName()) + "</b>&nbsp;&nbsp;"
                + "<font color='#5E6B67'>" + UIUtil.html(session.getUser().getRole().toString()) + "</font></html>");
        JButton logout = Theme.secondaryButton("Log out");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(who);
        right.add(logout);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** Polymorphism: each Role subclass builds its own work area. */
    private JComponent buildWorkArea(UserSession session) {
        try {
            return session.getUser().getRole().createWorkArea(session);
        } catch (Exception e) {
            e.printStackTrace();
            JPanel error = new JPanel(new GridBagLayout());
            error.add(Theme.muted("This screen could not be opened: " + e.getMessage()));
            return error;
        }
    }
}
