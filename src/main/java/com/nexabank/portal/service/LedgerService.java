package com.nexabank.portal.service;

import com.nexabank.portal.model.Account;
import com.nexabank.portal.model.Transaction;
import com.nexabank.portal.model.TransferRequest;
import com.nexabank.portal.repository.AccountRepository;
import com.nexabank.portal.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LedgerService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final FeeCalculator feeCalculator;

    public LedgerService(TransactionRepository transactionRepository, AccountRepository accountRepository, FeeCalculator feeCalculator) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.feeCalculator = feeCalculator;
    }

    public Transaction post(TransferRequest request) throws Exception {
        BigDecimal fee = feeCalculator.feeFor(request.getAmount());
        Transaction tx = new Transaction("TX-" + UUID.randomUUID(), request.getFromAccount(), request.getToAccount(),
                request.getAmount(), fee, "POSTED", Instant.now());
        transactionRepository.insert(tx);
        return tx;
    }

    public List<Transaction> history(String accountId) throws Exception {
        return transactionRepository.findByAccount(accountId);
    }

    public BigDecimal totalDebits(String accountId, Instant since) throws Exception {
        return transactionRepository.sumDebits(accountId, since);
    }

    public BigDecimal totalCredits(String accountId, Instant since) throws Exception {
        return transactionRepository.sumCredits(accountId, since);
    }

    public BigDecimal balanceFor(String accountId) throws Exception {
        Optional<Account> account = accountRepository.findById(accountId);
        return account.isPresent() ? account.get().getBalance() : BigDecimal.ZERO;
    }
}
