package com.roombooking.dao;

import com.roombooking.model.Staff;
import com.roombooking.model.enums.StaffRole;
import java.sql.*;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StaffDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(StaffDAO.class);

    public Optional<Staff> findByUsername(String username) {
        String sql = "SELECT id, name, username, password_hash, role, is_active, created_at " +
                     "FROM staff WHERE username=? AND is_active=true";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Staff s = new Staff();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setUsername(rs.getString("username"));
                    s.setPasswordHash(rs.getString("password_hash"));
                    s.setRole(StaffRole.valueOf(rs.getString("role")));
                    s.setActive(rs.getBoolean("is_active"));
                    Timestamp ca = rs.getTimestamp("created_at");
                    if (ca != null) s.setCreatedAt(ca.toLocalDateTime());
                    LOGGER.debug("Staff found for username: {}", username);
                    return Optional.of(s);
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding staff by username: {}", username, e);
            throw new RuntimeException("Error finding staff", e);
        }
        LOGGER.warn("No active staff found for username: {}", username);
        return Optional.empty();
    }
}
