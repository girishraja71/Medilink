package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.ui.UserSession;
import com.medilink.ui.pharmacy.PharmacyAdminWorkArea;

import javax.swing.JPanel;
import java.util.Set;

public class PharmacyAdminRole extends Role {

    @Override
    public RoleType getRoleType() { return RoleType.PHARMACY_ADMIN; }

    @Override
    public String getDescription() { return "Manages pharmacy staff and approves purchase requests."; }

    @Override
    public Set<RequestType> getHandledRequestTypes() { return Set.of(RequestType.PURCHASE_APPROVAL); }

    @Override
    public JPanel createWorkArea(UserSession session) { return new PharmacyAdminWorkArea(session); }
}
