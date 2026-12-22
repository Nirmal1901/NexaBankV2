package com.nexabank.portal.config;

import com.nexabank.portal.repository.AccountRepository;
import com.nexabank.portal.repository.AuditRepository;
import com.nexabank.portal.repository.BeneficiaryRepository;
import com.nexabank.portal.repository.CardRepository;
import com.nexabank.portal.repository.TransactionRepository;
import com.nexabank.portal.service.AccountService;
import com.nexabank.portal.service.AuditService;
import com.nexabank.portal.service.BeneficiaryService;
import com.nexabank.portal.service.CardService;
import com.nexabank.portal.service.FeeCalculator;
import com.nexabank.portal.service.FraudCheckService;
import com.nexabank.portal.service.LedgerService;
import com.nexabank.portal.service.NotificationService;
import com.nexabank.portal.service.ReportingService;
import com.nexabank.portal.service.StatementService;
import com.nexabank.portal.service.SummaryMetrics;
import com.nexabank.portal.service.TransferService;
import com.nexabank.portal.util.StatementFormatter;

/** Builds the object graph for the servlets added after v3.0. */
public class ServiceRegistry {
    private static ServiceRegistry instance;

    public final DatabaseManager database;
    public final AccountService accountService;
    public final TransferService transferService;
    public final BeneficiaryService beneficiaryService;
    public final CardService cardService;
    public final StatementService statementService;
    public final ReportingService reportingService;
    public final AuditService auditService;

    private ServiceRegistry() throws Exception {
        database = new DatabaseManager(new AppConfig());
        database.initializeSchema();
        new SchemaMigrations(database).apply();

        FeeCalculator fees = new FeeCalculator();
        AccountRepository accounts = new AccountRepository(database);
        TransactionRepository transactions = new TransactionRepository(database);
        accountService = new AccountService(accounts);
        auditService = new AuditService(new AuditRepository(database));
        NotificationService notifications = new NotificationService(auditService);
        auditService.setNotificationService(notifications);
        LedgerService ledger = new LedgerService(transactions, accounts, fees);
        transferService = new TransferService(accountService, new FraudCheckService(transactions, auditService), ledger, auditService, notifications);
        beneficiaryService = new BeneficiaryService(new BeneficiaryRepository(database), auditService);
        cardService = new CardService(new CardRepository(database), auditService);
        statementService = new StatementService(accountService, ledger, fees, new StatementFormatter(accountService, ledger));
        reportingService = new ReportingService(ledger, new SummaryMetrics());
    }

    public static synchronized ServiceRegistry get() throws Exception {
        if (instance == null) {
            instance = new ServiceRegistry();
        }
        return instance;
    }
}
