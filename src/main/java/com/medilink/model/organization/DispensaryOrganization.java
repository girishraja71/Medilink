package com.medilink.model.organization;

import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;

import java.util.List;

/** Pharmacists who manage stock and dispense medicine. */
public class DispensaryOrganization extends Organization {

    @Override
    public OrganizationType getType() { return OrganizationType.DISPENSARY; }

    @Override
    public List<RoleType> getSupportedRoles() { return List.of(RoleType.PHARMACIST); }
}
