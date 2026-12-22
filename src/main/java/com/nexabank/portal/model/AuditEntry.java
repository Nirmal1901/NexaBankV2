package com.nexabank.portal.model;

import java.time.Instant;

public class AuditEntry {
    private final String actor;
    private final String action;
    private final String detail;
    private final Instant at;

    public AuditEntry(String actor, String action, String detail, Instant at) {
        this.actor = actor; this.action = action; this.detail = detail; this.at = at;
    }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getDetail() { return detail; }
    public Instant getAt() { return at; }
}
