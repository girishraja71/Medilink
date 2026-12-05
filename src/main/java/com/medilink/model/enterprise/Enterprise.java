package com.medilink.model.enterprise;

import com.medilink.model.Identifiable;
import com.medilink.model.enums.EnterpriseType;
import com.medilink.model.enums.OrganizationType;

import java.util.List;

/** Base class for every enterprise in the ecosystem. */
public abstract class Enterprise implements Identifiable {
    private int id;
    private String name;
    private int networkId;

    protected Enterprise() { }

    /** Each subclass states what kind of enterprise it is. */
    public abstract EnterpriseType getType();

    /** Which organizations this kind of enterprise is allowed to contain. */
    public abstract List<OrganizationType> getSupportedOrganizationTypes();

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enterprise name is required.");
        }
        this.name = name.trim();
    }

    public int getNetworkId() { return networkId; }
    public void setNetworkId(int networkId) { this.networkId = networkId; }

    @Override
    public String toString() { return name; }
}
