package com.medilink.ui.supplier;

import com.medilink.dao.MedicineDAO;
import com.medilink.dao.WarehouseStockDAO;
import com.medilink.db.DBConnection;
import com.medilink.model.Medicine;
import com.medilink.model.StockItem;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.CrudTablePanel;
import com.medilink.ui.components.FormDialog;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** The supplier's medicine catalog. New medicines also get a warehouse stock record. */
public class CatalogPanel extends CrudTablePanel<Medicine> {

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final WarehouseStockDAO warehouseStockDAO = new WarehouseStockDAO();
    private Map<Integer, Integer> inWarehouse = Map.of();

    public CatalogPanel(UserSession session) {
        super(session, "Catalog", "Medicines you supply. Pharmacies can order anything listed here.",
                "ID", "Name", "Category", "Unit price", "In warehouse", "Description");
        addButton.setText("Add medicine");
    }

    private int supplierId() { return session.getEnterprise().getId(); }

    @Override
    protected List<Medicine> loadItems() {
        inWarehouse = warehouseStockDAO.findByEnterprise(supplierId()).stream()
                .collect(Collectors.toMap(StockItem::getMedicineId, StockItem::getQuantity, (a, b) -> a));
        return medicineDAO.findBySupplier(supplierId());
    }

    @Override
    protected Object[] toRow(Medicine m) {
        return new Object[]{m.getId(), m.getName(), m.getCategory(), "$" + m.getUnitPrice(),
                inWarehouse.getOrDefault(m.getId(), 0), UIUtil.orEmpty(m.getDescription())};
    }

    @Override
    protected boolean showEditor(Medicine existing) {
        TreeSet<String> categories = medicineDAO.findBySupplier(supplierId()).stream()
                .map(Medicine::getCategory).collect(Collectors.toCollection(TreeSet::new));

        FormDialog dialog = new FormDialog(this, existing == null ? "Add medicine" : "Edit medicine");
        JTextField name = dialog.addField("Name", new JTextField(existing == null ? "" : existing.getName()));
        JComboBox<String> category = dialog.addField("Category", new JComboBox<>(categories.toArray(new String[0])));
        category.setEditable(true);
        category.setSelectedItem(existing == null ? "" : existing.getCategory());
        JTextField price = dialog.addField("Unit price ($)", new JTextField(existing == null ? "" : existing.getUnitPrice().toPlainString()));
        JTextField description = dialog.addField("Description", new JTextField(existing == null ? "" : UIUtil.orEmpty(existing.getDescription())));
        if (existing == null) dialog.addNote("Pick a category or type a new one. The warehouse starts with 0 units.");

        return dialog.open(() -> {
            String n = Validator.requireMaxLength(name.getText(), "Name", 100);
            Object cat = category.getEditor().getItem();
            String c = Validator.requireMaxLength(cat == null ? "" : cat.toString(), "Category", 60);
            BigDecimal p = Validator.parsePrice(price.getText(), "Unit price");
            String d = description.getText().trim();
            if (d.length() > 255) throw new ValidationException("Description must be at most 255 characters.");

            Medicine m = existing == null ? new Medicine() : existing;
            m.setName(n);
            m.setCategory(c);
            m.setUnitPrice(p);
            m.setDescription(d.isEmpty() ? null : d);
            if (existing == null) {
                m.setSupplierEnterpriseId(supplierId());
                DBConnection.getInstance().inTransaction(conn -> {
                    medicineDAO.create(m);
                    warehouseStockDAO.adjustQuantity(supplierId(), m.getId(), 0);
                    return null;
                });
            } else {
                medicineDAO.update(m);
            }
        });
    }

    @Override
    protected void deleteItem(Medicine m) {
        medicineDAO.delete(m.getId());
    }

    @Override
    protected String describe(Medicine m) {
        return "\"" + m.getName() + "\" from the catalog (its stock records are removed too)";
    }
}
