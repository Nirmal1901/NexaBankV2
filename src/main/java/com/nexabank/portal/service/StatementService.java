package com.nexabank.portal.service;

import com.nexabank.portal.model.Account;
import com.nexabank.portal.model.Transaction;
import com.nexabank.portal.util.StatementFormatter;
import java.util.ArrayList;
import java.util.List;

public class StatementService {
    private final AccountService accountService;
    private final LedgerService ledgerService;
    private final FeeCalculator feeCalculator;
    private final StatementFormatter formatter;

    public StatementService(AccountService accountService, LedgerService ledgerService, FeeCalculator feeCalculator, StatementFormatter formatter) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
        this.feeCalculator = feeCalculator;
        this.formatter = formatter;
    }

    public String monthlyStatement(String user) throws Exception {
        List<String> lines = new ArrayList<>();
        for (Account account : accountService.getAccountsForUser(user)) {
            for (Transaction tx : ledgerService.history(account.getAccountId())) {
                lines.add(tx.getFromAccount().equals(account.getAccountId()) ? formatDebit(tx, account) : formatCredit(tx, account));
            }
        }
        return formatter.render(user, lines);
    }

    String formatDebit(Transaction tx, Account account) {
        String fee = feeCalculator.isExempt(account.getAccountType()) ? "0.00" : tx.getFee().toPlainString();
        return tx.getCreatedAt() + " DEBIT  " + tx.getAmount().toPlainString() + " fee " + fee + " to " + tx.getToAccount();
    }

    String formatCredit(Transaction tx, Account account) {
        String fee = feeCalculator.isExempt(account.getAccountType()) ? "0.00" : tx.getFee().toPlainString();
        return tx.getCreatedAt() + " CREDIT " + tx.getAmount().toPlainString() + " fee " + fee + " from " + tx.getFromAccount();
    }
}
