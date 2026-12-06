package com.medilink.ui.components;

import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Template for every "table + Add / Edit / Delete" screen. Subclasses
 * supply how to load rows, show a row, edit and delete; this class handles
 * the table, search box, selection and error handling.
 */
public abstract class CrudTablePanel<T> extends JPanel implements Refreshable {

    protected final UserSession session;
    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField search = new JTextField(18);
    private final JLabel countLabel = Theme.muted(" ");
    private final JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    protected final JButton addButton = Theme.primaryButton("Add");
    protected final JButton editButton = Theme.secondaryButton("Edit");
    protected final JButton deleteButton = Theme.dangerButton("Delete");
    private List<T> items = new ArrayList<>();

    protected CrudTablePanel(UserSession session, String title, String subtitle, String... columns) {
        super(new BorderLayout(0, 16));
        this.session = session;

        // Header: title on the left, search + refresh on the right
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.heading(title));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.muted(subtitle));

        search.putClientProperty("JTextField.placeholderText", "Search");
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        JButton refresh = Theme.secondaryButton("Refresh");
        refresh.addActionListener(e -> UIUtil.run(this, this::refresh));

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        tools.add(search);
        tools.add(refresh);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(tools, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                for (int r = 0; r < getRowCount(); r++) {
                    Object v = getValueAt(r, c);
                    if (v != null) return v.getClass();
                }
                return Object.class;
            }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && editButton.isVisible() && getSelected() != null) onEdit();
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);

        // Footer: row count + actions
        addButton.addActionListener(e -> onAdd());
        editButton.addActionListener(e -> onEdit());
        deleteButton.addActionListener(e -> onDelete());
        actionBar.setOpaque(false);
        actionBar.add(deleteButton);
        actionBar.add(editButton);
        actionBar.add(addButton);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(countLabel, BorderLayout.WEST);
        footer.add(actionBar, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        // Nothing is selected yet. (Not calling updateButtons() here, because
        // subclass fields used by onSelectionChanged() don't exist yet.)
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    // ------------------------------------------------------------ for subclasses

    protected abstract List<T> loadItems();

    protected abstract Object[] toRow(T item);

    /** Show the add (existing == null) or edit dialog. Return true if saved. */
    protected abstract boolean showEditor(T existing) throws Exception;

    protected abstract void deleteItem(T item) throws Exception;

    /** How the item is named in the delete confirmation. */
    protected String describe(T item) { return String.valueOf(item); }

    /** Adds a custom button (e.g. "Approve") to the left of the standard ones. */
    protected void addActionButton(JButton button) {
        actionBar.add(button, 0);
    }

    /** Hide buttons for read-only screens. */
    protected void setActionsVisible(boolean add, boolean edit, boolean delete) {
        addButton.setVisible(add);
        editButton.setVisible(edit);
        deleteButton.setVisible(delete);
    }

    /** Called when the selection changes; override to enable custom buttons. */
    protected void onSelectionChanged(T selected) { }

    protected JTable getTable() { return table; }

    public T getSelected() {
        int view = table.getSelectedRow();
        if (view < 0) return null;
        int index = table.convertRowIndexToModel(view);
        return index < items.size() ? items.get(index) : null;
    }

    /** The item shown in a given model row (for custom cell renderers). */
    protected T itemAt(int modelRow) {
        return modelRow >= 0 && modelRow < items.size() ? items.get(modelRow) : null;
    }

    // ------------------------------------------------------------ behaviour

    @Override
    public void refresh() {
        items = new ArrayList<>(loadItems());
        model.setRowCount(0);
        for (T item : items) model.addRow(toRow(item));
        countLabel.setText(items.size() + (items.size() == 1 ? " record" : " records"));
        updateButtons();
    }

    private void onAdd() {
        UIUtil.run(this, () -> {
            showEditor(null);
            refresh();
        });
    }

    private void onEdit() {
        T selected = getSelected();
        if (selected == null) {
            UIUtil.showInfo(this, "Select a row first.");
            return;
        }
        UIUtil.run(this, () -> {
            showEditor(selected);
            refresh();
        });
    }

    private void onDelete() {
        T selected = getSelected();
        if (selected == null) {
            UIUtil.showInfo(this, "Select a row first.");
            return;
        }
        if (!UIUtil.confirm(this, "Confirm delete", "Delete " + describe(selected) + "?\nThis cannot be undone.")) return;
        UIUtil.run(this, () -> {
            deleteItem(selected);
            refresh();
        });
    }

    private void applyFilter() {
        String text = search.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
    }

    private void updateButtons() {
        T selected = getSelected();
        editButton.setEnabled(selected != null);
        deleteButton.setEnabled(selected != null);
        onSelectionChanged(selected);
    }
}
