package com.nexabank.portal.config;

public class AppConfig {
    private static final String DB_URL = "jdbc:h2:mem:nexabank;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String REPORT_BASE_DIR = "/var/nexabank/reports";
    private static final String DEFAULT_REDIRECT = "/bank/main.jsp";

    public String getDbUrl() { return DB_URL; }
    public String getDbUser() { return DB_USER; }

    public String getDbPassword() {
        String value = System.getenv("NEXABANK_DB_PASSWORD");
        if (value == null || value.trim().isEmpty()) {
            value = System.getProperty("nexabank.db.password");
        }
        if (value == null || value.trim().isEmpty()) {
            // H2 in-memory database accepts an empty password; external DBs must supply one.
            if (DB_URL.startsWith("jdbc:h2:mem:")) {
                return "";
            }
            throw new IllegalStateException("NEXABANK_DB_PASSWORD is not set");
        }
        return value;
    }

    public String getServiceApiKey() {
        String value = System.getenv("NEXABANK_SERVICE_API_KEY");
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("NEXABANK_SERVICE_API_KEY is not set");
        }
        return value;
    }

    public String getReportBaseDir() { return REPORT_BASE_DIR; }
    public String getDefaultRedirect() { return DEFAULT_REDIRECT; }
}
