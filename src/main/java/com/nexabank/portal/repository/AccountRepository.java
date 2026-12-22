package com.nexabank.portal.repository;

import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.Account;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountRepository {
    private final DatabaseManager dbManager;

    public AccountRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Account> findByOwner(String username) throws Exception {
        List<Account> results = new ArrayList<>();
        String sql = "SELECT account_id, owner_username, account_type, balance, active FROM accounts WHERE owner_username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Account(
                            rs.getString("account_id"),
                            rs.getString("owner_username"),
                            rs.getString("account_type"),
                            rs.getBigDecimal("balance"),
                            rs.getBoolean("active")
                    ));
                }
            }
        }
        return results;
    }

    public Optional<Account> findById(String accountId) throws Exception {
        String sql = "SELECT account_id, owner_username, account_type, balance, active FROM accounts WHERE account_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Account(
                            rs.getString("account_id"),
                            rs.getString("owner_username"),
                            rs.getString("account_type"),
                            rs.getBigDecimal("balance"),
                            rs.getBoolean("active")
                    ));
                }
            }
        }
        return Optional.empty();
    }
}
