/**
 * Project: ProjectWebStorefront
 * Purpose Details: Shows order_confirmation.jsp for the order the shopper just placed (kept in the session by
 *                  CheckoutServlet). Without a recent order it sends the shopper back to the store.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import store.OrderReceipt;

import java.io.IOException;

@WebServlet("/order-confirmation")
public class OrderConfirmationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Object order = session == null ? null : session.getAttribute(OrderReceipt.SESSION_KEY);
        if (order == null) {
            resp.sendRedirect(req.getContextPath() + "/shop");
            return;
        }
        req.setAttribute("order", order);
        req.getRequestDispatcher("/order_confirmation.jsp").forward(req, resp);
    }
}
