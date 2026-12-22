package com.nexabank.portal.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final AppConfig config;

    public DatabaseManager(AppConfig config) {
        this.config = config;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.getDbUrl(), config.getDbUser(), config.getDbPassword());
    }

    public void initializeSchema() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users (username VARCHAR(64) PRIMARY KEY, password_hash VARCHAR(128), role VARCHAR(32), email VARCHAR(128))");
            stmt.execute("CREATE TABLE IF NOT EXISTS accounts (account_id VARCHAR(32) PRIMARY KEY, owner_username VARCHAR(64), account_type VARCHAR(32), balance DECIMAL(18,2), active BOOLEAN)");
            stmt.execute("MERGE INTO users KEY(username) VALUES ('alice', '5f4dcc3b5aa765d61d8327deb882cf99', 'USER', 'alice@nexabank.local')");
            stmt.execute("MERGE INTO users KEY(username) VALUES ('admin', '21232f297a57a5a743894a0e4a801fc3', 'ADMIN', 'admin@nexabank.local')");
            stmt.execute("MERGE INTO accounts KEY(account_id) VALUES ('ACC-1001', 'alice', 'CHECKING', 15200.50, TRUE)");
            stmt.execute("MERGE INTO accounts KEY(account_id) VALUES ('ACC-1002', 'alice', 'SAVINGS', 48900.00, TRUE)");
        }
    }
}
