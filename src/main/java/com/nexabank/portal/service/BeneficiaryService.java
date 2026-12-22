package com.nexabank.portal.service;

import com.nexabank.portal.exception.ValidationException;
import com.nexabank.portal.model.Beneficiary;
import com.nexabank.portal.repository.BeneficiaryRepository;
import java.util.List;
import java.util.UUID;

public class BeneficiaryService {
    private final BeneficiaryRepository beneficiaryRepository;
    private final AuditService auditService;

    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository, AuditService auditService) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.auditService = auditService;
    }

    public Beneficiary addBeneficiary(String owner, String name, String accountNumber) throws Exception {
        if (name == null || name.isBlank() || accountNumber == null || !accountNumber.matches("[A-Z0-9-]{6,32}")) {
            throw new ValidationException("Beneficiary name or account number is not valid");
        }
        Beneficiary b = new Beneficiary("BEN-" + UUID.randomUUID(), owner, name.trim(), accountNumber);
        beneficiaryRepository.add(b);
        auditService.record(owner, "BENEFICIARY_ADD", b.getId());
        return b;
    }

    public List<Beneficiary> listBeneficiaries(String owner) throws Exception {
        return beneficiaryRepository.findByOwner(owner);
    }

    public boolean removeBeneficiary(String owner, String id) throws Exception {
        boolean removed = beneficiaryRepository.remove(id, owner);
        if (removed) {
            auditService.record(owner, "BENEFICIARY_REMOVE", id);
        }
        return removed;
    }
}
