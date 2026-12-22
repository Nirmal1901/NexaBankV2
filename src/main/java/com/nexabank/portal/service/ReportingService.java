package com.nexabank.portal.service;

import com.nexabank.portal.model.Transaction;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builds the monthly summary card. One method gathers every metric, which makes it the busiest function in the service layer. */
public class ReportingService {
    private final LedgerService ledgerService;
    private final SummaryMetrics metrics;

    public ReportingService(LedgerService ledgerService, SummaryMetrics metrics) {
        this.ledgerService = ledgerService;
        this.metrics = metrics;
    }

    public Map<String, Object> buildMonthlySummary(String accountId, int days) throws Exception {
        List<Transaction> txs = ledgerService.history(accountId);
        Map<String, Object> out = new LinkedHashMap<>();
        BigDecimal in = metrics.totalIn(txs, accountId);
        BigDecimal spent = metrics.totalOut(txs, accountId);
        BigDecimal burn = metrics.burnRate(spent, days);
        List<String> warnings = new ArrayList<>();

        out.put("transfers", metrics.transferCount(txs));
        out.put("moneyIn", in);
        out.put("moneyOut", spent);
        out.put("fees", metrics.feesPaid(txs, accountId));
        out.put("largest", metrics.largestTransfer(txs));
        out.put("smallest", metrics.smallestTransfer(txs));
        out.put("average", metrics.averageTransfer(txs));
        out.put("counterparties", metrics.distinctCounterparties(txs, accountId));
        out.put("topCounterparty", metrics.topCounterparty(txs, accountId));
        out.put("savingsRate", metrics.savingsRate(in, spent));
        out.put("burnPerDay", burn);
        out.put("runwayDays", metrics.runwayDays(ledgerService.balanceFor(accountId), burn));

        if (metrics.failedCount(txs) > 0) {
            warnings.add("Some transfers failed this period");
        }
        if (metrics.heldCount(txs) > 0) {
            warnings.add("Some transfers are held for review");
        }
        if (metrics.weekendShare(txs) > 0.5) {
            warnings.add("Most activity happened on weekends");
        }
        if (metrics.nightShare(txs) > 0.3) {
            warnings.add("A large share of activity happened at night");
        }
        if (metrics.savingsRate(in, spent) < 0) {
            warnings.add("Spending is higher than income");
        }
        out.put("warnings", warnings);
        return out;
    }
}
