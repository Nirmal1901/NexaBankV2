package com.nexabank.portal.controller;

import com.nexabank.portal.config.ServiceRegistry;
import com.nexabank.portal.exception.PortalException;
import com.nexabank.portal.model.Transaction;
import com.nexabank.portal.model.TransferRequest;
import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/transfer")
public class TransferController extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            TransferRequest request = new TransferRequest(req.getParameter("from"), req.getParameter("to"),
                    new BigDecimal(req.getParameter("amount")), req.getParameter("memo"));
            Transaction tx = ServiceRegistry.get().transferService.transfer(request, actorOf(req));
            resp.getWriter().write("posted " + tx.getId());
        } catch (PortalException | NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("transfer rejected");
        } catch (Exception e) {
            throw new ServletException("Transfer failed", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            resp.getWriter().write("transfers: " + ServiceRegistry.get().transferService.recentTransfers(actorOf(req)).size());
        } catch (Exception e) {
            throw new ServletException("Could not list transfers", e);
        }
    }

    private String actorOf(HttpServletRequest req) {
        return req.getRemoteUser() == null ? "anonymous" : req.getRemoteUser();
    }
}
