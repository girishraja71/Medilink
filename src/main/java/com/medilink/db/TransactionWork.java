package com.medilink.db;

import java.sql.Connection;

/** A block of database work that must succeed or fail as one unit. */
@FunctionalInterface
public interface TransactionWork<R> {
    R execute(Connection connection) throws Exception;
}
