package com.medilink.ui.sysadmin;

import com.medilink.ui.UserSession;
import com.medilink.ui.components.SidebarWorkArea;

/** Everything the System Admin manages: the ecosystem's structure and its admins. */
public class SystemAdminWorkArea extends SidebarWorkArea {

    public SystemAdminWorkArea(UserSession session) {
        super(session);
        addPage("Overview", new SystemOverviewPanel());
        addPage("Networks", new NetworkPanel(session));
        addPage("Enterprises", new EnterprisePanel(session));
        addPage("Enterprise admins", new EnterpriseAdminPanel(session));
        start();
    }
}
