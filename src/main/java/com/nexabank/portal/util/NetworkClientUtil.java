package com.nexabank.portal.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.Locale;

public class NetworkClientUtil {
    private static final String[] ALLOWED_HOST_SUFFIXES = {".nexabank.com", ".nexabank.internal"};

    public String fetchRemoteResource(String targetUrl) throws Exception {
        URL url = validateTargetUrl(targetUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(3000);
        conn.setReadTimeout(3000);
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line).append("\n");
            }
        }
        return body.toString();
    }

    private URL validateTargetUrl(String targetUrl) throws Exception {
        if (targetUrl == null || targetUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Target URL must not be empty");
        }
        URI uri = new URI(targetUrl.trim());
        String scheme = uri.getScheme();
        if (scheme == null || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("Unsupported URL scheme: " + scheme);
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            throw new IllegalArgumentException("Target URL has no host");
        }
        String normalizedHost = host.toLowerCase(Locale.ROOT);
        boolean hostAllowed = false;
        for (String suffix : ALLOWED_HOST_SUFFIXES) {
            if (normalizedHost.endsWith(suffix)) {
                hostAllowed = true;
                break;
            }
        }
        if (!hostAllowed) {
            throw new IllegalArgumentException("Host not allowed: " + host);
        }
        for (InetAddress address : InetAddress.getAllByName(normalizedHost)) {
            if (isBlockedAddress(address)) {
                throw new IllegalArgumentException("Resolved address not allowed for host: " + host);
            }
        }
        return uri.toURL();
    }

    private boolean isBlockedAddress(InetAddress address) {
        if (address.isAnyLocalAddress()
                || address.isLoopbackAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }
        byte[] raw = address.getAddress();
        if (raw.length == 16) {
            // IPv6 unique local addresses (fc00::/7)
            int first = raw[0] & 0xff;
            if ((first & 0xfe) == 0xfc) {
                return true;
            }
        }
        return false;
    }
}
