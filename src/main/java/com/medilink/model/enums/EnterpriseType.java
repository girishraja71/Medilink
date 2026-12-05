package com.medilink.model.enums;

public enum EnterpriseType {
    PHARMACY("Pharmacy"),
    SUPPLIER("Supplier");

    private final String displayName;

    EnterpriseType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }
}
