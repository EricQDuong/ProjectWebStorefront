/**
 * Project: ProjectWebStorefront
 * Purpose Details: Runs before every request. Lets anyone use the public store (home, departments, cart and
 *                  checkout), sends visitors who are not logged in away from the admin pages to the admin
 *                  login, checks the CSRF token on every form POST, and redirects a typed JSP address (for
 *                  example product_read.jsp) to the servlet that loads its data.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.1
 */
package servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter implements Filter {

    /** Session attribute holding the logged-in admin's username. */
    public static final String ADMIN_USER = "adminUser";

    /** Session attribute (and hidden form field name) holding the CSRF token. */
    public static final String CSRF_TOKEN = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    /** Pages anyone can open without logging in. */
    private static final Set<String> PUBLIC_PATHS = Set.of("", "/", "/index.jsp", "/shop", "/login", "/error.jsp",
            "/favicon.ico", "/rods-and-reels", "/line-and-lures", "/tackle-and-accessories", "/cart", "/checkout",
            "/order-confirmation");

    /** Public pages whose POST forms must carry the CSRF token. */
    private static final Set<String> PUBLIC_FORMS = Set.of("/cart", "/checkout");

    /** Folders of files that need no session (style sheets, icons, product pictures). */
    private static final String[] STATIC_PREFIXES = {"/css/", "/images/", "/product-art/"};

    /** Typing a JSP address directly goes to the servlet that loads that page's data. */
    private static final Map<String, String> JSP_TO_SERVLET = Map.ofEntries(
            Map.entry("/shop.jsp", "/shop"),
            Map.entry("/login.jsp", "/login"),
            Map.entry("/dashboard.jsp", "/dashboard"),
            Map.entry("/product_create.jsp", "/product_create"),
            Map.entry("/product_read.jsp", "/product_read"),
            Map.entry("/product_update.jsp", "/product_update"),
            Map.entry("/product_delete.jsp", "/product_delete"),
            Map.entry("/rods_reels.jsp", "/rods-and-reels"),
            Map.entry("/line_lures.jsp", "/line-and-lures"),
            Map.entry("/tackle_accessories.jsp", "/tackle-and-accessories"),
            Map.entry("/cart.jsp", "/cart"),
            Map.entry("/checkout.jsp", "/checkout"),
            Map.entry("/order_confirmation.jsp", "/order-confirmation"));

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        boolean post = "POST".equalsIgnoreCase(req.getMethod());

        // Basic browser security headers on every page.
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "same-origin");

        String servletRoute = JSP_TO_SERVLET.get(path);
        if (servletRoute != null) {
            resp.sendRedirect(req.getContextPath() + servletRoute);
            return;
        }

        // A servlet mapped as "/product-art/*" reports "/product-art" as its servlet path and the rest of the
        // address as path info, so the full path is checked here.
        String fullPath = req.getPathInfo() == null ? path : path + req.getPathInfo();
        for (String prefix : STATIC_PREFIXES) {
            if (fullPath.startsWith(prefix)) {
                // Let the browser keep CSS and pictures but check for a newer copy on every visit,
                // so a changed storefront.css shows up without a hard refresh.
                resp.setHeader("Cache-Control", "no-cache");
                chain.doFilter(request, response);
                return;
            }
        }

        if (PUBLIC_PATHS.contains(path)) {
            if (post && PUBLIC_FORMS.contains(path) && !tokenMatches(req.getSession(false), req.getParameter(CSRF_TOKEN))) {
                rejectForm(resp);
                return;
            }
            if (!post) {
                ensureToken(req.getSession());   // so the cart and checkout forms on the page can include it
            }
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(ADMIN_USER) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Admin pages are never cached, so the Back button can't show them after logging out.
        resp.setHeader("Cache-Control", "no-store");

        // Every admin form includes the session's CSRF token; a POST without it is rejected.
        if (post && !tokenMatches(session, req.getParameter(CSRF_TOKEN))) {
            rejectForm(resp);
            return;
        }
        chain.doFilter(request, response);
    }

    private static void rejectForm(HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                "This form has expired or did not come from this site. Reload the page and try again.");
    }

    private static void ensureToken(HttpSession session) {
        if (session.getAttribute(CSRF_TOKEN) == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            session.setAttribute(CSRF_TOKEN, HexFormat.of().formatHex(bytes));
        }
    }

    private static boolean tokenMatches(HttpSession session, String submitted) {
        Object expected = session == null ? null : session.getAttribute(CSRF_TOKEN);
        return expected != null && submitted != null
                && MessageDigest.isEqual(expected.toString().getBytes(StandardCharsets.UTF_8),
                                         submitted.getBytes(StandardCharsets.UTF_8));
    }
}
