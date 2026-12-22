package com.nexabank.portal.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.nexabank.portal.config.AppConfig;
import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.repository.AccountRepository;
import com.nexabank.portal.repository.UserRepository;
import com.nexabank.portal.service.AccountService;
import com.nexabank.portal.service.AuthService;
import com.nexabank.portal.service.IntegrationService;
import com.nexabank.portal.service.ReportService;
import com.nexabank.portal.util.CryptoUtil;
import com.nexabank.portal.util.DiagnosticsUtil;
import com.nexabank.portal.util.NetworkClientUtil;
import com.nexabank.portal.util.SerializationUtil;
import com.nexabank.portal.util.XmlParserUtil;
import org.junit.jupiter.api.Test;

class ArchitectureSmokeTest {
    @Test
    void wiresAllLayers() {
        AppConfig config = new AppConfig();
        DatabaseManager db = new DatabaseManager(config);
        AuthService auth = new AuthService(new UserRepository(db), new CryptoUtil());
        AccountService account = new AccountService(new AccountRepository(db));
        ReportService report = new ReportService(config);
        IntegrationService integration = new IntegrationService(
                new XmlParserUtil(),
                new SerializationUtil(),
                new DiagnosticsUtil(),
                new NetworkClientUtil()
        );
        assertNotNull(new LoginServlet(auth));
        assertNotNull(new AccountController(account, report));
        assertNotNull(new AdminController(integration));
    }
}
