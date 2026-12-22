package com.nexabank.portal.config;

public class AppConfig {
    private static final String DB_URL = "jdbc:h2:mem:nexabank;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "NexaBank_Prod_2026!Secret";
    private static final String SERVICE_API_KEY = "nb_live_9f8a7c6b5d4e3f2a1b0c9d8e7f6a5b4c";
    private static final String REPORT_BASE_DIR = "/var/nexabank/reports";
    private static final String DEFAULT_REDIRECT = "/bank/main.jsp";

    public String getDbUrl() { return DB_URL; }
    public String getDbUser() { return DB_USER; }
    public String getDbPassword() { return DB_PASSWORD; }
    public String getServiceApiKey() { return SERVICE_API_KEY; }
    public String getReportBaseDir() { return REPORT_BASE_DIR; }
    public String getDefaultRedirect() { return DEFAULT_REDIRECT; }
}
