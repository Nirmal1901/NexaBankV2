package com.nexabank.portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nexabank.portal.config.AppConfig;
import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.config.SchemaMigrations;
import com.nexabank.portal.exception.ValidationException;
import com.nexabank.portal.model.Transaction;
import com.nexabank.portal.model.TransferRequest;
import com.nexabank.portal.repository.AccountRepository;
import com.nexabank.portal.repository.AuditRepository;
import com.nexabank.portal.repository.TransactionRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransferServiceTest {
    private TransferService transferService;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager db = new DatabaseManager(new AppConfig());
        db.initializeSchema();
        new SchemaMigrations(db).apply();
        AccountRepository accounts = new AccountRepository(db);
        TransactionRepository transactions = new TransactionRepository(db);
        AuditService audit = new AuditService(new AuditRepository(db));
        NotificationService notifications = new NotificationService(audit);
        audit.setNotificationService(notifications);
        transferService = new TransferService(new AccountService(accounts), new FraudCheckService(transactions, audit),
                new LedgerService(transactions, accounts, new FeeCalculator()), audit, notifications);
    }

    @Test
    void postsATransferAndChargesAFee() throws Exception {
        Transaction tx = transferService.transfer(new TransferRequest("ACC-1001", "ACC-1002", new BigDecimal("100"), "rent"), "alice");
        assertEquals("POSTED", tx.getStatus());
        assertEquals(new BigDecimal("1.00"), tx.getFee());
    }

    @Test
    void rejectsTransfersToTheSameAccount() {
        assertThrows(ValidationException.class,
                () -> transferService.transfer(new TransferRequest("ACC-1001", "ACC-1001", new BigDecimal("10"), "x"), "alice"));
    }
}
