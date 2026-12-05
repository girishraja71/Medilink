package com.medilink.model;

/** One row of pharmacy_stock or warehouse_stock. */
public class StockItem implements Identifiable {
    private int id;
    private int enterpriseId;
    private int medicineId;
    private int quantity;
    private int reorderLevel;

    // Display fields from the medicine join
    private String medicineName;
    private String category;

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public int getEnterpriseId() { return enterpriseId; }
    public void setEnterpriseId(int enterpriseId) { this.enterpriseId = enterpriseId; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        this.quantity = quantity;
    }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) throw new IllegalArgumentException("Reorder level cannot be negative.");
        this.reorderLevel = reorderLevel;
    }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    /** Used by the UI to highlight rows that need restocking. */
    public boolean isLowStock() { return quantity <= reorderLevel; }

    @Override
    public String toString() { return medicineName + " x" + quantity; }
}
