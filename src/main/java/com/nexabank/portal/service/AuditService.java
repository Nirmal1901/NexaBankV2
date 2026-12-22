package com.nexabank.portal.service;

import com.nexabank.portal.model.AuditEntry;
import com.nexabank.portal.repository.AuditRepository;
import java.time.Instant;
import java.util.List;

public class AuditService {
    private final AuditRepository auditRepository;
    private NotificationService notificationService;   // set after construction: the two services need each other

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void record(String actor, String action, String detail) throws Exception {
        auditRepository.append(new AuditEntry(actor, action, detail, Instant.now()));
    }

    public void recordAndNotify(String actor, String action, String detail) throws Exception {
        AuditEntry entry = new AuditEntry(actor, action, detail, Instant.now());
        auditRepository.append(entry);
        if (notificationService != null) {
            notificationService.notifyAuditEvent(entry);
        }
    }

    public List<AuditEntry> recentEntries(int limit) throws Exception {
        return auditRepository.recent(limit);
    }
}
