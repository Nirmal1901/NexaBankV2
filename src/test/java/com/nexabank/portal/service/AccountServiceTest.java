package com.nexabank.portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexabank.portal.config.AppConfig;
import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.Account;
import com.nexabank.portal.model.TransferRequest;
import com.nexabank.portal.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountServiceTest {
    private AccountService accountService;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager dbManager = new DatabaseManager(new AppConfig());
        dbManager.initializeSchema();
        accountService = new AccountService(new AccountRepository(dbManager));
    }

    @Test
    void loadsSeededAccountsForAlice() throws Exception {
        List<Account> accounts = accountService.getAccountsForUser("alice");
        assertEquals(2, accounts.size());
    }

    @Test
    void acceptsValidTransferWithinBalance() throws Exception {
        TransferRequest req = new TransferRequest("ACC-1001", "ACC-1002", new BigDecimal("250.00"), "Savings");
        assertTrue(accountService.validateTransfer(req));
    }

    @Test
    void rejectsNegativeTransferAmount() throws Exception {
        TransferRequest req = new TransferRequest("ACC-1001", "ACC-1002", new BigDecimal("-10.00"), "Invalid");
        assertFalse(accountService.validateTransfer(req));
    }
}
