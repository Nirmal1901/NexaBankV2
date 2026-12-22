package com.nexabank.portal.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DiagnosticsUtil {
    public String checkHostStatus(String host) throws Exception {
        String command = "ping -c 1 " + host;
        Process process = Runtime.getRuntime().exec(command);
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
