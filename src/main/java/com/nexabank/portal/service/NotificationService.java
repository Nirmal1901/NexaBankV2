package com.nexabank.portal.service;

import com.nexabank.portal.model.AuditEntry;
import com.nexabank.portal.model.Transaction;

public class NotificationService {
    private final AuditService auditService;

    public NotificationService(AuditService auditService) {
        this.auditService = auditService;
    }

    public void sendTransferReceipt(String user, Transaction tx) throws Exception {
        send("email", user, "Transfer " + tx.getId() + " of " + tx.getAmount() + " is " + tx.getStatus());
    }

    public void notifyAuditEvent(AuditEntry entry) throws Exception {
        if ("FRAUD_HOLD".equals(entry.getAction()) || "CARD_FREEZE".equals(entry.getAction())) {
            send("sms", entry.getActor(), "Security event: " + entry.getAction());
        }
    }

    public void send(String channel, String to, String message) throws Exception {
        // Delivery is stubbed in the lab; the send itself is audited.
        auditService.record("system", "NOTIFY_" + channel.toUpperCase(), to + ": " + message.length() + " chars");
    }
}
