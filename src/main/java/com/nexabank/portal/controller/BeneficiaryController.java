package com.nexabank.portal.controller;

import com.nexabank.portal.config.ServiceRegistry;
import com.nexabank.portal.exception.PortalException;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/beneficiaries")
public class BeneficiaryController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int n = ServiceRegistry.get().beneficiaryService.listBeneficiaries(req.getRemoteUser()).size();
            resp.getWriter().write("beneficiaries: " + n);
        } catch (Exception e) {
            throw new ServletException("Could not list beneficiaries", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ServiceRegistry.get().beneficiaryService.addBeneficiary(req.getRemoteUser(), req.getParameter("name"), req.getParameter("account"));
            resp.setStatus(HttpServletResponse.SC_CREATED);
        } catch (PortalException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            throw new ServletException("Could not add beneficiary", e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            boolean ok = ServiceRegistry.get().beneficiaryService.removeBeneficiary(req.getRemoteUser(), req.getParameter("id"));
            resp.setStatus(ok ? HttpServletResponse.SC_NO_CONTENT : HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            throw new ServletException("Could not remove beneficiary", e);
        }
    }
}
