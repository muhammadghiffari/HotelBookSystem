package com.roombooking.dao;

import com.roombooking.model.AuditLog;
import com.roombooking.model.Staff;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuditDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuditDAO.class);

    public void log(AuditLog log) {
        String sql = "INSERT INTO audit_log (table_name, action, record_id, changed_by, description) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, log.getTableName());
            ps.setString(2, log.getAction());
            ps.setInt(3, log.getRecordId());
            if (log.getChangedBy() != null) {
                ps.setInt(4, log.getChangedBy().getId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, log.getDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error saving audit log", e);
            // We don't throw exception here to prevent business logic from failing due to logging error
        }
    }

    public List<AuditLog> findAll() {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name as staff_name FROM audit_log a " +
                     "LEFT JOIN staff s ON a.changed_by = s.id ORDER BY a.changed_at DESC";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                log.setTableName(rs.getString("table_name"));
                log.setAction(rs.getString("action"));
                log.setRecordId(rs.getInt("record_id"));
                log.setDescription(rs.getString("description"));
                Timestamp ca = rs.getTimestamp("changed_at");
                if (ca != null) log.setChangedAt(ca.toLocalDateTime());
                
                int staffId = rs.getInt("changed_by");
                if (!rs.wasNull()) {
                    Staff s = new Staff();
                    s.setId(staffId);
                    s.setName(rs.getString("staff_name"));
                    log.setChangedBy(s);
                }
                list.add(log);
            }
        } catch (SQLException e) {
            LOGGER.error("Error loading audit logs", e);
        }
        return list;
    }
}
