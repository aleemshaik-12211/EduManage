package com.edumanage;

import com.edumanage.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifyRoundTripSucceeds() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash));
    }

    @Test
    void wrongPasswordIsRejected() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertFalse(PasswordUtil.verifyPassword("WrongPass!", hash));
        assertFalse(PasswordUtil.verifyPassword("", hash));
        assertFalse(PasswordUtil.verifyPassword(null, hash));
    }

    @Test
    void blankPasswordThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword("   "));
    }
}
