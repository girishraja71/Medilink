package com.medilink.model.role;

import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;

import java.util.Set;

/**
 * Base class for every role. Subclasses describe what the role is allowed
 * to handle. In the UI phase each role will also override
 * createWorkArea(...) so the login screen can open the right panel
 * without any if/else chain (polymorphism).
 */
public abstract class Role {

    public abstract RoleType getRoleType();

    public abstract String getDescription();

    /** Request types that show up in this role's inbox. */
    public abstract Set<RequestType> getHandledRequestTypes();

    public boolean isAdmin() { return getRoleType().isAdmin(); }

    public boolean canHandle(RequestType type) { return getHandledRequestTypes().contains(type); }

    @Override
    public String toString() { return getRoleType().getDisplayName(); }
}
