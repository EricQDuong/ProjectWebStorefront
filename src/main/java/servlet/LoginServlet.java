/**
 * Project: ProjectWebStorefront
 * Purpose Details: Admin web login. GET shows login.jsp; POST checks the username and password against the
 *                  ADMIN_USER table, starts a fresh session with a CSRF token and opens the dashboard.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import entity.AdminUserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.HexFormat;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final AdminUserDAO adminUsers = new AdminUserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AuthFilter.ADMIN_USER) != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");   // already logged in
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username") == null ? "" : req.getParameter("username").trim();
        String password = req.getParameter("password");

        if (!adminUsers.authenticate(username, password)) {
            req.setAttribute("error", "That username and password don't match an admin account.");
            req.setAttribute("username", username);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        req.changeSessionId();                                   // new session ID after login (stops session fixation)
        session.setAttribute(AuthFilter.ADMIN_USER, username);
        session.setAttribute(AuthFilter.CSRF_TOKEN, newToken());  // copied into every admin form
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
