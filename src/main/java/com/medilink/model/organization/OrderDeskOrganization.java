package com.medilink.model.organization;

import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;

import java.util.List;

/** Supplier staff who receive and approve orders. */
public class OrderDeskOrganization extends Organization {

    @Override
    public OrganizationType getType() { return OrganizationType.ORDER_DESK; }

    @Override
    public List<RoleType> getSupportedRoles() { return List.of(RoleType.SUPPLIER_ADMIN); }
}
