package com.nexabank.portal.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

class DiagnosticsUtilTest {

    private final DiagnosticsUtil diagnosticsUtil = new DiagnosticsUtil();

    @Test
    void rejectsShellMetacharactersInHost() {
        assertThrows(IllegalArgumentException.class, () -> diagnosticsUtil.checkHostStatus("127.0.0.1; id"));
    }

    @Test
    void rejectsNullAndEmptyHost() {
        assertThrows(IllegalArgumentException.class, () -> diagnosticsUtil.checkHostStatus(null));
        assertThrows(IllegalArgumentException.class, () -> diagnosticsUtil.checkHostStatus(""));
    }

    @Test
    void rejectsHostsWithSpacesOrPipes() {
        assertThrows(IllegalArgumentException.class, () -> diagnosticsUtil.checkHostStatus("localhost && whoami"));
        assertThrows(IllegalArgumentException.class, () -> diagnosticsUtil.checkHostStatus("localhost|cat /etc/passwd"));
    }

    @Test
    void acceptsAValidHostnameAndRunsPingAsASingleArgument() throws Exception {
        String output = diagnosticsUtil.checkHostStatus("localhost");
        assertNotNull(output);
        assertFalse(output.isEmpty(), "ping should produce output for localhost");
    }

    @Test
    void sourcePassesHostAsASeparateProcessBuilderArgument() throws Exception {
        Path source = Paths.get("src/main/java/com/nexabank/portal/util/DiagnosticsUtil.java");
        String text = Files.readString(source, StandardCharsets.UTF_8);
        assertTrue(text.contains("new ProcessBuilder(\"ping\", \"-c\", \"1\", host)"),
                "host must be passed as its own ProcessBuilder argument, not concatenated into a shell string");
        assertFalse(text.contains("sh -c"), "must not invoke a shell");
    }
}
