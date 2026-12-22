package com.nexabank.portal.repository;

import com.nexabank.portal.config.DatabaseManager;
import java.sql.Connection;
import java.sql.SQLException;

/** Shared plumbing for the repositories added after v3.0. */
public abstract class BaseRepository {
    protected final DatabaseManager db;

    protected BaseRepository(DatabaseManager db) {
        this.db = db;
    }

    protected Connection open() throws SQLException {
        return db.getConnection();
    }

    protected static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
