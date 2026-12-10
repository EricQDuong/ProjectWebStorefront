/**
 * Project: ProjectWebStorefront
 * Purpose Details: Admin dashboard (login required). Shows inventory statistics, the newest products, links
 *                  to the four CRUD pages and the live structure of the PRODUCT table in Derby.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import core.DB;
import entity.Products;
import entity.ProductsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final ProductsDAO productsDAO = new ProductsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Products> products = productsDAO.getAll();
        NumberFormat dollars = NumberFormat.getCurrencyInstance(Locale.US);

        BigDecimal total = products.stream().map(Products::getProductPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = products.isEmpty()
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(products.size()), 2, RoundingMode.HALF_UP);
        Products cheapest = products.stream().min(Comparator.comparing(Products::getProductPrice)).orElse(null);
        Products priciest = products.stream().max(Comparator.comparing(Products::getProductPrice)).orElse(null);
        List<Products> newest = products.stream()
                .sorted(Comparator.comparingInt(Products::getProductId).reversed())
                .limit(5)
                .toList();

        req.setAttribute("productCount", products.size());
        req.setAttribute("averagePrice", dollars.format(average));
        req.setAttribute("cheapest", cheapest);
        req.setAttribute("priciest", priciest);
        req.setAttribute("newest", newest);
        req.setAttribute("columns", productsDAO.describeColumns());
        req.setAttribute("dbFolder", DB.DB_FOLDER);
        Flash.moveToRequest(req);
        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}
