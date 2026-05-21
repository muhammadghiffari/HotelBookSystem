package com.roombooking.service;

import com.roombooking.dao.AuditDAO;
import com.roombooking.model.AuditLog;
import com.roombooking.model.Staff;
import java.util.List;

public class AuditService {
    private final AuditDAO auditDAO;

    public AuditService(AuditDAO auditDAO) {
        this.auditDAO = auditDAO;
    }

    public AuditService() {
        this(new AuditDAO());
    }

    public void log(String tableName, String action, int recordId, Staff changedBy, String description) {
        auditDAO.log(new AuditLog(tableName, action, recordId, changedBy, description));
    }

    public List<AuditLog> getAllLogs() {
        return auditDAO.findAll();
    }
}
