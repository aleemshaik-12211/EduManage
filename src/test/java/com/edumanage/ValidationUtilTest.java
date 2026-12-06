package com.edumanage;

import com.edumanage.util.ValidationUtil;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void validatesEmailsAndPhones() {
        assertTrue(ValidationUtil.isValidEmail("student.name@edumanage.edu"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail(null));

        assertTrue(ValidationUtil.isValidPhone("+1-555-0199"));
        assertFalse(ValidationUtil.isValidPhone("123"));
        assertFalse(ValidationUtil.isValidPhone("abc-phone"));
    }

    @Test
    void parsesDatesNumbersAndEnums() {
        assertNotNull(ValidationUtil.parseDateOrNull("2026-12-01"));
        assertNull(ValidationUtil.parseDateOrNull("not-a-date"));

        assertEquals(42, ValidationUtil.parseIntOrNull(" 42 "));
        assertNull(ValidationUtil.parseIntOrNull("abc"));

        assertTrue(ValidationUtil.isValidEnum("active", Set.of("ACTIVE", "INACTIVE")));
        assertFalse(ValidationUtil.isValidEnum("UNKNOWN", Set.of("ACTIVE", "INACTIVE")));
    }
}
