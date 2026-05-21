package com.roombooking.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void testIsEmail() {
        assertTrue(ValidationUtil.isEmail("test@example.com"));
        assertTrue(ValidationUtil.isEmail("user.name+tag@domain.co.uk"));
        assertFalse(ValidationUtil.isEmail("invalid-email"));
        assertFalse(ValidationUtil.isEmail("test@.com"));
        assertFalse(ValidationUtil.isEmail(null));
    }

    @Test
    void testIsPhone() {
        assertTrue(ValidationUtil.isPhone("08123456789"));
        assertTrue(ValidationUtil.isPhone("+628123456789"));
        assertTrue(ValidationUtil.isPhone("081 234 567 89")); // Should handle spaces
        assertFalse(ValidationUtil.isPhone("12345")); // Too short
        assertFalse(ValidationUtil.isPhone("abc1234567"));
        assertFalse(ValidationUtil.isPhone(null));
    }

    @Test
    void testNotEmpty() {
        assertTrue(ValidationUtil.notEmpty("content"));
        assertFalse(ValidationUtil.notEmpty(""));
        assertFalse(ValidationUtil.notEmpty("   "));
        assertFalse(ValidationUtil.notEmpty(null));
    }

    @Test
    void testIsPositive() {
        assertTrue(ValidationUtil.isPositive("10.5"));
        assertTrue(ValidationUtil.isPositive("1"));
        assertFalse(ValidationUtil.isPositive("0"));
        assertFalse(ValidationUtil.isPositive("-5"));
        assertFalse(ValidationUtil.isPositive("abc"));
        assertFalse(ValidationUtil.isPositive(null));
    }

    @Test
    void testValidateCustomer() {
        // Valid case
        assertNull(ValidationUtil.validateCustomer("John Doe", "08123456789", "john@example.com"));
        assertNull(ValidationUtil.validateCustomer("John Doe", null, null)); // Optional fields

        // Invalid name
        assertNotNull(ValidationUtil.validateCustomer("", "08123456789", "john@example.com"));

        // Invalid phone
        assertNotNull(ValidationUtil.validateCustomer("John Doe", "12345", "john@example.com"));

        // Invalid email
        assertNotNull(ValidationUtil.validateCustomer("John Doe", "08123456789", "invalid-email"));
    }
}
