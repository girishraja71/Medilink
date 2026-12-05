package com.medilink.model;

import com.medilink.model.enums.RoleType;
import com.medilink.model.role.Role;

import java.time.LocalDateTime;

public class UserAccount implements Identifiable {
    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private Role role;
    private Integer organizationId;      // null only for the System Admin
    private boolean active = true;
    private LocalDateTime createdAt;

    // Read-only display fields filled by joins in UserDAO
    private String organizationName;
    private Integer enterpriseId;

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public RoleType getRoleType() { return role == null ? null : role.getRoleType(); }

    public Integer getOrganizationId() { return organizationId; }
    public void setOrganizationId(Integer organizationId) { this.organizationId = organizationId; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public Integer getEnterpriseId() { return enterpriseId; }
    public void setEnterpriseId(Integer enterpriseId) { this.enterpriseId = enterpriseId; }

    @Override
    public String toString() { return fullName + " (" + username + ")"; }
}
