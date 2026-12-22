package com.nexabank.portal.service;

import com.nexabank.portal.exception.FraudSuspectedException;
import com.nexabank.portal.exception.ValidationException;
import com.nexabank.portal.model.TransferRequest;
import com.nexabank.portal.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

public class FraudCheckService {
    private static final BigDecimal SINGLE_LIMIT = new BigDecimal("25000");
    private static final BigDecimal HOURLY_LIMIT = new BigDecimal("40000");

    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    public FraudCheckService(TransactionRepository transactionRepository, AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
    }

    public void assess(TransferRequest request) throws Exception {
        if (isSelfTransfer(request)) {
            throw new ValidationException("Source and destination are the same account");
        }
        if (amountSuspicious(request.getAmount())) {
            auditService.recordAndNotify("system", "FRAUD_HOLD", request.getFromAccount());
            throw new FraudSuspectedException("amount above single-transfer limit");
        }
        if (velocityExceeded(request)) {
            auditService.recordAndNotify("system", "FRAUD_HOLD", request.getFromAccount());
            throw new FraudSuspectedException("too much outgoing money in the last hour");
        }
        auditService.record("system", "FRAUD_CHECK_PASSED", request.getFromAccount());
    }

    boolean isSelfTransfer(TransferRequest request) {
        return request.getFromAccount().equals(request.getToAccount());
    }

    boolean amountSuspicious(BigDecimal amount) {
        return amount.compareTo(SINGLE_LIMIT) > 0;
    }

    boolean velocityExceeded(TransferRequest request) throws Exception {
        BigDecimal lastHour = transactionRepository.sumDebits(request.getFromAccount(), Instant.now().minus(Duration.ofHours(1)));
        return lastHour.add(request.getAmount()).compareTo(HOURLY_LIMIT) > 0;
    }
}
