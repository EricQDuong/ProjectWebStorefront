/**
 * Project: ProjectWebStorefront
 * Purpose Details: Simulated checkout. GET shows checkout.jsp (contact details, delivery choice, address and
 *                  an order summary). The form POSTs back here; if everything checks out, the order total is
 *                  worked out from current database prices, an order receipt is saved in the session, the cart
 *                  is emptied and the shopper is sent to the confirmation page. No payment is taken.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import entity.ProductsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import store.Cart;
import store.CartLine;
import store.OrderReceipt;
import store.OrderTotals;
import store.ShippingMethod;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<CartLine> lines = CartLine.resolve(Cart.from(req.getSession()), productsDAO);
        if (lines.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        show(req, resp, lines, CheckoutForm.blank());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cart cart = Cart.from(req.getSession());
        List<CartLine> lines = CartLine.resolve(cart, productsDAO);
        if (lines.isEmpty()) {
            Flash.set(req, "Your cart is empty, so there was nothing to check out.");
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        CheckoutForm form = CheckoutForm.fromRequest(req);
        if (!form.isValid()) {
            req.setAttribute("error", "Please fix the highlighted fields.");
            show(req, resp, lines, form);
            return;
        }

        boolean pickup = form.getShippingMethod() == ShippingMethod.PICKUP;
        OrderReceipt order = new OrderReceipt(
                form.value("fullName"), form.value("email"),
                pickup ? "" : form.value("street"), pickup ? "" : form.value("city"),
                pickup ? "" : form.value("state"), pickup ? "" : form.value("zip"),
                lines, OrderTotals.of(lines, form.getShippingMethod()));
        req.getSession().setAttribute(OrderReceipt.SESSION_KEY, order);
        cart.clear();
        resp.sendRedirect(req.getContextPath() + "/order-confirmation");
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, List<CartLine> lines, CheckoutForm form)
            throws ServletException, IOException {
        // Totals for every delivery choice, so the summary can switch as soon as a different one is picked.
        Map<ShippingMethod, OrderTotals> totalsByMethod = new EnumMap<>(ShippingMethod.class);
        for (ShippingMethod method : ShippingMethod.values()) {
            totalsByMethod.put(method, OrderTotals.of(lines, method));
        }
        req.setAttribute("lines", lines);
        req.setAttribute("form", form);
        req.setAttribute("states", CheckoutForm.STATES);
        req.setAttribute("methods", ShippingMethod.values());
        req.setAttribute("totalsByMethod", totalsByMethod);
        req.setAttribute("totals", totalsByMethod.get(form.getShippingMethod()));
        req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
    }
}
