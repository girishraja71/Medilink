package com.medilink.model.enterprise;

import com.medilink.model.enums.EnterpriseType;
import com.medilink.model.enums.OrganizationType;

import java.util.List;

/** Supply side: owns the medicine catalog and ships orders. */
public class SupplierEnterprise extends Enterprise {

    @Override
    public EnterpriseType getType() { return EnterpriseType.SUPPLIER; }

    @Override
    public List<OrganizationType> getSupportedOrganizationTypes() {
        return List.of(OrganizationType.ORDER_DESK, OrganizationType.WAREHOUSE);
    }
}
