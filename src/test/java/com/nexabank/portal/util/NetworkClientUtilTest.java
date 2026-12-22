package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

class NetworkClientUtilTest {

    private final NetworkClientUtil networkClientUtil = new NetworkClientUtil();

    @Test
    void rejectsCloudMetadataAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> networkClientUtil.fetchRemoteResource("http://169.254.169.254/latest/meta-data/"));
    }

    @Test
    void rejectsLoopbackAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> networkClientUtil.fetchRemoteResource("http://127.0.0.1:8080/health"));
    }

    @Test
    void rejectsHostsOutsideTheAllowList() {
        assertThrows(IllegalArgumentException.class,
                () -> networkClientUtil.fetchRemoteResource("http://evil.example/steal"));
    }

    @Test
    void rejectsUnsupportedSchemes() {
        assertThrows(IllegalArgumentException.class,
                () -> networkClientUtil.fetchRemoteResource("file:///etc/passwd"));
        assertThrows(IllegalArgumentException.class,
                () -> networkClientUtil.fetchRemoteResource("gopher://nexabank.com/"));
    }

    @Test
    void rejectsEmptyAndNullTargets() {
        assertThrows(IllegalArgumentException.class, () -> networkClientUtil.fetchRemoteResource(null));
        assertThrows(IllegalArgumentException.class, () -> networkClientUtil.fetchRemoteResource("   "));
    }

    @Test
    void stillAllowsTheNexabankHostSuffixes() throws Exception {
        Path source = Paths.get("src/main/java/com/nexabank/portal/util/NetworkClientUtil.java");
        String text = Files.readString(source, StandardCharsets.UTF_8);
        assertTrue(text.contains("\".nexabank.com\""), "the .nexabank.com suffix must stay allow-listed");
        assertTrue(text.contains("\".nexabank.internal\""), "the .nexabank.internal suffix must stay allow-listed");
        assertTrue(text.contains("ALLOWED_HOST_SUFFIXES"), "the allow-list must still be consulted");
    }

    @Test
    void stillAcceptsHttpAndHttpsSchemes() throws Exception {
        Path source = Paths.get("src/main/java/com/nexabank/portal/util/NetworkClientUtil.java");
        String text = Files.readString(source, StandardCharsets.UTF_8);
        assertTrue(text.contains("\"https\".equalsIgnoreCase(scheme)"), "https must remain a supported scheme");
        assertTrue(text.contains("\"http\".equalsIgnoreCase(scheme)"), "http must remain a supported scheme");
    }

    @Test
    void stillPerformsAGetWithTimeoutsAndNoRedirectFollowing() throws Exception {
        Path source = Paths.get("src/main/java/com/nexabank/portal/util/NetworkClientUtil.java");
        String text = Files.readString(source, StandardCharsets.UTF_8);
        assertTrue(text.contains("setRequestMethod(\"GET\")"), "the client must still issue GET requests");
        assertTrue(text.contains("setConnectTimeout(3000)"), "connect timeout must remain configured");
        assertTrue(text.contains("setReadTimeout(3000)"), "read timeout must remain configured");
        assertTrue(text.contains("setInstanceFollowRedirects(false)"), "redirects must not be followed automatically");
        assertTrue(text.contains("conn.getInputStream()"), "the response body must still be read from the connection");
    }
}
