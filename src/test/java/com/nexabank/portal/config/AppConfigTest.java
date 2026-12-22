package com.nexabank.portal.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

class AppConfigTest {

    private static final Path APP_CONFIG_SOURCE =
            Paths.get("src/main/java/com/nexabank/portal/config/AppConfig.java");

    @Test
    void exposesTheConfiguredDatabaseAndRedirectDefaults() {
        AppConfig config = new AppConfig();
        assertEquals("jdbc:h2:mem:nexabank;DB_CLOSE_DELAY=-1", config.getDbUrl());
        assertEquals("sa", config.getDbUser());
        assertEquals("/var/nexabank/reports", config.getReportBaseDir());
        assertEquals("/bank/main.jsp", config.getDefaultRedirect());
    }

    @Test
    void sourceContainsNoLiteralPasswordOrApiKey() throws Exception {
        String source = Files.readString(APP_CONFIG_SOURCE, StandardCharsets.UTF_8);
        assertFalse(source.contains("5f4dcc3b5aa765d61d8327deb882cf99"), "MD5 password literal must not be present");
        assertFalse(source.contains("password123"), "plaintext password literal must not be present");
        assertFalse(source.contains("apiKey = \""), "hardcoded API key literal must not be present");
        assertFalse(source.contains("API_KEY = \""), "hardcoded API key literal must not be present");
        assertTrue(source.contains("NEXABANK_DB_PASSWORD"), "DB password must come from the environment");
        assertTrue(source.contains("NEXABANK_SERVICE_API_KEY"), "API key must come from the environment");
    }

    @Test
    void dbPasswordFallsBackToEmptyForInMemoryH2WhenEnvIsUnset() {
        String previous = System.getProperty("nexabank.db.password");
        System.clearProperty("nexabank.db.password");
        try {
            AppConfig config = new AppConfig();
            String password = config.getDbPassword();
            assertNotNull(password);
            if (System.getenv("NEXABANK_DB_PASSWORD") == null) {
                assertEquals("", password);
            } else {
                assertEquals(System.getenv("NEXABANK_DB_PASSWORD"), password);
            }
        } finally {
            if (previous != null) {
                System.setProperty("nexabank.db.password", previous);
            }
        }
    }

    @Test
    void dbPasswordReflectsEnvironmentVariableWhenSet() {
        String env = System.getenv("NEXABANK_DB_PASSWORD");
        if (env == null || env.trim().isEmpty()) {
            // Environment not provided in this run; the property fallback is covered elsewhere.
            return;
        }
        assertEquals(env, new AppConfig().getDbPassword());
    }

    @Test
    void serviceApiKeyReflectsEnvironmentVariableWhenSet() {
        String env = System.getenv("NEXABANK_SERVICE_API_KEY");
        if (env == null || env.trim().isEmpty()) {
            assertThrows(IllegalStateException.class, () -> new AppConfig().getServiceApiKey());
            return;
        }
        assertEquals(env, new AppConfig().getServiceApiKey());
    }

    @Test
    void databaseManagerStillConnectsAndSeedsTheSchema() throws Exception {
        DatabaseManager db = new DatabaseManager(new AppConfig());
        db.initializeSchema();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE username = 'alice'")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }
}
