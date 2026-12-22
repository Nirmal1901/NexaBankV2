package com.nexabank.portal.service;

import com.nexabank.portal.model.Transaction;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Small pure helpers behind the monthly summary. */
public class SummaryMetrics {
    public BigDecimal totalIn(List<Transaction> txs, String acc) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : txs) { if (acc.equals(t.getToAccount())) { sum = sum.add(t.getAmount()); } }
        return sum;
    }

    public BigDecimal totalOut(List<Transaction> txs, String acc) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : txs) { if (acc.equals(t.getFromAccount())) { sum = sum.add(t.getAmount()); } }
        return sum;
    }

    public BigDecimal feesPaid(List<Transaction> txs, String acc) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : txs) { if (acc.equals(t.getFromAccount())) { sum = sum.add(t.getFee()); } }
        return sum;
    }

    public BigDecimal largestTransfer(List<Transaction> txs) {
        BigDecimal best = BigDecimal.ZERO;
        for (Transaction t : txs) { if (t.getAmount().compareTo(best) > 0) { best = t.getAmount(); } }
        return best;
    }

    public BigDecimal smallestTransfer(List<Transaction> txs) {
        BigDecimal best = null;
        for (Transaction t : txs) { if (best == null || t.getAmount().compareTo(best) < 0) { best = t.getAmount(); } }
        return best == null ? BigDecimal.ZERO : best;
    }

    public BigDecimal averageTransfer(List<Transaction> txs) {
        if (txs.isEmpty()) { return BigDecimal.ZERO; }
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : txs) { sum = sum.add(t.getAmount()); }
        return sum.divide(BigDecimal.valueOf(txs.size()), 2, RoundingMode.HALF_UP);
    }

    public int transferCount(List<Transaction> txs) {
        return txs.size();
    }

    public int distinctCounterparties(List<Transaction> txs, String acc) {
        Set<String> seen = new HashSet<>();
        for (Transaction t : txs) { seen.add(acc.equals(t.getFromAccount()) ? t.getToAccount() : t.getFromAccount()); }
        return seen.size();
    }

    public double weekendShare(List<Transaction> txs) {
        if (txs.isEmpty()) { return 0; }
        int n = 0;
        for (Transaction t : txs) {
            DayOfWeek d = t.getCreatedAt().atZone(ZoneOffset.UTC).getDayOfWeek();
            if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) { n++; }
        }
        return (double) n / txs.size();
    }

    public double nightShare(List<Transaction> txs) {
        if (txs.isEmpty()) { return 0; }
        int n = 0;
        for (Transaction t : txs) {
            int h = t.getCreatedAt().atZone(ZoneOffset.UTC).getHour();
            if (h < 6) { n++; }
        }
        return (double) n / txs.size();
    }

    public int failedCount(List<Transaction> txs) {
        int n = 0;
        for (Transaction t : txs) { if ("FAILED".equals(t.getStatus())) { n++; } }
        return n;
    }

    public int heldCount(List<Transaction> txs) {
        int n = 0;
        for (Transaction t : txs) { if ("HELD".equals(t.getStatus())) { n++; } }
        return n;
    }

    public double savingsRate(BigDecimal in, BigDecimal out) {
        return in.signum() == 0 ? 0 : in.subtract(out).divide(in, 4, RoundingMode.HALF_UP).doubleValue();
    }

    public BigDecimal burnRate(BigDecimal out, int days) {
        return days <= 0 ? BigDecimal.ZERO : out.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
    }

    public long runwayDays(BigDecimal balance, BigDecimal burn) {
        return burn.signum() == 0 ? -1 : balance.divide(burn, 0, RoundingMode.DOWN).longValue();
    }

    public String topCounterparty(List<Transaction> txs, String acc) {
        Map<String, Integer> counts = new HashMap<>();
        for (Transaction t : txs) { counts.merge(acc.equals(t.getFromAccount()) ? t.getToAccount() : t.getFromAccount(), 1, Integer::sum); }
        String best = "";
        int max = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) { if (e.getValue() > max) { max = e.getValue(); best = e.getKey(); } }
        return best;
    }
}
