package com.medilink.db;

import com.medilink.dao.DAOException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton that owns the application's single JDBC connection.
 * Settings come from src/main/resources/db.properties and can be
 * overridden with -Ddb.url=..., -Ddb.user=..., -Ddb.password=...
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/medilink?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static volatile DBConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DBConnection() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            System.err.println("Could not read db.properties, using defaults: " + e.getMessage());
        }
        url = System.getProperty("db.url", props.getProperty("db.url", DEFAULT_URL));
        user = System.getProperty("db.user", props.getProperty("db.user", "medilink"));
        password = System.getProperty("db.password", props.getProperty("db.password", "medilink123"));
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) instance = new DBConnection();
            }
        }
        return instance;
    }

    /** Returns the open connection, reconnecting if it was closed or dropped. */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    /** Quick check used at start-up to show a friendly message if Docker is not running. */
    public boolean testConnection() {
        try {
            return getConnection().isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Runs several DAO calls as one transaction: either all changes are
     * committed, or everything is rolled back.
     */
    public synchronized <R> R inTransaction(TransactionWork<R> work) {
        Connection c;
        try {
            c = getConnection();
            c.setAutoCommit(false);
        } catch (SQLException e) {
            throw DAOException.from(e, "start a transaction");
        }
        try {
            R result = work.execute(c);
            c.commit();
            return result;
        } catch (Exception e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            if (e instanceof RuntimeException re) throw re;
            if (e instanceof SQLException se) throw DAOException.from(se, "complete the operation");
            throw new DAOException("The operation failed: " + e.getMessage(), e);
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }

    public synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {
        } finally {
            connection = null;
        }
    }
}
