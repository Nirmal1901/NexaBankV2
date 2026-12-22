package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
