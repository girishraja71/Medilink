package com.medilink.model.enums;

public enum OrganizationType {
    DISPENSARY("Dispensary", EnterpriseType.PHARMACY),
    MANAGEMENT("Management", EnterpriseType.PHARMACY),
    ORDER_DESK("Order Desk", EnterpriseType.SUPPLIER),
    WAREHOUSE("Warehouse", EnterpriseType.SUPPLIER);

    private final String displayName;
    private final EnterpriseType enterpriseType;

    OrganizationType(String displayName, EnterpriseType enterpriseType) {
        this.displayName = displayName;
        this.enterpriseType = enterpriseType;
    }

    public String getDisplayName() { return displayName; }
    public EnterpriseType getEnterpriseType() { return enterpriseType; }

    @Override
    public String toString() { return displayName; }
}
