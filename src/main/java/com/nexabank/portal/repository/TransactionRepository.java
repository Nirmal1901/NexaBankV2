package com.nexabank.portal.repository;

import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.Transaction;
import com.nexabank.portal.service.FeeCalculator;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository extends BaseRepository {
    private final FeeCalculator feeCalculator = new FeeCalculator();

    public TransactionRepository(DatabaseManager db) {
        super(db);
    }

    public void insert(Transaction t) throws Exception {
        String sql = "INSERT INTO transactions (id, from_account, to_account, amount, fee, status, created_at) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getFromAccount());
            ps.setString(3, t.getToAccount());
            ps.setBigDecimal(4, t.getAmount());
            ps.setBigDecimal(5, t.getFee());
            ps.setString(6, t.getStatus());
            ps.setTimestamp(7, Timestamp.from(t.getCreatedAt()));
            ps.executeUpdate();
        }
    }

    public List<Transaction> findByAccount(String accountId) throws Exception {
        List<Transaction> out = new ArrayList<>();
        String sql = "SELECT id, from_account, to_account, amount, fee, status, created_at FROM transactions WHERE from_account = ? OR to_account = ? ORDER BY created_at DESC";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            ps.setString(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
        }
        return out;
    }

    public BigDecimal sumDebits(String accountId, Instant since) throws Exception {
        return sum("SELECT COALESCE(SUM(amount + fee), 0) FROM transactions WHERE from_account = ? AND created_at >= ?", accountId, since);
    }

    public BigDecimal sumCredits(String accountId, Instant since) throws Exception {
        return sum("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE to_account = ? AND created_at >= ?", accountId, since);
    }

    /** Re-prices a stored transaction with today's fee table (note: the repository reaches up into the service layer). */
    public BigDecimal repriceFee(Transaction t) {
        return feeCalculator.feeFor(t.getAmount());
    }

    private BigDecimal sum(String sql, String accountId, Instant since) throws Exception {
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            ps.setTimestamp(2, Timestamp.from(since));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    private Transaction map(ResultSet rs) throws Exception {
        return new Transaction(rs.getString("id"), rs.getString("from_account"), rs.getString("to_account"),
                rs.getBigDecimal("amount"), rs.getBigDecimal("fee"), rs.getString("status"), rs.getTimestamp("created_at").toInstant());
    }
}
