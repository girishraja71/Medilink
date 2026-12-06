package com.medilink.ui.components;

import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base layout for every role's work area: a green sidebar of pages on the
 * left and the selected page on the right. Subclasses just call addPage().
 */
public abstract class SidebarWorkArea extends JPanel {

    protected final UserSession session;
    private final JPanel nav = new JPanel();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    protected SidebarWorkArea(UserSession session) {
        super(new BorderLayout());
        this.session = session;

        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Theme.PRIMARY);
        nav.setBorder(new EmptyBorder(20, 12, 20, 12));
        nav.setPreferredSize(new Dimension(220, 0));

        JLabel roleLabel = new JLabel(session.getUser().getRole().toString());
        roleLabel.setFont(Theme.font(Font.BOLD, 15f));
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setAlignmentX(LEFT_ALIGNMENT);
        roleLabel.setBorder(new EmptyBorder(0, 10, 4, 0));
        nav.add(roleLabel);

        String place = session.getOrganization() == null ? "Ecosystem" : session.getOrganization().getName();
        JLabel placeLabel = new JLabel(place);
        placeLabel.setToolTipText(place);   // full name on hover if it's cut off
        placeLabel.setFont(Theme.font(Font.PLAIN, 12f));
        placeLabel.setForeground(new Color(0xC9DDD5));
        placeLabel.setAlignmentX(LEFT_ALIGNMENT);
        placeLabel.setBorder(new EmptyBorder(0, 10, 18, 0));
        nav.add(placeLabel);

        content.setBackground(Theme.SURFACE);
        add(nav, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    /** Adds a page and its sidebar button. */
    protected void addPage(String title, JComponent page) {
        page.setBorder(new EmptyBorder(24, 28, 24, 28));
        page.setBackground(Theme.SURFACE);
        pages.put(title, page);
        content.add(page, title);

        JButton b = new JButton(title);
        b.setFont(Theme.font(Font.PLAIN, 14f));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setMargin(new Insets(8, 10, 8, 10));
        b.addActionListener(e -> showPage(title));
        navButtons.put(title, b);
        nav.add(b);
        nav.add(Box.createVerticalStrut(4));
        styleNav(null);
    }

    /** Switches to a page and reloads its data. */
    public void showPage(String title) {
        JComponent page = pages.get(title);
        if (page == null) return;
        cards.show(content, title);
        styleNav(title);
        if (page instanceof Refreshable r) {
            UIUtil.run(this, r::refresh);
        }
    }

    /** Call at the end of the subclass constructor to open the first page. */
    protected void start() {
        if (!pages.isEmpty()) showPage(pages.keySet().iterator().next());
    }

    private void styleNav(String selected) {
        navButtons.forEach((title, b) -> {
            boolean on = title.equals(selected);
            b.setBackground(on ? Color.WHITE : Theme.PRIMARY);
            b.setForeground(on ? Theme.PRIMARY : Color.WHITE);
            b.setFont(Theme.font(on ? Font.BOLD : Font.PLAIN, 14f));
        });
    }
}
