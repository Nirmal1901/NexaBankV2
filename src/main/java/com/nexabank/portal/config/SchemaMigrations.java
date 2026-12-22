package com.nexabank.portal.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Tables added after v3.0. Call after DatabaseManager.initializeSchema(). */
public class SchemaMigrations {
    private final DatabaseManager dbManager;

    public SchemaMigrations(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void apply() throws SQLException {
        try (Connection conn = dbManager.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS transactions (id VARCHAR(40) PRIMARY KEY, from_account VARCHAR(32) REFERENCES accounts(account_id), to_account VARCHAR(32), amount DECIMAL(18,2), fee DECIMAL(18,2), status VARCHAR(16), created_at TIMESTAMP)");
            stmt.execute("CREATE TABLE IF NOT EXISTS beneficiaries (id VARCHAR(40) PRIMARY KEY, owner_username VARCHAR(64) REFERENCES users(username), name VARCHAR(96), account_number VARCHAR(32))");
            stmt.execute("CREATE TABLE IF NOT EXISTS cards (card_id VARCHAR(40) PRIMARY KEY, owner_username VARCHAR(64) REFERENCES users(username), last4 VARCHAR(4), status VARCHAR(16), daily_limit DECIMAL(18,2))");
            stmt.execute("CREATE TABLE IF NOT EXISTS audit_log (id BIGINT AUTO_INCREMENT PRIMARY KEY, actor VARCHAR(64), action VARCHAR(48), detail VARCHAR(255), created_at TIMESTAMP)");
        }
    }
}
