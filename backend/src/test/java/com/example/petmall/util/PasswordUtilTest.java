package com.example.petmall.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {
    @Test
    void newSaltShouldBeRandomHexString() {
        String first = PasswordUtil.newSalt();
        String second = PasswordUtil.newSalt();

        assertEquals(32, first.length());
        assertEquals(32, second.length());
        assertNotEquals(first, second);
        assertTrue(first.matches("[0-9a-f]+"));
    }

    @Test
    void matchesShouldUseSaltedHash() {
        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.sha256("user1", salt);

        assertTrue(PasswordUtil.matches("user1", salt, hash));
        assertFalse(PasswordUtil.matches("user2", salt, hash));
        assertNotEquals(PasswordUtil.sha256("user1", PasswordUtil.newSalt()), hash);
    }
}