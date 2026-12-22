package com.nexabank.portal.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexabank.portal.config.AppConfig;
import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.repository.UserRepository;
import com.nexabank.portal.util.CryptoUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {
    private AuthService authService;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager dbManager = new DatabaseManager(new AppConfig());
        dbManager.initializeSchema();
        authService = new AuthService(new UserRepository(dbManager), new CryptoUtil());
    }

    @Test
    void authenticatesSeededUser() throws Exception {
        assertTrue(authService.authenticate("alice", "password").isPresent());
    }
}
