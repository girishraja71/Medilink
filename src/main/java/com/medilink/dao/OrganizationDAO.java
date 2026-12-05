package com.medilink.dao;

import com.medilink.model.enums.OrganizationType;
import com.medilink.model.organization.Organization;
import com.medilink.model.organization.OrganizationFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrganizationDAO extends BaseDAO<Organization> {

    @Override protected String tableName() { return "organization"; }

    @Override protected String baseSelect() { return "SELECT t.* FROM organization t"; }

    @Override
    protected Organization mapRow(ResultSet rs) throws SQLException {
        Organization o = OrganizationFactory.create(OrganizationType.valueOf(rs.getString("type")));
        o.setId(rs.getInt("id"));
        o.setName(rs.getString("name"));
        o.setEnterpriseId(rs.getInt("enterprise_id"));
        return o;
    }

    @Override
    public Organization create(Organization o) {
        o.setId(insert("create the organization",
                "INSERT INTO organization (name, type, enterprise_id) VALUES (?, ?, ?)",
                o.getName(), o.getType(), o.getEnterpriseId()));
        return o;
    }

    @Override
    public boolean update(Organization o) {
        return executeUpdate("update the organization",
                "UPDATE organization SET name = ? WHERE id = ?", o.getName(), o.getId()) > 0;
    }

    public List<Organization> findByEnterprise(int enterpriseId) {
        return queryList("load organizations",
                baseSelect() + " WHERE t.enterprise_id = ? ORDER BY t.name", enterpriseId);
    }

    /** Used to route work requests, e.g. "the Warehouse of supplier #2". */
    public Optional<Organization> findByEnterpriseAndType(int enterpriseId, OrganizationType type) {
        return queryOne("find the organization",
                baseSelect() + " WHERE t.enterprise_id = ? AND t.type = ?", enterpriseId, type);
    }
}
