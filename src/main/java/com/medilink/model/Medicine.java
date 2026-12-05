package com.medilink.model;

import java.math.BigDecimal;

public class Medicine implements Identifiable {
    private int id;
    private String name;
    private String category;
    private BigDecimal unitPrice = BigDecimal.ZERO;
    private String description;
    private int supplierEnterpriseId;
    private String supplierName;          // display only, from join

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Unit price must be zero or more.");
        }
        this.unitPrice = unitPrice;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getSupplierEnterpriseId() { return supplierEnterpriseId; }
    public void setSupplierEnterpriseId(int supplierEnterpriseId) { this.supplierEnterpriseId = supplierEnterpriseId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    @Override
    public String toString() { return name; }
}
