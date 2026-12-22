package com.nexabank.portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexabank.portal.model.User;
import com.nexabank.portal.util.DiagnosticsUtil;
import com.nexabank.portal.util.NetworkClientUtil;
import com.nexabank.portal.util.SerializationUtil;
import com.nexabank.portal.util.XmlParserUtil;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.util.Base64;
import org.junit.jupiter.api.Test;

/**
 * Exercises the hardened integration utilities through the service that actually calls them,
 * proving the legitimate flows (statement import, cached-state restore, partner ping, feed fetch)
 * still work after the security fix.
 */
class IntegrationServiceTest {

    private final IntegrationService integrationService = new IntegrationService(
            new XmlParserUtil(),
            new SerializationUtil(),
            new DiagnosticsUtil(),
            new NetworkClientUtil());

    private static String serialize(Object value) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(value);
        }
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }

    @Test
    void importsAWellFormedStatementXml() throws Exception {
        String rootName = integrationService.importStatementXml(
                "<statement><account>ACC-1001</account><amount>100.00</amount></statement>");
        assertEquals("statement", rootName);
    }

    @Test
    void importsASelfClosingStatementXml() throws Exception {
        assertEquals("statement", integrationService.importStatementXml("<statement/>"));
    }

    @Test
    void rejectsAStatementXmlCarryingADoctype() {
        assertThrows(Exception.class, () -> integrationService.importStatementXml(
                "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><statement>&xxe;</statement>"));
    }

    @Test
    void restoresAnAllowListedCachedUserState() throws Exception {
        User original = new User("alice", "pbkdf2$120000$salt$hash", "USER", "alice@nexabank.local");
        Object restored = integrationService.restoreCachedState(serialize(original));
        User user = assertInstanceOf(User.class, restored);
        assertEquals("alice", user.getUsername());
        assertEquals("USER", user.getRole());
        assertEquals("alice@nexabank.local", user.getEmail());
    }

    @Test
    void rejectsCachedStateOutsideTheAllowList() throws Exception {
        java.util.HashMap<String, String> map = new java.util.HashMap<>();
        map.put("k", "v");
        String payload = serialize(map);
        assertThrows(Exception.class, () -> integrationService.restoreCachedState(payload));
    }

    @Test
    void pingsAValidPartnerHost() throws Exception {
        String output = integrationService.pingPartner("localhost");
        assertNotNull(output);
        assertTrue(!output.isEmpty(), "ping should produce output for localhost");
    }

    @Test
    void pingsAValidPartnerHostnameWithDotsAndHyphens() throws Exception {
        // A syntactically valid hostname must pass validation and reach the ping process.
        String output = integrationService.pingPartner("nexabank-partner-01.example");
        assertNotNull(output);
    }

    @Test
    void rejectsAPartnerHostWithShellMetacharacters() {
        assertThrows(IllegalArgumentException.class, () -> integrationService.pingPartner("127.0.0.1; id"));
    }

    @Test
    void rejectsAFeedUrlPointingAtTheCloudMetadataEndpoint() {
        assertThrows(IllegalArgumentException.class,
                () -> integrationService.fetchPartnerFeed("http://169.254.169.254/latest/meta-data/"));
    }

    @Test
    void rejectsAFeedUrlPointingAtLoopback() {
        assertThrows(IllegalArgumentException.class,
                () -> integrationService.fetchPartnerFeed("http://127.0.0.1:8080/health"));
    }

    @Test
    void rejectsAFeedUrlOutsideTheAllowList() {
        assertThrows(IllegalArgumentException.class,
                () -> integrationService.fetchPartnerFeed("http://evil.example/steal"));
    }

    @Test
    void rejectsAFeedUrlWithAnUnsupportedScheme() {
        assertThrows(IllegalArgumentException.class,
                () -> integrationService.fetchPartnerFeed("file:///etc/passwd"));
    }
}
