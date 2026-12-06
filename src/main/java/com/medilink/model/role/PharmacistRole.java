package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.PlaceholderWorkArea;

import javax.swing.JPanel;
import java.util.Set;

public class PharmacistRole extends Role {

    @Override
    public RoleType getRoleType() { return RoleType.PHARMACIST; }

    @Override
    public String getDescription() { return "Manages pharmacy stock, requests restocks and confirms deliveries."; }

    @Override
    public Set<RequestType> getHandledRequestTypes() { return Set.of(RequestType.DELIVERY_CONFIRMATION); }

    @Override
    public JPanel createWorkArea(UserSession session) { return new PlaceholderWorkArea(session); }
}
