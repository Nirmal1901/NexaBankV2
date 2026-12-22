package com.nexabank.portal.service;

import com.nexabank.portal.config.AppConfig;
import java.io.File;
import java.nio.file.Files;

public class ReportService {
    private final AppConfig config;

    public ReportService(AppConfig config) {
        this.config = config;
    }

    public String readReportFile(String reportName) throws Exception {
        File file = new File(config.getReportBaseDir(), reportName);
        return Files.readString(file.toPath());
    }
}
