package com.nexabank.portal.repository;

import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.Beneficiary;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BeneficiaryRepository extends BaseRepository {
    public BeneficiaryRepository(DatabaseManager db) {
        super(db);
    }

    public void add(Beneficiary b) throws Exception {
        String sql = "INSERT INTO beneficiaries (id, owner_username, name, account_number) VALUES (?,?,?,?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getId());
            ps.setString(2, b.getOwner());
            ps.setString(3, b.getName());
            ps.setString(4, b.getAccountNumber());
            ps.executeUpdate();
        }
    }

    public List<Beneficiary> findByOwner(String owner) throws Exception {
        List<Beneficiary> results = new ArrayList<>();
        String sql = "SELECT id, owner_username, name, account_number FROM beneficiaries WHERE owner_username = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clean(owner));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Beneficiary(rs.getString("id"), rs.getString("owner_username"), rs.getString("name"), rs.getString("account_number")));
                }
            }
        }
        return results;
    }

    public boolean remove(String id, String owner) throws Exception {
        String sql = "DELETE FROM beneficiaries WHERE id = ? AND owner_username = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, owner);
            return ps.executeUpdate() > 0;
        }
    }
}
