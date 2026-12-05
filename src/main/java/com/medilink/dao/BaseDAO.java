package com.medilink.dao;

import com.medilink.db.DBConnection;
import com.medilink.model.Identifiable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared JDBC plumbing. Subclasses only provide their table, their SELECT
 * (with the main table aliased as "t") and how to map a row to an object.
 * All queries use PreparedStatement, which prevents SQL injection.
 */
public abstract class BaseDAO<T extends Identifiable> implements GenericDAO<T> {

    protected abstract String tableName();

    /** SELECT ... FROM table t [JOIN ...] with no WHERE clause. */
    protected abstract String baseSelect();

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected Connection conn() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    @Override
    public Optional<T> findById(int id) {
        return queryOne("load the record", baseSelect() + " WHERE t.id = ?", id);
    }

    @Override
    public List<T> findAll() {
        return queryList("load the records", baseSelect() + " ORDER BY t.id");
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("delete the record", "DELETE FROM " + tableName() + " WHERE id = ?", id) > 0;
    }

    // ---------------------------------------------------------------- helpers

    protected List<T> queryList(String action, String sql, Object... params) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw DAOException.from(e, action);
        }
    }

    protected Optional<T> queryOne(String action, String sql, Object... params) {
        List<T> list = queryList(action, sql, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    protected int executeUpdate(String action, String sql, Object... params) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOException.from(e, action);
        }
    }

    /** Runs an INSERT and returns the generated id. */
    protected int insert(String action, String sql, Object... params) {
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
                throw new DAOException("Could not " + action + ": no id was returned.");
            }
        } catch (SQLException e) {
            throw DAOException.from(e, action);
        }
    }

    protected int count(String action, String sql, Object... params) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw DAOException.from(e, action);
        }
    }

    private void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (p instanceof Enum<?> en) {
                ps.setString(i + 1, en.name());
            } else if (p instanceof LocalDateTime ldt) {
                ps.setTimestamp(i + 1, Timestamp.valueOf(ldt));
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    protected static Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    protected static LocalDateTime getDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column);
        return ts == null ? null : ts.toLocalDateTime();
    }
}
