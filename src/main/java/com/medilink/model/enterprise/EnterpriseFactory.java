package com.medilink.model.enterprise;

import com.medilink.model.enums.EnterpriseType;

/** Factory pattern: builds the right Enterprise subclass from its type. */
public final class EnterpriseFactory {
    private EnterpriseFactory() { }

    public static Enterprise create(EnterpriseType type) {
        return switch (type) {
            case PHARMACY -> new PharmacyEnterprise();
            case SUPPLIER -> new SupplierEnterprise();
        };
    }
}
