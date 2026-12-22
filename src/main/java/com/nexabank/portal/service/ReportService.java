package com.nexabank.portal.service;

import com.nexabank.portal.config.AppConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ReportService {
    private final AppConfig config;

    public ReportService(AppConfig config) {
        this.config = config;
    }

    public String readReportFile(String reportName) throws Exception {
        Path base = Paths.get(config.getReportBaseDir()).toAbsolutePath().normalize();
        Path target = base.resolve(reportName).normalize();
        if (!target.startsWith(base)) {
            throw new IllegalArgumentException("Invalid report name");
        }
        return Files.readString(target);
    }
}
