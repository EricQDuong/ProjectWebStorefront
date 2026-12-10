/**
 * Project: ProjectWebStorefront
 * Purpose Details: UPDATE. product_update.jsp first POSTs action=load to pick a product, which fills the edit
 *                  form with its current values; the edit form POSTs action=save, the fields are checked and
 *                  ProductsDAO updates that row of the PRODUCT table.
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

@WebServlet("/product_update")
public class ProductUpdateServlet extends HttpServlet {

    private final ProductsDAO productsDAO = new ProductsDAO();

    /** Shows the product picker. A link such as product_update?id=3 opens product #3 straight away. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = ProductForm.parseId(req.getParameter("id"));
        if (id > 0) {
            productsDAO.get(id).ifPresent(product -> req.setAttribute("form", ProductForm.fromProduct(product)));
        }
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("save".equals(req.getParameter("action"))) {
            ProductForm form = ProductForm.fromRequest(req, true);
            if (form.isValid()) {
                Products product = form.getProduct();
                if (productsDAO.update(product)) {
                    Flash.set(req, "Updated product #" + product.getProductId() + ": " + product.getProductName() + ".");
                    resp.sendRedirect(req.getContextPath() + "/product_read");
                    return;
                }
                req.setAttribute("error", "Product #" + product.getProductId() + " no longer exists. It may have been deleted.");
            } else {
                req.setAttribute("error", "Please fix the highlighted fields.");
            }
            req.setAttribute("form", form);
        } else {
            // action=load: fill the edit form with the chosen product's current values.
            int id = ProductForm.parseId(req.getParameter("productId"));
            Optional<Products> product = id > 0 ? productsDAO.get(id) : Optional.empty();
            if (product.isPresent()) {
                req.setAttribute("form", ProductForm.fromProduct(product.get()));
            } else {
                req.setAttribute("error", id > 0 ? "No product has ID " + id + "." : "Choose a product from the list.");
            }
        }
        show(req, resp);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("products", productsDAO.getAll());
        req.getRequestDispatcher("/product_update.jsp").forward(req, resp);
    }
}
