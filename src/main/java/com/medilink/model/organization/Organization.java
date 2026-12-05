package com.medilink.model.organization;

import com.medilink.model.Identifiable;
import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;

import java.util.List;

/** Base class for a department inside an enterprise. */
public abstract class Organization implements Identifiable {
    private int id;
    private String name;
    private int enterpriseId;

    protected Organization() { }

    public abstract OrganizationType getType();

    /** Which roles a user in this organization may have. */
    public abstract List<RoleType> getSupportedRoles();

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Organization name is required.");
        }
        this.name = name.trim();
    }

    public int getEnterpriseId() { return enterpriseId; }
    public void setEnterpriseId(int enterpriseId) { this.enterpriseId = enterpriseId; }

    @Override
    public String toString() { return name; }
}
