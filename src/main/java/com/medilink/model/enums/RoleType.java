package com.medilink.model.enums;

public enum RoleType {
    SYSTEM_ADMIN("System Admin", true),
    PHARMACY_ADMIN("Pharmacy Admin", true),
    SUPPLIER_ADMIN("Supplier Admin", true),
    PHARMACIST("Pharmacist", false),
    WAREHOUSE_STAFF("Warehouse Staff", false);

    private final String displayName;
    private final boolean admin;

    RoleType(String displayName, boolean admin) {
        this.displayName = displayName;
        this.admin = admin;
    }

    public String getDisplayName() { return displayName; }
    public boolean isAdmin() { return admin; }

    @Override
    public String toString() { return displayName; }
}
