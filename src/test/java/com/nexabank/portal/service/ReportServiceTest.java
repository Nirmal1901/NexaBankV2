package com.nexabank.portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexabank.portal.config.AppConfig;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReportServiceTest {

    private static final Path REPORT_DIR = Paths.get("/var/nexabank/reports");
    private static final Path REPORT_FILE = REPORT_DIR.resolve("monthly-summary.txt");

    private ReportService reportService;
    private boolean createdDir;
    private boolean createdFile;

    @BeforeEach
    void setUp() throws Exception {
        reportService = new ReportService(new AppConfig());
        if (!Files.exists(REPORT_DIR)) {
            Files.createDirectories(REPORT_DIR);
            createdDir = true;
        }
        if (!Files.exists(REPORT_FILE)) {
            Files.writeString(REPORT_FILE, "monthly summary content", StandardCharsets.UTF_8);
            createdFile = true;
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        if (createdFile) {
            Files.deleteIfExists(REPORT_FILE);
        }
        if (createdDir) {
            Files.deleteIfExists(REPORT_DIR);
        }
    }

    @Test
    void readsAFileInsideTheReportBaseDirectory() throws Exception {
        String content = reportService.readReportFile("monthly-summary.txt");
        assertEquals("monthly summary content", content);
    }

    @Test
    void rejectsParentDirectoryTraversal() {
        assertThrows(IllegalArgumentException.class, () -> reportService.readReportFile("../secret"));
    }

    @Test
    void rejectsAbsolutePathOutsideTheBaseDirectory() {
        assertThrows(IllegalArgumentException.class, () -> reportService.readReportFile("/etc/passwd"));
    }

    @Test
    void rejectsNestedTraversal() {
        assertThrows(IllegalArgumentException.class,
                () -> reportService.readReportFile("subdir/../../etc/passwd"));
    }

    @Test
    void reportsMissingFileInsideBaseDirectoryAsIoFailure() {
        Exception ex = assertThrows(Exception.class,
                () -> reportService.readReportFile("does-not-exist.txt"));
        assertTrue(!(ex instanceof IllegalArgumentException),
                "A missing file inside the base dir should not be treated as an invalid name");
    }
}
