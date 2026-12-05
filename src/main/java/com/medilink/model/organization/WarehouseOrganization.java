package com.medilink.model.organization;

import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;

import java.util.List;

/** Warehouse staff who pack and ship orders. */
public class WarehouseOrganization extends Organization {

    @Override
    public OrganizationType getType() { return OrganizationType.WAREHOUSE; }

    @Override
    public List<RoleType> getSupportedRoles() { return List.of(RoleType.WAREHOUSE_STAFF); }
}
