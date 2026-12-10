/**
 * Project: ProjectWebStorefront
 * Purpose Details: CREATE. GET shows the empty form on product_create.jsp; the form POSTs back here, the
 *                  fields are checked, ProductsDAO inserts the new row into PRODUCT, and the browser is sent
 *                  to the product list with a confirmation message.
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

@WebServlet("/product_create")
public class ProductCreateServlet extends HttpServlet {

    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("form", new ProductForm());
        req.getRequestDispatcher("/product_create.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ProductForm form = ProductForm.fromRequest(req, false);
        if (!form.isValid()) {
            req.setAttribute("form", form);
            req.setAttribute("error", "Please fix the highlighted fields.");
            req.getRequestDispatcher("/product_create.jsp").forward(req, resp);
            return;
        }
        Products product = form.getProduct();
        int newId = productsDAO.insert(product);
        Flash.set(req, "Created product #" + newId + ": " + product.getProductName() + ".");
        resp.sendRedirect(req.getContextPath() + "/product_read");
    }
}
