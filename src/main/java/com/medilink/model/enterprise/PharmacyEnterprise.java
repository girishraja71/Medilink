package com.medilink.model.enterprise;

import com.medilink.model.enums.EnterpriseType;
import com.medilink.model.enums.OrganizationType;

import java.util.List;

/** Demand side: dispenses medicine to patients and orders restocks. */
public class PharmacyEnterprise extends Enterprise {

    @Override
    public EnterpriseType getType() { return EnterpriseType.PHARMACY; }

    @Override
    public List<OrganizationType> getSupportedOrganizationTypes() {
        return List.of(OrganizationType.DISPENSARY, OrganizationType.MANAGEMENT);
    }
}
