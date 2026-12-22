package com.nexabank.portal.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DiagnosticsUtil {
    public String checkHostStatus(String host) throws Exception {
        if (host == null || !host.matches("^[A-Za-z0-9][A-Za-z0-9.-]{0,252}$")) {
            throw new IllegalArgumentException("Invalid host: " + host);
        }
        Process process = new ProcessBuilder("ping", "-c", "1", host)
                .redirectErrorStream(true)
                .start();
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        return output.toString();
    }
}
