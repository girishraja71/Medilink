package com.medilink.ui.components;

import com.medilink.ui.Theme;
import com.medilink.ui.UserSession;

import javax.swing.*;
import java.awt.*;

/** Temporary screen for roles whose work area is built in the next phase. */
public class PlaceholderWorkArea extends SidebarWorkArea {

    public PlaceholderWorkArea(UserSession session) {
        super(session);
        JPanel page = new JPanel(new GridBagLayout());
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Welcome, " + session.getUser().getFullName());
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel note = Theme.muted("The " + session.getUser().getRole() + " screens are added in the next update.");
        note.setAlignmentX(CENTER_ALIGNMENT);
        box.add(title);
        box.add(Box.createVerticalStrut(8));
        box.add(note);
        page.add(box);
        addPage("Home", page);
        start();
    }
}
