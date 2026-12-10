/**
 * Project: ProjectWebStorefront
 * Purpose Details: DELETE. product_delete.jsp POSTs action=review to show the chosen product and ask for
 *                  confirmation; confirming POSTs action=delete, and ProductsDAO removes that row from the
 *                  PRODUCT table.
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
import java.util.Optional;

@WebServlet("/product_delete")
public class ProductDeleteServlet extends HttpServlet {

    private final ProductsDAO productsDAO = new ProductsDAO();

    /** Shows the product picker. A link such as product_delete?id=3 opens the confirmation for product #3. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = ProductForm.parseId(req.getParameter("id"));
        if (id > 0) {
            productsDAO.get(id).ifPresent(product -> req.setAttribute("product", product));
        }
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = ProductForm.parseId(req.getParameter("productId"));
        Optional<Products> product = id > 0 ? productsDAO.get(id) : Optional.empty();

        if (product.isEmpty()) {
            req.setAttribute("error", id > 0 ? "No product has ID " + id + ". It may already be deleted."
                                             : "Choose a product from the list.");
        } else if ("delete".equals(req.getParameter("action"))) {
            if (productsDAO.delete(id)) {
                Flash.set(req, "Deleted product #" + id + ": " + product.get().getProductName() + ".");
                resp.sendRedirect(req.getContextPath() + "/product_read");
                return;
            }
            req.setAttribute("error", "Product #" + id + " was already deleted.");
        } else {
            // action=review: show the product and ask "are you sure?"
            req.setAttribute("product", product.get());
        }
        show(req, resp);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("products", productsDAO.getAll());
        req.getRequestDispatcher("/product_delete.jsp").forward(req, resp);
    }
}
