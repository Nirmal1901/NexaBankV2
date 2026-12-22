package com.nexabank.portal.controller;

import com.nexabank.portal.service.IntegrationService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class AdminController extends HttpServlet {
    private final IntegrationService integrationService;

    public AdminController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String op = req.getParameter("op");
        try {
            switch (op) {
                case "ping":
                    resp.getWriter().write(integrationService.pingPartner(req.getParameter("host")));
                    break;
                case "xml":
                    resp.getWriter().write(integrationService.importStatementXml(req.getParameter("payload")));
                    break;
                case "restore":
                    Object obj = integrationService.restoreCachedState(req.getParameter("state"));
                    resp.getWriter().write(String.valueOf(obj));
                    break;
                case "feed":
                    resp.getWriter().write(integrationService.fetchPartnerFeed(req.getParameter("url")));
                    break;
                default:
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }
        } catch (Exception e) {
            throw new ServletException("Admin operation failed", e);
        }
    }
}
