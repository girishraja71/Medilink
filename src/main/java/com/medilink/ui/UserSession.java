package com.medilink.ui;

import com.medilink.dao.EnterpriseDAO;
import com.medilink.dao.OrganizationDAO;
import com.medilink.model.UserAccount;
import com.medilink.model.enterprise.Enterprise;
import com.medilink.model.organization.Organization;

/** Who is logged in, plus their organization and enterprise (null for the System Admin). */
public final class UserSession {
    private final UserAccount user;
    private final Organization organization;
    private final Enterprise enterprise;

    private UserSession(UserAccount user, Organization organization, Enterprise enterprise) {
        this.user = user;
        this.organization = organization;
        this.enterprise = enterprise;
    }

    public static UserSession load(UserAccount user) {
        Organization org = null;
        Enterprise ent = null;
        if (user.getOrganizationId() != null) {
            org = new OrganizationDAO().findById(user.getOrganizationId()).orElse(null);
            if (org != null) {
                ent = new EnterpriseDAO().findById(org.getEnterpriseId()).orElse(null);
            }
        }
        return new UserSession(user, org, ent);
    }

    public UserAccount getUser() { return user; }
    public Organization getOrganization() { return organization; }
    public Enterprise getEnterprise() { return enterprise; }

    /** e.g. "Pharmacy Admin at CityCare Pharmacy" */
    public String describe() {
        String role = user.getRole().toString();
        return enterprise == null ? role : role + " at " + enterprise.getName();
    }
}
