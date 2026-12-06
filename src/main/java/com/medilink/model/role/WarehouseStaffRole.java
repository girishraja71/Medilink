package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.PlaceholderWorkArea;

import javax.swing.JPanel;
import java.util.Set;

public class WarehouseStaffRole extends Role {

    @Override
    public RoleType getRoleType() { return RoleType.WAREHOUSE_STAFF; }

    @Override
    public String getDescription() { return "Manages warehouse stock and ships orders."; }

    @Override
    public Set<RequestType> getHandledRequestTypes() { return Set.of(RequestType.FULFILLMENT); }

    @Override
    public JPanel createWorkArea(UserSession session) { return new PlaceholderWorkArea(session); }
}
