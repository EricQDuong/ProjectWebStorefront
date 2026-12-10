/**
 * Project: ProjectWebStorefront
 * Purpose Details: The shopping cart for public shoppers. GET shows cart.jsp with current prices and totals.
 *                  The Add to cart buttons and the cart page POST here with action=add, update, remove or
 *                  clear; after each change the browser is redirected so a refresh can't repeat it.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import entity.Products;
import entity.ProductsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import store.Cart;
import store.CartLine;
import store.OrderTotals;
import store.ShippingMethod;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    /** Pages Add to cart may return to (stops the form being used to redirect people to other sites). */
    private static final Pattern SAFE_RETURN =
            Pattern.compile("^/(shop|rods-and-reels|line-and-lures|tackle-and-accessories)(\\?[A-Za-z0-9=&%+._~-]*)?$");

    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cart cart = Cart.from(req.getSession());
        int productsBefore = cart.getQuantities().size();
        List<CartLine> lines = CartLine.resolve(cart, productsDAO);
        if (lines.size() < productsBefore) {
            req.setAttribute("notice", "An item in your cart is no longer sold, so it was removed.");
        }
        req.setAttribute("lines", lines);
        req.setAttribute("totals", OrderTotals.of(lines, ShippingMethod.STANDARD));
        req.setAttribute("maxPerItem", Cart.MAX_PER_ITEM);
        Flash.moveToRequest(req);
        req.getRequestDispatcher("/cart.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cart cart = Cart.from(req.getSession());
        String action = String.valueOf(req.getParameter("action"));
        int productId = ProductForm.parseId(req.getParameter("productId"));
        int quantity = parseQuantity(req.getParameter("quantity"));
        String cartPage = req.getContextPath() + "/cart";

        if (productId <= 0 && !"clear".equals(action)) {
            action = "none";   // every action except clear needs a real product
        }
        switch (action) {
            case "add": {
                Optional<Products> product = productId > 0 ? productsDAO.get(productId) : Optional.empty();
                String back = safeReturn(req.getParameter("returnTo"));
                if (product.isEmpty()) {
                    Flash.set(req, "Sorry, that product is no longer available.");
                    resp.sendRedirect(req.getContextPath() + back);
                    return;
                }
                int wanted = Math.max(1, quantity);
                int before = cart.getQuantity(productId);
                int now = cart.add(productId, wanted);
                String name = product.get().getProductName();
                if (now - before < wanted) {
                    Flash.set(req, "Your cart now has " + now + " of " + name + ", the most you can order at once.");
                } else {
                    Flash.set(req, "Added " + name + (wanted > 1 ? " (qty " + wanted + ")" : "") + " to your cart.");
                }
                resp.sendRedirect(req.getContextPath() + back + "#product-" + productId);
                return;
            }
            case "update":
                cart.setQuantity(productId, quantity);
                Flash.set(req, quantity <= 0 ? "Item removed from your cart." : "Cart updated.");
                break;
            case "remove": {
                String name = productsDAO.get(productId).map(Products::getProductName).orElse("The item");
                cart.remove(productId);
                Flash.set(req, "Removed " + name + " from your cart.");
                break;
            }
            case "clear":
                cart.clear();
                Flash.set(req, "Your cart is empty.");
                break;
            default:
                break;
        }
        resp.sendRedirect(cartPage);
    }

    /** Quantity from the form, limited to 0 .. MAX_PER_ITEM. Anything unreadable counts as 1. */
    private static int parseQuantity(String raw) {
        try {
            return Math.max(0, Math.min(Cart.MAX_PER_ITEM, Integer.parseInt(raw.trim())));
        } catch (RuntimeException ex) {
            return 1;
        }
    }

    private static String safeReturn(String returnTo) {
        return returnTo != null && SAFE_RETURN.matcher(returnTo).matches() ? returnTo : "/shop";
    }
}
