package com.medilink.model.enums;

public enum RequestType {
    PURCHASE_APPROVAL("Purchase Approval", false),
    RESTOCK_ORDER("Restock Order", true),
    FULFILLMENT("Fulfillment", false),
    DELIVERY_CONFIRMATION("Delivery Confirmation", true);

    private final String displayName;
    private final boolean crossEnterprise;

    RequestType(String displayName, boolean crossEnterprise) {
        this.displayName = displayName;
        this.crossEnterprise = crossEnterprise;
    }

    public String getDisplayName() { return displayName; }

    /** True when the request travels from one enterprise to another. */
    public boolean isCrossEnterprise() { return crossEnterprise; }

    @Override
    public String toString() { return displayName; }
}
