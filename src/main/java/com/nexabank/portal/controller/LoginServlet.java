package com.nexabank.portal.controller;

import com.nexabank.portal.model.User;
import com.nexabank.portal.service.AuthService;
import java.io.IOException;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class LoginServlet extends HttpServlet {
    private final AuthService authService;

    public LoginServlet(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("uid");
        String password = req.getParameter("passw");
        String next = req.getParameter("next");
        try {
            Optional<User> user = authService.authenticate(username, password);
            if (user.isPresent()) {
                Cookie sessionCookie = new Cookie("NB_SESSION", user.get().getUsername());
                sessionCookie.setSecure(true);
                sessionCookie.setHttpOnly(true);
                sessionCookie.setPath("/");
                resp.addHeader("Set-Cookie", "NB_SESSION=" + user.get().getUsername() + "; Path=/; Secure; HttpOnly; SameSite=Lax");
                resp.sendRedirect(next != null ? next : "/bank/main.jsp");
            } else {
                resp.getWriter().write("Login failed for user: " + username);
            }
        } catch (Exception e) {
            throw new ServletException("Authentication error", e);
        }
    }
}
