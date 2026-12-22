package com.nexabank.portal.controller;

import com.nexabank.portal.model.Account;
import com.nexabank.portal.service.AccountService;
import com.nexabank.portal.service.ReportService;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class AccountController extends HttpServlet {
    private final AccountService accountService;
    private final ReportService reportService;

    public AccountController(AccountService accountService, ReportService reportService) {
        this.accountService = accountService;
        this.reportService = reportService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("report".equals(action)) {
                String name = req.getParameter("file");
                resp.getWriter().write(reportService.readReportFile(name));
                return;
            }
            String user = req.getParameter("user");
            List<Account> accounts = accountService.getAccountsForUser(user);
            resp.getWriter().write("Accounts found: " + accounts.size() + " for " + user);
        } catch (Exception e) {
            throw new ServletException("Account request failed", e);
        }
    }
}
