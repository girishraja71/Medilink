package com.medilink.dao;

import com.medilink.model.enterprise.Enterprise;
import com.medilink.model.enterprise.EnterpriseFactory;
import com.medilink.model.enums.EnterpriseType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EnterpriseDAO extends BaseDAO<Enterprise> {

    @Override protected String tableName() { return "enterprise"; }

    @Override protected String baseSelect() { return "SELECT t.* FROM enterprise t"; }

    @Override
    protected Enterprise mapRow(ResultSet rs) throws SQLException {
        Enterprise e = EnterpriseFactory.create(EnterpriseType.valueOf(rs.getString("type")));
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setNetworkId(rs.getInt("network_id"));
        return e;
    }

    @Override
    public Enterprise create(Enterprise e) {
        e.setId(insert("create the enterprise",
                "INSERT INTO enterprise (name, type, network_id) VALUES (?, ?, ?)",
                e.getName(), e.getType(), e.getNetworkId()));
        return e;
    }

    /** The type cannot change after creation, because organizations depend on it. */
    @Override
    public boolean update(Enterprise e) {
        return executeUpdate("update the enterprise",
                "UPDATE enterprise SET name = ?, network_id = ? WHERE id = ?",
                e.getName(), e.getNetworkId(), e.getId()) > 0;
    }

    public List<Enterprise> findByNetwork(int networkId) {
        return queryList("load enterprises", baseSelect() + " WHERE t.network_id = ? ORDER BY t.name", networkId);
    }

    public List<Enterprise> findByType(EnterpriseType type) {
        return queryList("load enterprises", baseSelect() + " WHERE t.type = ? ORDER BY t.name", type);
    }
}
