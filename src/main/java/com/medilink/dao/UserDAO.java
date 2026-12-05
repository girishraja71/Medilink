package com.medilink.dao;

import com.medilink.model.UserAccount;
import com.medilink.model.role.RoleFactory;
import com.medilink.util.PasswordUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDAO extends BaseDAO<UserAccount> {

    @Override protected String tableName() { return "user_account"; }

    @Override
    protected String baseSelect() {
        return "SELECT t.*, o.name AS organization_name, o.enterprise_id AS enterprise_id "
             + "FROM user_account t LEFT JOIN organization o ON t.organization_id = o.id";
    }

    @Override
    protected UserAccount mapRow(ResultSet rs) throws SQLException {
        UserAccount u = new UserAccount();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setRole(RoleFactory.fromDatabase(rs.getString("role")));
        u.setOrganizationId(getNullableInt(rs, "organization_id"));
        u.setActive(rs.getBoolean("active"));
        u.setCreatedAt(getDateTime(rs, "created_at"));
        u.setOrganizationName(rs.getString("organization_name"));
        u.setEnterpriseId(getNullableInt(rs, "enterprise_id"));
        return u;
    }

    /** Expects user.getPasswordHash() to be set, e.g. with PasswordUtil.hash(raw). */
    @Override
    public UserAccount create(UserAccount u) {
        if (u.getPasswordHash() == null) throw new DAOException("Could not create the user: password is missing.");
        u.setId(insert("create the user",
                "INSERT INTO user_account (username, password_hash, full_name, email, role, organization_id, active) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                u.getUsername(), u.getPasswordHash(), u.getFullName(), u.getEmail(),
                u.getRoleType(), u.getOrganizationId(), u.isActive()));
        return u;
    }

    /** Updates profile fields only; use updatePassword to change the password. */
    @Override
    public boolean update(UserAccount u) {
        return executeUpdate("update the user",
                "UPDATE user_account SET username = ?, full_name = ?, email = ?, role = ?, "
              + "organization_id = ?, active = ? WHERE id = ?",
                u.getUsername(), u.getFullName(), u.getEmail(), u.getRoleType(),
                u.getOrganizationId(), u.isActive(), u.getId()) > 0;
    }

    public boolean updatePassword(int userId, String rawPassword) {
        return executeUpdate("change the password",
                "UPDATE user_account SET password_hash = ? WHERE id = ?",
                PasswordUtil.hash(rawPassword), userId) > 0;
    }

    public Optional<UserAccount> findByUsername(String username) {
        return queryOne("find the user", baseSelect() + " WHERE t.username = ?", username);
    }

    /** Returns the user only if the account is active and the password matches. */
    public Optional<UserAccount> authenticate(String username, String rawPassword) {
        return findByUsername(username)
                .filter(UserAccount::isActive)
                .filter(u -> PasswordUtil.matches(rawPassword, u.getPasswordHash()));
    }

    public boolean usernameExists(String username) {
        return count("check the username",
                "SELECT COUNT(*) FROM user_account WHERE username = ?", username) > 0;
    }

    public List<UserAccount> findByOrganization(int organizationId) {
        return queryList("load users",
                baseSelect() + " WHERE t.organization_id = ? ORDER BY t.full_name", organizationId);
    }

    public List<UserAccount> findByEnterprise(int enterpriseId) {
        return queryList("load users",
                baseSelect() + " WHERE o.enterprise_id = ? ORDER BY t.full_name", enterpriseId);
    }
}
