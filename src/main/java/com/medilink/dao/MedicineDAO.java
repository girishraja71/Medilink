package com.medilink.dao;

import com.medilink.model.Medicine;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class MedicineDAO extends BaseDAO<Medicine> {

    @Override protected String tableName() { return "medicine"; }

    @Override
    protected String baseSelect() {
        return "SELECT t.*, e.name AS supplier_name FROM medicine t "
             + "JOIN enterprise e ON t.supplier_enterprise_id = e.id";
    }

    @Override
    protected Medicine mapRow(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setId(rs.getInt("id"));
        m.setName(rs.getString("name"));
        m.setCategory(rs.getString("category"));
        m.setUnitPrice(rs.getBigDecimal("unit_price"));
        m.setDescription(rs.getString("description"));
        m.setSupplierEnterpriseId(rs.getInt("supplier_enterprise_id"));
        m.setSupplierName(rs.getString("supplier_name"));
        return m;
    }

    @Override
    public Medicine create(Medicine m) {
        m.setId(insert("add the medicine",
                "INSERT INTO medicine (name, category, unit_price, description, supplier_enterprise_id) "
              + "VALUES (?, ?, ?, ?, ?)",
                m.getName(), m.getCategory(), m.getUnitPrice(), m.getDescription(), m.getSupplierEnterpriseId()));
        return m;
    }

    @Override
    public boolean update(Medicine m) {
        return executeUpdate("update the medicine",
                "UPDATE medicine SET name = ?, category = ?, unit_price = ?, description = ? WHERE id = ?",
                m.getName(), m.getCategory(), m.getUnitPrice(), m.getDescription(), m.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        // Orders reference medicines (ON DELETE RESTRICT), so give a clear message first.
        if (count("check the medicine", "SELECT COUNT(*) FROM work_request WHERE medicine_id = ?", id) > 0) {
            throw new DAOException("Could not delete the medicine: it appears in existing orders.");
        }
        return super.delete(id);
    }

    public List<Medicine> findBySupplier(int supplierEnterpriseId) {
        return queryList("load the catalog",
                baseSelect() + " WHERE t.supplier_enterprise_id = ? ORDER BY t.name", supplierEnterpriseId);
    }

    /** Search by name or category, used by the table filter. */
    public List<Medicine> search(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return queryList("search medicines",
                baseSelect() + " WHERE t.name LIKE ? OR t.category LIKE ? ORDER BY t.name", like, like);
    }
}
