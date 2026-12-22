package com.nexabank.portal.controller;

import com.nexabank.portal.config.ServiceRegistry;
import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/statements")
public class StatementController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            ServiceRegistry registry = ServiceRegistry.get();
            if ("summary".equals(req.getParameter("view"))) {
                Map<String, Object> summary = registry.reportingService.buildMonthlySummary(req.getParameter("account"), 30);
                resp.getWriter().write("summary fields: " + summary.size());
                return;
            }
            resp.getWriter().write(registry.statementService.monthlyStatement(req.getRemoteUser()));
        } catch (Exception e) {
            throw new ServletException("Could not build statement", e);
        }
    }
}
