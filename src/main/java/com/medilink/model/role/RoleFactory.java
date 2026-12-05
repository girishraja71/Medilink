package com.medilink.model.role;

import com.medilink.model.enums.RoleType;

/** Factory pattern: turns the role stored in the database into a Role object. */
public final class RoleFactory {
    private RoleFactory() { }

    public static Role create(RoleType type) {
        return switch (type) {
            case SYSTEM_ADMIN    -> new SystemAdminRole();
            case PHARMACY_ADMIN  -> new PharmacyAdminRole();
            case SUPPLIER_ADMIN  -> new SupplierAdminRole();
            case PHARMACIST      -> new PharmacistRole();
            case WAREHOUSE_STAFF -> new WarehouseStaffRole();
        };
    }

    public static Role fromDatabase(String value) {
        return create(RoleType.valueOf(value));
    }
}
