package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.ui.UserSession;
import com.medilink.ui.sysadmin.SystemAdminWorkArea;

import javax.swing.JPanel;
import java.util.Set;

public class SystemAdminRole extends Role {

    @Override
    public RoleType getRoleType() { return RoleType.SYSTEM_ADMIN; }

    @Override
    public String getDescription() { return "Manages networks, enterprises and enterprise admins."; }

    @Override
    public Set<RequestType> getHandledRequestTypes() { return Set.of(); }

    @Override
    public JPanel createWorkArea(UserSession session) { return new SystemAdminWorkArea(session); }
}
