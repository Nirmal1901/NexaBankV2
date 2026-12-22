package com.nexabank.portal.util;

import com.nexabank.portal.model.Account;
import com.nexabank.portal.service.AccountService;
import com.nexabank.portal.service.LedgerService;
import java.util.List;

/** Renders statement text. It looks accounts and balances up itself, so util and service depend on each other. */
public class StatementFormatter {
    private final AccountService accountService;
    private final LedgerService ledgerService;

    public StatementFormatter(AccountService accountService, LedgerService ledgerService) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
    }

    public String render(String user, List<String> lines) throws Exception {
        StringBuilder sb = new StringBuilder(header(user));
        for (String line : lines) {
            sb.append(line).append('\n');
        }
        return sb.append(footer(user)).toString();
    }

    String header(String user) throws Exception {
        List<Account> accounts = accountService.getAccountsForUser(user);
        return "Statement for " + user + " (" + accounts.size() + " accounts)\n";
    }

    String footer(String user) throws Exception {
        StringBuilder sb = new StringBuilder("Closing balances:\n");
        for (Account a : accountService.getAccountsForUser(user)) {
            sb.append(a.getAccountId()).append(' ').append(ledgerService.balanceFor(a.getAccountId())).append('\n');
        }
        return sb.toString();
    }
}
