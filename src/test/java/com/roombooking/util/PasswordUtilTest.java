package com.roombooking.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void testHashAndVerify() {
        String password = "secretPassword123";
        String hashed = PasswordUtil.hash(password);
        
        assertNotNull(hashed);
        assertNotEquals(password, hashed);
        assertTrue(PasswordUtil.verify(password, hashed));
        assertFalse(PasswordUtil.verify("wrongPassword", hashed));
    }
}
