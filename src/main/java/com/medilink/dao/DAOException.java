package com.medilink.dao;

import java.sql.SQLException;

/**
 * Unchecked exception carrying a message that is safe to show the user.
 * The UI catches it and displays getMessage() in a dialog.
 */
public class DAOException extends RuntimeException {
    private static final long serialVersionUID = 1L;


    public DAOException(String message) { super(message); }

    public DAOException(String message, Throwable cause) { super(message, cause); }

    /** Translates MySQL error codes into plain-English messages. */
    public static DAOException from(SQLException e, String action) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String reason = switch (e.getErrorCode()) {
            case 1062 -> "a record with the same name or username already exists.";
            case 1451 -> "it is still used by other records (for example orders or stock).";
            case 1452 -> "it refers to a record that does not exist.";
            case 3819 -> "a value breaks a data rule (for example a negative quantity).";
            case 1406 -> "one of the values is too long.";
            case 1048 -> "a required value is missing.";
            default -> state.startsWith("08")
                    ? "the database is not reachable. Is the Docker container running?"
                    : e.getMessage();
        };
        return new DAOException("Could not " + action + ": " + reason, e);
    }
}
