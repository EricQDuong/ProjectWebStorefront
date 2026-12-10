/**
 * Project: ProjectWebStorefront
 * Purpose Details: Public department pages. /rods-and-reels, /line-and-lures and /tackle-and-accessories each
 *                  load the products in that department and show them on their own page (rods_reels.jsp,
 *                  line_lures.jsp and tackle_accessories.jsp), with Add to cart buttons.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import entity.Category;
import entity.ProductsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet({"/rods-and-reels", "/line-and-lures", "/tackle-and-accessories"})
public class CategoryServlet extends HttpServlet {

    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Category category = Category.fromPath(req.getServletPath());
        if (category == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("category", category);
        req.setAttribute("products", productsDAO.getByCategory(category));
        req.setAttribute("returnTo", category.getPath());   // Add to cart comes back to this page
        Flash.moveToRequest(req);
        req.getRequestDispatcher(category.getJsp()).forward(req, resp);
    }
}
