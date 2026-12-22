package com.nexabank.portal.controller;

import com.nexabank.portal.config.ServiceRegistry;
import com.nexabank.portal.model.AuditEntry;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/audit")
public class AuditController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            for (AuditEntry e : ServiceRegistry.get().auditService.recentEntries(50)) {
                resp.getWriter().write(e.getAt() + " " + e.getActor() + " " + e.getAction() + "\n");
            }
        } catch (Exception e) {
            throw new ServletException("Could not read the audit log", e);
        }
    }
}
