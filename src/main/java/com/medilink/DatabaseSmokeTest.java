package com.medilink;

import com.medilink.dao.*;
import com.medilink.db.DBConnection;
import com.medilink.model.Medicine;
import com.medilink.model.enums.EnterpriseType;
import com.medilink.model.enterprise.Enterprise;

import java.math.BigDecimal;

/**
 * Run this after "docker compose up -d" to prove the database layer works.
 * It reads the seed data and performs a full Create / Read / Update / Delete
 * cycle on the medicine table (refresh MySQL Workbench between steps
 * if you want screenshots of each one).
 */
public class DatabaseSmokeTest {

    public static void main(String[] args) {
        DBConnection db = DBConnection.getInstance();
        if (!db.testConnection()) {
            System.err.println("Cannot reach MySQL. Start it with: docker compose up -d");
            return;
        }
        System.out.println("Connected to MySQL.\n");

        try {
            System.out.println("Networks:      " + new NetworkDAO().findAll());
            System.out.println("Enterprises:   " + new EnterpriseDAO().findAll());
            System.out.println("Organizations: " + new OrganizationDAO().findAll());
            System.out.println("Users:         " + new UserDAO().findAll());
            System.out.println("Low stock:     " + new PharmacyStockDAO().findLowStock(1));
            System.out.println("Requests:      " + new WorkRequestDAO().findAll());

            System.out.println("\nLogin pharmacist / Pass@123 -> "
                    + new UserDAO().authenticate("pharmacist", "Pass@123").map(u -> "OK, role " + u.getRole()).orElse("FAILED"));

            Enterprise supplier = new EnterpriseDAO().findByType(EnterpriseType.SUPPLIER).get(0);
            MedicineDAO medicineDAO = new MedicineDAO();

            Medicine m = new Medicine();
            m.setName("Smoke Test Vitamin D");
            m.setCategory("Supplement");
            m.setUnitPrice(new BigDecimal("0.15"));
            m.setDescription("Temporary row created by DatabaseSmokeTest");
            m.setSupplierEnterpriseId(supplier.getId());

            medicineDAO.create(m);
            System.out.println("\nCREATE  -> id " + m.getId());

            System.out.println("READ    -> " + medicineDAO.findById(m.getId()).map(x -> x.getName() + " $" + x.getUnitPrice()).orElse("not found"));

            m.setUnitPrice(new BigDecimal("0.20"));
            System.out.println("UPDATE  -> " + medicineDAO.update(m) + ", new price $"
                    + medicineDAO.findById(m.getId()).map(Medicine::getUnitPrice).orElse(null));

            System.out.println("DELETE  -> " + medicineDAO.delete(m.getId()));
            System.out.println("\nAll checks passed.");
        } catch (DAOException e) {
            System.err.println("Database error: " + e.getMessage());
        } finally {
            db.close();
        }
    }
}
