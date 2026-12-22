package com.nexabank.portal.repository;

import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.AuditEntry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AuditRepository extends BaseRepository {
    public AuditRepository(DatabaseManager db) {
        super(db);
    }

    public void append(AuditEntry e) throws Exception {
        String sql = "INSERT INTO audit_log (actor, action, detail, created_at) VALUES (?,?,?,?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getActor());
            ps.setString(2, e.getAction());
            ps.setString(3, e.getDetail());
            ps.setTimestamp(4, Timestamp.from(e.getAt()));
            ps.executeUpdate();
        }
    }

    public List<AuditEntry> recent(int limit) throws Exception {
        List<AuditEntry> out = new ArrayList<>();
        String sql = "SELECT actor, action, detail, created_at FROM audit_log ORDER BY id DESC LIMIT ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, Math.min(limit, 200)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new AuditEntry(rs.getString("actor"), rs.getString("action"), rs.getString("detail"), rs.getTimestamp("created_at").toInstant()));
                }
            }
        }
        return out;
    }
}
