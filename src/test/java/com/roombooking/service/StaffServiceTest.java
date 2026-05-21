package com.roombooking.service;

import com.roombooking.dao.StaffDAO;
import com.roombooking.model.Staff;
import com.roombooking.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

    @Mock
    private StaffDAO staffDAO;

    private StaffService staffService;

    @BeforeEach
    void setUp() {
        staffService = new StaffService(staffDAO);
    }

    @Test
    void testLoginSuccess() {
        String user = "admin";
        String pass = "password123";
        Staff staff = new Staff();
        staff.setUsername(user);
        staff.setPasswordHash(PasswordUtil.hash(pass));

        when(staffDAO.findByUsername(user)).thenReturn(Optional.of(staff));

        Optional<Staff> result = staffService.login(user, pass);

        assertTrue(result.isPresent());
        assertEquals(user, result.get().getUsername());
    }

    @Test
    void testLoginInvalidPassword() {
        String user = "admin";
        String pass = "password123";
        Staff staff = new Staff();
        staff.setUsername(user);
        staff.setPasswordHash(PasswordUtil.hash("differentPassword"));

        when(staffDAO.findByUsername(user)).thenReturn(Optional.of(staff));

        Optional<Staff> result = staffService.login(user, pass);

        assertFalse(result.isPresent());
    }

    @Test
    void testLoginUserNotFound() {
        String user = "nonexistent";
        when(staffDAO.findByUsername(user)).thenReturn(Optional.empty());

        Optional<Staff> result = staffService.login(user, "anyPass");

        assertFalse(result.isPresent());
    }
}
