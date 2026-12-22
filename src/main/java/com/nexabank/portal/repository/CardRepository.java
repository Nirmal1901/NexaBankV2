package com.nexabank.portal.repository;

import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.Card;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CardRepository extends BaseRepository {
    public CardRepository(DatabaseManager db) {
        super(db);
    }

    public List<Card> findByOwner(String owner) throws Exception {
        List<Card> results = new ArrayList<>();
        String sql = "SELECT card_id, owner_username, last4, status, daily_limit FROM cards WHERE owner_username = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clean(owner));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Card(rs.getString("card_id"), rs.getString("owner_username"), rs.getString("last4"), rs.getString("status"), rs.getBigDecimal("daily_limit")));
                }
            }
        }
        return results;
    }

    public boolean setStatus(String cardId, String owner, String status) throws Exception {
        String sql = "UPDATE cards SET status = ? WHERE card_id = ? AND owner_username = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, cardId);
            ps.setString(3, owner);
            return ps.executeUpdate() > 0;
        }
    }
}
