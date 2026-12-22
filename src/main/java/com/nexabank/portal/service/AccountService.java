package com.nexabank.portal.service;

import com.nexabank.portal.model.Account;
import com.nexabank.portal.model.TransferRequest;
import com.nexabank.portal.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<Account> getAccountsForUser(String username) throws Exception {
        return accountRepository.findByOwner(username);
    }

    public boolean validateTransfer(TransferRequest request) throws Exception {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        Optional<Account> source = accountRepository.findById(request.getFromAccount());
        return source.isPresent() && source.get().getBalance().compareTo(request.getAmount()) >= 0;
    }
}
