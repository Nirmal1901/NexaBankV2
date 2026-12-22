package com.nexabank.portal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexabank.portal.config.AppConfig;
import com.nexabank.portal.config.DatabaseManager;
import com.nexabank.portal.repository.UserRepository;
import com.nexabank.portal.service.AuthService;
import com.nexabank.portal.util.CryptoUtil;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoginServletTest {

    private LoginServlet servlet;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseManager dbManager = new DatabaseManager(new AppConfig());
        dbManager.initializeSchema();
        AuthService authService = new AuthService(new UserRepository(dbManager), new CryptoUtil());
        servlet = new LoginServlet(authService);
    }

    private static HttpServletRequest request(Map<String, String> params) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                LoginServletTest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> {
                    if ("getParameter".equals(method.getName())) {
                        return params.get(args[0]);
                    }
                    return null;
                });
    }

    private static final class RecordingResponse {
        final List<String> headers = new ArrayList<>();
        final StringWriter body = new StringWriter();
        final PrintWriter writer = new PrintWriter(body);
        String redirect;
        HttpServletResponse proxy;

        RecordingResponse() {
            proxy = (HttpServletResponse) Proxy.newProxyInstance(
                    LoginServletTest.class.getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class},
                    (p, method, args) -> {
                        switch (method.getName()) {
                            case "addHeader":
                                headers.add(args[0] + ": " + args[1]);
                                return null;
                            case "setHeader":
                                headers.add(args[0] + ": " + args[1]);
                                return null;
                            case "sendRedirect":
                                redirect = (String) args[0];
                                return null;
                            case "getWriter":
                                return writer;
                            default:
                                return null;
                        }
                    });
        }
    }

    @Test
    void validCredentialsSetSecureSessionCookieAndRedirect() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "alice");
        params.put("passw", "password");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        String cookie = response.headers.stream()
                .filter(h -> h.toLowerCase().startsWith("set-cookie:"))
                .findFirst()
                .orElse(null);
        assertNotNull(cookie, "expected a Set-Cookie header");
        assertTrue(cookie.contains("NB_SESSION=alice"), "cookie should carry the session for alice: " + cookie);
        assertTrue(cookie.contains("Secure"), "cookie must be Secure");
        assertTrue(cookie.contains("HttpOnly"), "cookie must be HttpOnly");
        assertTrue(cookie.contains("SameSite=Lax"), "cookie must be SameSite=Lax");
        assertEquals("/bank/main.jsp", response.redirect);
    }

    @Test
    void validCredentialsHonourTheNextParameter() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "alice");
        params.put("passw", "password");
        params.put("next", "/bank/accounts.jsp");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        assertEquals("/bank/accounts.jsp", response.redirect);
    }

    @Test
    void invalidCredentialsDoNotSetSessionCookie() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "alice");
        params.put("passw", "wrong-password");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        assertTrue(response.headers.stream().noneMatch(h -> h.toLowerCase().startsWith("set-cookie:")),
                "no session cookie should be issued for failed login");
        assertFalse(response.body.toString().isEmpty(), "failure message should be written");
        assertTrue(response.body.toString().contains("Login failed"));
    }

    @Test
    void validCredentialsForAdminSetTheSessionCookieAndRedirect() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "admin");
        params.put("passw", "password");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        String cookie = response.headers.stream()
                .filter(h -> h.toLowerCase().startsWith("set-cookie:"))
                .findFirst()
                .orElse(null);
        assertNotNull(cookie, "expected a Set-Cookie header for admin");
        assertTrue(cookie.contains("NB_SESSION=admin"), "cookie should carry the session for admin: " + cookie);
        assertTrue(cookie.contains("Secure"), "cookie must be Secure");
        assertTrue(cookie.contains("HttpOnly"), "cookie must be HttpOnly");
        assertTrue(cookie.contains("SameSite=Lax"), "cookie must be SameSite=Lax");
        assertEquals("/bank/main.jsp", response.redirect);
    }

    @Test
    void validCredentialsWithEmptyNextFallBackToTheDefaultTarget() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "alice");
        params.put("passw", "password");
        params.put("next", "");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        assertEquals("", response.redirect, "an explicit next value is honoured as-is");
    }

    @Test
    void validCredentialsForAdminRedirectToTheDefaultTarget() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "admin");
        params.put("passw", "password");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        assertEquals("/bank/main.jsp", response.redirect);
    }

    @Test
    void unknownUserDoesNotSetSessionCookie() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("uid", "nobody");
        params.put("passw", "password");
        RecordingResponse response = new RecordingResponse();

        servlet.doPost(request(params), response.proxy);

        assertTrue(response.headers.stream().noneMatch(h -> h.toLowerCase().startsWith("set-cookie:")),
                "no session cookie should be issued for an unknown user");
        assertTrue(response.body.toString().contains("Login failed"));
    }
}
