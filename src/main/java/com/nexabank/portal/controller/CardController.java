package com.nexabank.portal.controller;

import com.nexabank.portal.config.ServiceRegistry;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/cards")
public class CardController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.getWriter().write("cards: " + ServiceRegistry.get().cardService.listCards(req.getRemoteUser()).size());
        } catch (Exception e) {
            throw new ServletException("Could not list cards", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            boolean ok;
            if ("freeze".equals(action)) {
                ok = ServiceRegistry.get().cardService.freezeCard(req.getParameter("id"), req.getRemoteUser());
            } else if ("unfreeze".equals(action)) {
                ok = ServiceRegistry.get().cardService.unfreezeCard(req.getParameter("id"), req.getRemoteUser());
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            resp.setStatus(ok ? HttpServletResponse.SC_OK : HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            throw new ServletException("Card action failed", e);
        }
    }
}
