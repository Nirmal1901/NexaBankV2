package com.nexabank.portal.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexabank.portal.config.AppConfig;
import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.model.User;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserRepositoryTest {

    private static final String ALICE_HASH =
            "pbkdf2$120000$c2FsdC1hbGljZS0xMjM0$U0VFRC1BTElDRS1IQVNILVBMQUNFSE9MREVS";

    private UserRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager dbManager = new DatabaseManager(new AppConfig());
        dbManager.initializeSchema();
        repository = new UserRepository(dbManager);
    }

    @Test
    void findsSeededUserWithValidCredentials() throws Exception {
        Optional<User> user = repository.findByCredentials("alice", ALICE_HASH);
        assertTrue(user.isPresent());
        assertEquals("alice", user.get().getUsername());
        assertEquals("USER", user.get().getRole());
        assertEquals("alice@nexabank.local", user.get().getEmail());
    }

    @Test
    void findsSeededAdminWithValidCredentials() throws Exception {
        Optional<User> user = repository.findByCredentials(
                "admin", "pbkdf2$120000$c2FsdC1hZG1pbi0xMjM0NQ$U0VFRC1BRE1JTi1IQVNILVBMQUNFSE9MREVS");
        assertTrue(user.isPresent());
        assertEquals("ADMIN", user.get().getRole());
    }

    @Test
    void returnsEmptyForUnknownUser() throws Exception {
        assertFalse(repository.findByCredentials("nobody", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForWrongPasswordHash() throws Exception {
        assertFalse(repository.findByCredentials("alice", "not-the-right-hash").isPresent());
    }

    @Test
    void returnsEmptyForSqlInjectionStyleUsername() throws Exception {
        assertFalse(repository.findByCredentials("alice' OR '1'='1", "x").isPresent());
    }

    @Test
    void returnsEmptyForSqlInjectionStylePasswordHash() throws Exception {
        assertFalse(repository.findByCredentials("alice", "' OR '1'='1").isPresent());
    }
}
