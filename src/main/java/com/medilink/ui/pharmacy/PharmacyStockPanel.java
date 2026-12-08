package com.medilink.ui.pharmacy;

import com.medilink.dao.MedicineDAO;
import com.medilink.dao.PharmacyStockDAO;
import com.medilink.model.Medicine;
import com.medilink.model.StockItem;
import com.medilink.service.WorkflowService;
import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.FormDialog;
import com.medilink.ui.components.StockPanel;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import java.util.List;

/** The pharmacy's shelf: dispense medicine and ask for a restock when it runs low. */
public class PharmacyStockPanel extends StockPanel {

    private final JButton dispenseButton = Theme.secondaryButton("Dispense");
    private final JButton restockButton = Theme.primaryButton("Request restock");

    public PharmacyStockPanel(UserSession session) {
        super(session, "Pharmacy stock", "Medicines on the shelf. Amber rows have fallen to their reorder level.",
                new PharmacyStockDAO());
        dispenseButton.setEnabled(false);
        dispenseButton.addActionListener(e -> dispense());
        restockButton.addActionListener(e -> requestRestock());
        addActionButton(dispenseButton);
        addActionButton(restockButton);
    }

    @Override
    protected List<Medicine> availableMedicines() {
        return new MedicineDAO().findAll();
    }

    @Override
    protected void onSelectionChanged(StockItem selected) {
        if (dispenseButton != null) dispenseButton.setEnabled(selected != null);
    }

    private void dispense() {
        StockItem selected = getSelected();
        if (selected == null) return;
        Integer amount = askQuantity("Dispense " + selected.getMedicineName(), "Units dispensed",
                selected.getQuantity() + " units are on the shelf.");
        if (amount == null) return;
        UIUtil.run(this, () -> {
            stockDAO.adjustQuantity(enterpriseId(), selected.getMedicineId(), -amount);
            refresh();
        });
    }

    private void requestRestock() {
        UIUtil.run(this, () -> {
            List<Medicine> medicines = availableMedicines();
            if (medicines.isEmpty()) throw new ValidationException("No supplier has any medicines in its catalog yet.");

            StockItem selected = getSelected();
            FormDialog dialog = new FormDialog(this, "Request restock");
            JComboBox<Medicine> medicine = dialog.addField("Medicine", new JComboBox<>(medicines.toArray(new Medicine[0])));
            JTextField quantity = dialog.addField("Quantity", new JTextField());
            JTextField message = dialog.addField("Message", new JTextField());
            dialog.addNote("Your Pharmacy Admin approves the request, then the order goes to the supplier.");
            dialog.setSaveLabel("Send request");

            if (selected != null) {
                medicines.stream().filter(m -> m.getId() == selected.getMedicineId()).findFirst()
                        .ifPresent(medicine::setSelectedItem);
                int suggested = Math.max(selected.getReorderLevel() * 3 - selected.getQuantity(), selected.getReorderLevel());
                quantity.setText(String.valueOf(Math.max(suggested, 1)));
                if (selected.isLowStock()) {
                    message.setText(selected.getMedicineName() + " is low (" + selected.getQuantity() + " left).");
                }
            }

            boolean sent = dialog.open(() -> {
                Medicine m = (Medicine) medicine.getSelectedItem();
                if (m == null) throw new ValidationException("Choose a medicine.");
                int qty = Validator.parsePositiveInt(quantity.getText(), "Quantity");
                String note = message.getText().trim();
                if (note.length() > 255) throw new ValidationException("Keep the message under 255 characters.");
                new WorkflowService().requestRestock(session, m.getId(), qty, note);
            });
            if (sent) UIUtil.showInfo(this, "Request sent to your Pharmacy Admin. Track it under \"My requests\".");
        });
    }
}
