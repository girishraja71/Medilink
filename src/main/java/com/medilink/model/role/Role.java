package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.ui.UserSession;

import javax.swing.JPanel;
import java.util.Set;

/**
 * Base class for every role. Each subclass builds its own work area, so the
 * main window opens the right screen without any if/else chain (polymorphism).
 */
public abstract class Role {

    public abstract RoleType getRoleType();

    public abstract String getDescription();

    /** Request types that show up in this role's inbox. */
    public abstract Set<RequestType> getHandledRequestTypes();

    /** The screen this role sees after logging in. */
    public abstract JPanel createWorkArea(UserSession session);

    public boolean isAdmin() { return getRoleType().isAdmin(); }

    public boolean canHandle(RequestType type) { return getHandledRequestTypes().contains(type); }

    @Override
    public String toString() { return getRoleType().getDisplayName(); }
}