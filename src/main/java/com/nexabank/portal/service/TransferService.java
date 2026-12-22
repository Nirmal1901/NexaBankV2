package com.nexabank.portal.service;

import com.nexabank.portal.exception.InsufficientFundsException;
import com.nexabank.portal.model.Account;
import com.nexabank.portal.model.Transaction;
import com.nexabank.portal.model.TransferRequest;
import java.util.ArrayList;
import java.util.List;

/** The money-movement path: validate, fraud check, post to the ledger, audit, notify. */
public class TransferService {
    private final AccountService accountService;
    private final FraudCheckService fraudCheckService;
    private final LedgerService ledgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public TransferService(AccountService accountService, FraudCheckService fraudCheckService, LedgerService ledgerService,
                           AuditService auditService, NotificationService notificationService) {
        this.accountService = accountService;
        this.fraudCheckService = fraudCheckService;
        this.ledgerService = ledgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    public Transaction transfer(TransferRequest request, String actor) throws Exception {
        if (!accountService.validateTransfer(request)) {
            throw new InsufficientFundsException(request.getFromAccount());
        }
        fraudCheckService.assess(request);
        Transaction tx = ledgerService.post(request);
        auditService.record(actor, "TRANSFER", tx.getId());
        notificationService.sendTransferReceipt(actor, tx);
        return tx;
    }

    public List<Transaction> recentTransfers(String user) throws Exception {
        List<Transaction> all = new ArrayList<>();
        for (Account account : accountService.getAccountsForUser(user)) {
            all.addAll(ledgerService.history(account.getAccountId()));
        }
        return all;
    }
}
