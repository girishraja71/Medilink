package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.ui.UserSession;
import com.medilink.ui.supplier.SupplierAdminWorkArea;

import javax.swing.JPanel;
import java.util.Set;

public class SupplierAdminRole extends Role {

    @Override
    public RoleType getRoleType() { return RoleType.SUPPLIER_ADMIN; }

    @Override
    public String getDescription() { return "Manages the medicine catalog and accepts restock orders."; }

    @Override
    public Set<RequestType> getHandledRequestTypes() { return Set.of(RequestType.RESTOCK_ORDER); }

    @Override
    public JPanel createWorkArea(UserSession session) { return new SupplierAdminWorkArea(session); }
}
