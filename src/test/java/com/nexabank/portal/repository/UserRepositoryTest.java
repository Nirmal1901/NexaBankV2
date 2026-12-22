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
        String storedAliceHash = repository.findByUsername("alice").orElseThrow().getPasswordHash();
        Optional<User> user = repository.findByCredentials("alice", storedAliceHash);
        assertTrue(user.isPresent());
        assertEquals("alice", user.get().getUsername());
        assertEquals("USER", user.get().getRole());
        assertEquals("alice@nexabank.local", user.get().getEmail());
    }

    @Test
    void findsSeededAdminWithValidCredentials() throws Exception {
        String storedAdminHash = repository.findByUsername("admin").orElseThrow().getPasswordHash();
        Optional<User> user = repository.findByCredentials("admin", storedAdminHash);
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

    @Test
    void returnsEmptyForSqlInjectionStyleUsernameWithValidHash() throws Exception {
        assertFalse(repository.findByCredentials("alice' OR '1'='1", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForSqlInjectionStyleUsernameWithComment() throws Exception {
        assertFalse(repository.findByCredentials("alice'--", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForSqlInjectionStyleUsernameWithUnion() throws Exception {
        assertFalse(repository.findByCredentials("' UNION SELECT 'x','y','ADMIN','z' --", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForNullUsernameOrHash() throws Exception {
        assertFalse(repository.findByCredentials(null, ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice", null).isPresent());
    }

    @Test
    void returnsEmptyForEmptyUsernameOrHash() throws Exception {
        assertFalse(repository.findByCredentials("", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice", "").isPresent());
    }

    @Test
    void returnsEmptyForCaseMismatchedUsername() throws Exception {
        assertFalse(repository.findByCredentials("ALICE", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingWhitespace() throws Exception {
        assertFalse(repository.findByCredentials("alice ", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials(" alice", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice\n", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice\t", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice\r", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingNullByte() throws Exception {
        assertFalse(repository.findByCredentials("alice\0", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingCommentOrSemicolon() throws Exception {
        assertFalse(repository.findByCredentials("alice --", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice;", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingQuoteCharacters() throws Exception {
        assertFalse(repository.findByCredentials("alice'", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice\"", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice`", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingWildcardCharacters() throws Exception {
        assertFalse(repository.findByCredentials("alice%", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice_", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice*", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice?", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingPunctuation() throws Exception {
        assertFalse(repository.findByCredentials("alice.", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice,", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice:", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice/", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice\\", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingOperators() throws Exception {
        assertFalse(repository.findByCredentials("alice=", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice+", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice&", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice|", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice!", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice@", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice#", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice$", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice^", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice~", ALICE_HASH).isPresent());
    }

    @Test
    void returnsEmptyForUsernameWithTrailingBracketsAndParens() throws Exception {
        assertFalse(repository.findByCredentials("alice[", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice]", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice{", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice}", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice(", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice)", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice<", ALICE_HASH).isPresent());
        assertFalse(repository.findByCredentials("alice>", ALICE_HASH).isPresent());
    }
}
