/**
 * Project: ProjectWebStorefront
 * Purpose Details: Public "All gear" catalog. Loads every product (or the ones matching the search box) from the
 *                  PRODUCT table and shows them on shop.jsp as picture cards with Add to cart buttons. No login
 *                  is needed.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.1
 */
package servlet;

import entity.Products;
import entity.ProductsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/shop")
public class ShopServlet extends HttpServlet {

    private static final int SEARCH_MAX = 60;
    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        if (query.length() > SEARCH_MAX) {
            query = query.substring(0, SEARCH_MAX);
        }
        List<Products> products = query.isEmpty() ? productsDAO.getAll() : productsDAO.search(query);
        req.setAttribute("products", products);
        req.setAttribute("q", query);
        req.setAttribute("totalCount", query.isEmpty() ? products.size() : productsDAO.count());
        // Add to cart comes back to this page, keeping the search.
        req.setAttribute("returnTo", query.isEmpty() ? "/shop"
                : "/shop?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8));
        Flash.moveToRequest(req);
        req.getRequestDispatcher("/shop.jsp").forward(req, resp);
    }
}
