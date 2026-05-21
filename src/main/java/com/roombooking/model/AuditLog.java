package com.roombooking.model;

import java.time.LocalDateTime;

public class AuditLog {
    private int id;
    private String tableName;
    private String action; // INSERT, UPDATE, DELETE
    private int recordId;
    private Staff changedBy;
    private LocalDateTime changedAt;
    private String description;

    public AuditLog() {}

    public AuditLog(String tableName, String action, int recordId, Staff changedBy, String description) {
        this.tableName = tableName;
        this.action = action;
        this.recordId = recordId;
        this.changedBy = changedBy;
        this.description = description;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public Staff getChangedBy() { return changedBy; }
    public void setChangedBy(Staff changedBy) { this.changedBy = changedBy; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
