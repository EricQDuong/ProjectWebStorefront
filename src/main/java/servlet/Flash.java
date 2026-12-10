/**
 * Project: ProjectWebStorefront
 * Purpose Details: One-time "flash" messages. After a create, update or delete, the servlet stores a short
 *                  message in the session and redirects (Post/Redirect/Get); the next page shows the message
 *                  once and removes it, so refreshing the page can't resubmit the form.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class Flash {

    private static final String SESSION_KEY = "flashMessage";

    private Flash() {
    }

    /** Saves a message to show on the next page. */
    public static void set(HttpServletRequest req, String message) {
        req.getSession().setAttribute(SESSION_KEY, message);
    }

    /** Moves a waiting message into the request as ${flash} for the JSP, then forgets it. */
    public static void moveToRequest(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object message = session.getAttribute(SESSION_KEY);
            if (message != null) {
                session.removeAttribute(SESSION_KEY);
                req.setAttribute("flash", message);
            }
        }
    }
}
