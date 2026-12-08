package com.medilink.ui.components;

import com.medilink.dao.StockDAO;
import com.medilink.model.Medicine;
import com.medilink.model.StockItem;
import com.medilink.ui.Theme;
import com.medilink.ui.UserSession;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shared stock screen for the pharmacy and the warehouse: track a medicine,
 * correct its quantity or reorder level, or stop tracking it. Subclasses add
 * their own buttons (Dispense, Receive stock, Request restock).
 */
public abstract class StockPanel extends CrudTablePanel<StockItem> {

    protected final StockDAO stockDAO;

    protected StockPanel(UserSession session, String title, String subtitle, StockDAO stockDAO) {
        super(session, title, subtitle, "ID", "Medicine", "Category", "In stock", "Reorder level", "Status");
        this.stockDAO = stockDAO;
        addButton.setText("Track medicine");
        getTable().getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                boolean low = "Needs restock".equals(v);
                comp.setForeground(low ? Theme.WARNING : Theme.SUCCESS);
                comp.setFont(comp.getFont().deriveFont(Font.BOLD));
                return comp;
            }
        });
    }

    /** Medicines this enterprise may track. */
    protected abstract List<Medicine> availableMedicines();

    protected int enterpriseId() { return session.getEnterprise().getId(); }

    @Override
    protected List<StockItem> loadItems() {
        return stockDAO.findByEnterprise(enterpriseId());
    }

    @Override
    protected Object[] toRow(StockItem s) {
        return new Object[]{s.getId(), s.getMedicineName(), s.getCategory(), s.getQuantity(), s.getReorderLevel(),
                s.isLowStock() ? "Needs restock" : "OK"};
    }

    @Override
    protected boolean showEditor(StockItem existing) {
        FormDialog dialog;
        JComboBox<Medicine> medicine = new JComboBox<>();
        if (existing == null) {
            Set<Integer> tracked = loadItems().stream().map(StockItem::getMedicineId).collect(Collectors.toSet());
            List<Medicine> choices = availableMedicines().stream()
                    .filter(m -> !tracked.contains(m.getId())).collect(Collectors.toList());
            if (choices.isEmpty()) throw new ValidationException("Every available medicine is already tracked here.");
            choices.forEach(medicine::addItem);
            dialog = new FormDialog(this, "Track a medicine");
            dialog.addField("Medicine", medicine);
        } else {
            dialog = new FormDialog(this, "Edit stock: " + existing.getMedicineName());
        }
        JTextField quantity = dialog.addField("In stock", new JTextField(existing == null ? "0" : String.valueOf(existing.getQuantity())));
        JTextField reorder = dialog.addField("Reorder level", new JTextField(existing == null ? "20" : String.valueOf(existing.getReorderLevel())));
        dialog.addNote("When the quantity falls to the reorder level, the item is flagged as needing restock.");

        return dialog.open(() -> {
            int qty = Validator.parseNonNegativeInt(quantity.getText(), "In stock");
            int level = Validator.parseNonNegativeInt(reorder.getText(), "Reorder level");
            if (existing == null) {
                Medicine m = (Medicine) medicine.getSelectedItem();
                if (m == null) throw new ValidationException("Choose a medicine.");
                StockItem s = new StockItem();
                s.setEnterpriseId(enterpriseId());
                s.setMedicineId(m.getId());
                s.setQuantity(qty);
                s.setReorderLevel(level);
                stockDAO.create(s);
            } else {
                existing.setQuantity(qty);
                existing.setReorderLevel(level);
                stockDAO.update(existing);
            }
        });
    }

    @Override
    protected void deleteItem(StockItem s) {
        stockDAO.delete(s.getId());
    }

    @Override
    protected String describe(StockItem s) { return "the stock record for " + s.getMedicineName(); }

    /** Small dialog asking for a whole number; returns null if cancelled. */
    protected Integer askQuantity(String title, String label, String note) {
        FormDialog dialog = new FormDialog(this, title);
        JTextField field = dialog.addField(label, new JTextField());
        if (note != null) dialog.addNote(note);
        dialog.setSaveLabel("Confirm");
        int[] result = new int[1];
        boolean ok = dialog.open(() -> result[0] = Validator.parsePositiveInt(field.getText(), label));
        return ok ? result[0] : null;
    }
}
