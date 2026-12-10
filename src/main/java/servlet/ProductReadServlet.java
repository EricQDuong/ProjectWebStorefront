/**
 * Project: ProjectWebStorefront
 * Purpose Details: READ. GET lists every row of the PRODUCT table on product_read.jsp. The search form on
 *                  that page POSTs here to look up one product by product_id or to find products by keyword.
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

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet("/product_read")
public class ProductReadServlet extends HttpServlet {

    private static final int KEYWORD_MAX = 60;
    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Products> products = productsDAO.getAll();
        req.setAttribute("products", products);
        req.setAttribute("totalCount", products.size());
        Flash.moveToRequest(req);
        req.getRequestDispatcher("/product_read.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String rawId = req.getParameter("productId") == null ? "" : req.getParameter("productId").trim();
        String keyword = req.getParameter("keyword") == null ? "" : req.getParameter("keyword").trim();
        if (keyword.length() > KEYWORD_MAX) {
            keyword = keyword.substring(0, KEYWORD_MAX);
        }

        List<Products> results;
        String summary;
        if (!rawId.isEmpty()) {
            int id = ProductForm.parseId(rawId);
            if (id <= 0) {
                results = List.of();
                summary = "Product ID must be a whole number greater than 0.";
            } else {
                Optional<Products> match = productsDAO.get(id);
                results = match.map(List::of).orElse(List.of());
                summary = match.isPresent() ? "Found product #" + id + "." : "No product has ID " + id + ".";
            }
        } else if (!keyword.isEmpty()) {
            results = productsDAO.search(keyword);
            summary = results.size() + (results.size() == 1 ? " product matches" : " products match")
                    + " \"" + keyword + "\".";
        } else {
            results = productsDAO.getAll();
            summary = "Showing every product.";
        }

        req.setAttribute("products", results);
        req.setAttribute("totalCount", productsDAO.count());
        req.setAttribute("searched", true);
        req.setAttribute("searchId", rawId);
        req.setAttribute("keyword", keyword);
        req.setAttribute("summary", summary);
        req.getRequestDispatcher("/product_read.jsp").forward(req, resp);
    }
}
