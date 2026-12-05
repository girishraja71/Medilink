package com.medilink.model.organization;

import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;

import java.util.List;

/** Pharmacy managers who approve purchases. */
public class ManagementOrganization extends Organization {

    @Override
    public OrganizationType getType() { return OrganizationType.MANAGEMENT; }

    @Override
    public List<RoleType> getSupportedRoles() { return List.of(RoleType.PHARMACY_ADMIN); }
}
