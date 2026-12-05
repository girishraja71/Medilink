package com.medilink.dao;

import com.medilink.model.Network;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class NetworkDAO extends BaseDAO<Network> {

    @Override protected String tableName() { return "network"; }

    @Override protected String baseSelect() { return "SELECT t.* FROM network t"; }

    @Override
    protected Network mapRow(ResultSet rs) throws SQLException {
        Network n = new Network();
        n.setId(rs.getInt("id"));
        n.setName(rs.getString("name"));
        n.setCreatedAt(getDateTime(rs, "created_at"));
        return n;
    }

    @Override
    public Network create(Network n) {
        n.setId(insert("create the network", "INSERT INTO network (name) VALUES (?)", n.getName()));
        return n;
    }

    @Override
    public boolean update(Network n) {
        return executeUpdate("update the network",
                "UPDATE network SET name = ? WHERE id = ?", n.getName(), n.getId()) > 0;
    }

    public Optional<Network> findByName(String name) {
        return queryOne("find the network", baseSelect() + " WHERE t.name = ?", name);
    }
}
