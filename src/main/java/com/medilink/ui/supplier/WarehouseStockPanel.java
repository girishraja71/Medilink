package com.medilink.ui.supplier;

import com.medilink.dao.MedicineDAO;
import com.medilink.dao.WarehouseStockDAO;
import com.medilink.model.Medicine;
import com.medilink.model.StockItem;
import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.StockPanel;

import javax.swing.*;
import java.util.List;

/** Warehouse shelves: receive new stock from manufacturers and correct counts. */
public class WarehouseStockPanel extends StockPanel {

    private final JButton receiveButton = Theme.primaryButton("Receive stock");

    public WarehouseStockPanel(UserSession session) {
        super(session, "Warehouse stock", "What's on the warehouse shelves. Shipping an order takes stock from here.",
                new WarehouseStockDAO());
        receiveButton.setEnabled(false);
        receiveButton.addActionListener(e -> receive());
        addActionButton(receiveButton);
    }

    @Override
    protected List<Medicine> availableMedicines() {
        return new MedicineDAO().findBySupplier(enterpriseId());
    }

    @Override
    protected void onSelectionChanged(StockItem selected) {
        if (receiveButton != null) receiveButton.setEnabled(selected != null);
    }

    private void receive() {
        StockItem selected = getSelected();
        if (selected == null) return;
        Integer amount = askQuantity("Receive " + selected.getMedicineName(), "Units received",
                "Adds to the " + selected.getQuantity() + " units already on the shelf.");
        if (amount == null) return;
        UIUtil.run(this, () -> {
            stockDAO.adjustQuantity(enterpriseId(), selected.getMedicineId(), amount);
            refresh();
        });
    }
}
