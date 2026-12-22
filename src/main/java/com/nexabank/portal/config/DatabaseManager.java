package com.nexabank.portal.config;

import com.nexabank.portal.util.CryptoUtil;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final AppConfig config;
    private final CryptoUtil cryptoUtil = new CryptoUtil();

    public DatabaseManager(AppConfig config) {
        this.config = config;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.getDbUrl(), config.getDbUser(), config.getDbPassword());
    }

    public void initializeSchema() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users (username VARCHAR(64) PRIMARY KEY, password_hash VARCHAR(255), role VARCHAR(32), email VARCHAR(128))");
            stmt.execute("CREATE TABLE IF NOT EXISTS accounts (account_id VARCHAR(32) PRIMARY KEY, owner_username VARCHAR(64), account_type VARCHAR(32), balance DECIMAL(18,2), active BOOLEAN)");
            try (PreparedStatement ps = conn.prepareStatement(
                    "MERGE INTO users KEY(username) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, "alice");
                ps.setString(2, cryptoUtil.hashPassword("password"));
                ps.setString(3, "USER");
                ps.setString(4, "alice@nexabank.local");
                ps.executeUpdate();

                ps.setString(1, "admin");
                ps.setString(2, cryptoUtil.hashPassword("password"));
                ps.setString(3, "ADMIN");
                ps.setString(4, "admin@nexabank.local");
                ps.executeUpdate();
            }
            stmt.execute("MERGE INTO accounts KEY(account_id) VALUES ('ACC-1001', 'alice', 'CHECKING', 15200.50, TRUE)");
            stmt.execute("MERGE INTO accounts KEY(account_id) VALUES ('ACC-1002', 'alice', 'SAVINGS', 48900.00, TRUE)");
        }
    }
}
