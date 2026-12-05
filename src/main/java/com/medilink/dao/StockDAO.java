package com.medilink.dao;

import com.medilink.model.StockItem;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Shared logic for pharmacy_stock and warehouse_stock, which have the same
 * columns. Subclasses only supply the table name and a default reorder level.
 */
public abstract class StockDAO extends BaseDAO<StockItem> {

    protected abstract int defaultReorderLevel();

    @Override
    protected String baseSelect() {
        return "SELECT t.*, m.name AS medicine_name, m.category AS category FROM "
             + tableName() + " t JOIN medicine m ON t.medicine_id = m.id";
    }

    @Override
    protected StockItem mapRow(ResultSet rs) throws SQLException {
        StockItem s = new StockItem();
        s.setId(rs.getInt("id"));
        s.setEnterpriseId(rs.getInt("enterprise_id"));
        s.setMedicineId(rs.getInt("medicine_id"));
        s.setQuantity(rs.getInt("quantity"));
        s.setReorderLevel(rs.getInt("reorder_level"));
        s.setMedicineName(rs.getString("medicine_name"));
        s.setCategory(rs.getString("category"));
        return s;
    }

    @Override
    public StockItem create(StockItem s) {
        s.setId(insert("add the stock item",
                "INSERT INTO " + tableName() + " (enterprise_id, medicine_id, quantity, reorder_level) "
              + "VALUES (?, ?, ?, ?)",
                s.getEnterpriseId(), s.getMedicineId(), s.getQuantity(), s.getReorderLevel()));
        return s;
    }

    @Override
    public boolean update(StockItem s) {
        return executeUpdate("update the stock item",
                "UPDATE " + tableName() + " SET quantity = ?, reorder_level = ? WHERE id = ?",
                s.getQuantity(), s.getReorderLevel(), s.getId()) > 0;
    }

    public List<StockItem> findByEnterprise(int enterpriseId) {
        return queryList("load stock",
                baseSelect() + " WHERE t.enterprise_id = ? ORDER BY m.name", enterpriseId);
    }

    public Optional<StockItem> findByEnterpriseAndMedicine(int enterpriseId, int medicineId) {
        return queryOne("load the stock item",
                baseSelect() + " WHERE t.enterprise_id = ? AND t.medicine_id = ?", enterpriseId, medicineId);
    }

    public List<StockItem> findLowStock(int enterpriseId) {
        return queryList("load low stock",
                baseSelect() + " WHERE t.enterprise_id = ? AND t.quantity <= t.reorder_level ORDER BY m.name",
                enterpriseId);
    }

    /**
     * Adds (positive delta) or removes (negative delta) units.
     * Adding creates the row if the medicine is new to this enterprise.
     * Removing more than is available throws a DAOException and changes nothing.
     */
    public void adjustQuantity(int enterpriseId, int medicineId, int delta) {
        if (delta >= 0) {
            executeUpdate("add stock",
                    "INSERT INTO " + tableName() + " (enterprise_id, medicine_id, quantity, reorder_level) "
                  + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE quantity = quantity + ?",
                    enterpriseId, medicineId, delta, defaultReorderLevel(), delta);
        } else {
            int rows = executeUpdate("remove stock",
                    "UPDATE " + tableName() + " SET quantity = quantity + ? "
                  + "WHERE enterprise_id = ? AND medicine_id = ? AND quantity + ? >= 0",
                    delta, enterpriseId, medicineId, delta);
            if (rows == 0) {
                throw new DAOException("Not enough stock: only "
                        + findByEnterpriseAndMedicine(enterpriseId, medicineId).map(StockItem::getQuantity).orElse(0)
                        + " units available, but " + (-delta) + " were requested.");
            }
        }
    }
}
