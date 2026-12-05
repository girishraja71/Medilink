package com.medilink.model.organization;

import com.medilink.model.enums.OrganizationType;

/** Factory pattern: builds the right Organization subclass from its type. */
public final class OrganizationFactory {
    private OrganizationFactory() { }

    public static Organization create(OrganizationType type) {
        return switch (type) {
            case DISPENSARY -> new DispensaryOrganization();
            case MANAGEMENT -> new ManagementOrganization();
            case ORDER_DESK -> new OrderDeskOrganization();
            case WAREHOUSE  -> new WarehouseOrganization();
        };
    }
}
