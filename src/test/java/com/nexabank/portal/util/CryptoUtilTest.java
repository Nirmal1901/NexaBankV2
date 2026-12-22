package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CryptoUtilTest {

    private static final String MD5_OF_PASSWORD = "5f4dcc3b5aa765d61d8327deb882cf99";

    private final CryptoUtil cryptoUtil = new CryptoUtil();

    @Test
    void hashPasswordProducesPbkdf2Format() {
        String hash = cryptoUtil.hashPassword("password");
        assertNotNull(hash);
        assertTrue(hash.startsWith("pbkdf2$"), "hash should be prefixed with pbkdf2$");
        String[] parts = hash.split("\\$");
        assertEquals(4, parts.length, "pbkdf2$iterations$salt$hash");
        assertEquals("120000", parts[1]);
        assertFalse(parts[2].isEmpty());
        assertFalse(parts[3].isEmpty());
    }

    @Test
    void hashPasswordIsNotTheLegacyMd5Digest() {
        assertNotEquals(MD5_OF_PASSWORD, cryptoUtil.hashPassword("password"));
    }

    @Test
    void hashPasswordUsesAFreshSaltPerCall() {
        String first = cryptoUtil.hashPassword("password");
        String second = cryptoUtil.hashPassword("password");
        assertNotEquals(first, second, "same input must produce different hashes due to random salt");
    }

    @Test
    void hashPasswordHandlesEmptyAndUnicodeInput() {
        assertTrue(cryptoUtil.hashPassword("").startsWith("pbkdf2$"));
        assertTrue(cryptoUtil.hashPassword("pässwörd-✓").startsWith("pbkdf2$"));
    }
}
