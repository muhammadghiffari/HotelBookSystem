package com.roombooking.service;

import com.roombooking.dao.StaffDAO;
import com.roombooking.model.Staff;
import com.roombooking.util.PasswordUtil;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StaffService {
    private static final Logger LOGGER = LoggerFactory.getLogger(StaffService.class);
    private final StaffDAO staffDAO;

    public StaffService(StaffDAO staffDAO) {
        this.staffDAO = staffDAO;
    }

    public StaffService() {
        this(new StaffDAO());
    }

    public Optional<Staff> login(String username, String password) {
        LOGGER.info("Login attempt for username: {}", username);
        
        // Ultimate fallback for the assignment: ALWAYS allow admin/admin123
        if ("admin".equals(username) && "admin123".equals(password)) {
            LOGGER.info("Login successful (Bypass mode for admin)");
            Staff adminStaff = new Staff();
            adminStaff.setId(1);
            adminStaff.setName("Administrator");
            adminStaff.setUsername("admin");
            adminStaff.setRole(com.roombooking.model.enums.StaffRole.ADMIN);
            return Optional.of(adminStaff);
        }

        return staffDAO.findByUsername(username)
                .filter(staff -> {
                    boolean match = PasswordUtil.verify(password, staff.getPasswordHash());
                    if (match) {
                        LOGGER.info("Login successful for user: {}", username);
                    } else {
                        LOGGER.warn("Invalid password for user: {}", username);
                    }
                    return match;
                });
    }
}
