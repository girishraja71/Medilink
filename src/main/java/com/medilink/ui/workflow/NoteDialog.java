package com.medilink.ui.workflow;

import com.medilink.ui.components.FormDialog;
import com.medilink.util.ValidationException;

import javax.swing.*;
import java.awt.*;

/** Asks for an optional note or a required reason before a workflow action. */
public final class NoteDialog {

    private NoteDialog() { }

    /** Returns the note ("" if left blank), or null if the user cancelled. */
    public static String ask(Component parent, String title, String confirmLabel, String prompt, boolean required) {
        FormDialog dialog = new FormDialog(parent, title);
        JTextArea area = new JTextArea(4, 28);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(area);
        dialog.addField(required ? "Reason" : "Note", scroll);
        dialog.addNote(prompt);
        dialog.setSaveLabel(confirmLabel);
        String[] result = new String[1];
        boolean ok = dialog.open(() -> {
            String text = area.getText().trim();
            if (required && text.isEmpty()) throw new ValidationException("Please give a reason.");
            if (text.length() > 255) throw new ValidationException("Keep it under 255 characters.");
            result[0] = text;
        });
        return ok ? result[0] : null;
    }
}
