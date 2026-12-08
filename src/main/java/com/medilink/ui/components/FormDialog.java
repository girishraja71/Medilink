package com.medilink.ui.components;

import com.medilink.dao.DAOException;
import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.util.ValidationException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Reusable add/edit dialog. Fields are added with addField(); if saving
 * fails, the reason is shown inside the dialog and it stays open so the
 * user can fix the input.
 */
public class FormDialog extends JDialog {

    private final JPanel form = new JPanel(new GridBagLayout());
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton save = Theme.primaryButton("Save");
    private UIUtil.Action onSave;
    private boolean saved;
    private int row;

    public FormDialog(Component parent, String title) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), title,
                ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(20, 24, 16, 24));
        root.setBackground(Theme.CARD);

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(Font.BOLD, 17f));
        heading.setForeground(Theme.INK);
        root.add(heading, BorderLayout.NORTH);

        form.setOpaque(false);
        root.add(form, BorderLayout.CENTER);

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.font(Font.PLAIN, 12.5f));

        JButton cancel = Theme.secondaryButton("Cancel");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> attemptSave());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(errorLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public <C extends JComponent> C addField(String label, C component) {
        JLabel l = new JLabel(label);
        l.setForeground(Theme.MUTED);
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.WEST;
        lc.insets = new Insets(6, 0, 6, 16);
        form.add(l, lc);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1;
        fc.gridy = row;
        fc.weightx = 1;
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.insets = new Insets(6, 0, 6, 0);
        Dimension pref = component.getPreferredSize();
        component.setPreferredSize(new Dimension(Math.max(280, pref.width), Math.max(32, pref.height)));
        form.add(component, fc);
        row++;
        return component;
    }

    /** Renames the Save button, e.g. "Approve" or "Ship". */
    public void setSaveLabel(String label) { save.setText(label); }

    /** A small grey hint under the fields. */
    public void addNote(String text) {
        JLabel note = new JLabel("<html>" + UIUtil.html(text) + "</html>");
        note.setForeground(Theme.MUTED);
        note.setFont(Theme.font(Font.PLAIN, 12f));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(2, 0, 6, 0);
        form.add(note, c);
    }

    /** Shows the dialog; returns true only if onSave completed without errors. */
    public boolean open(UIUtil.Action onSave) {
        this.onSave = onSave;
        pack();
        setMinimumSize(new Dimension(460, getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }

    private void attemptSave() {
        try {
            onSave.run();
            saved = true;
            dispose();
        } catch (ValidationException | DAOException | IllegalStateException | IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Something went wrong: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText("<html><body style='width:380px'>" + UIUtil.html(message) + "</body></html>");
        pack();
    }
}
