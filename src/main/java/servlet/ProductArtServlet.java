/**
 * Project: ProjectWebStorefront
 * Purpose Details: Serves the product pictures. A request such as product-art/reel/gunmetal.svg loads the
 *                  reel template from WEB-INF/product-art, paints it in the gunmetal color (plus a darker
 *                  and a lighter shade) and returns it as an SVG image. Only known gear types and colors are
 *                  accepted.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import entity.Products;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet("/product-art/*")
public class ProductArtServlet extends HttpServlet {

    private static final Pattern PATH = Pattern.compile("^/([a-z]+)/([a-z]+)\\.svg$");
    private final Map<String, String> templates = new ConcurrentHashMap<>();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Matcher match = PATH.matcher(String.valueOf(req.getPathInfo()));
        String type = match.matches() ? match.group(1) : null;
        String color = match.matches() ? Products.swatchHex(match.group(2)) : null;
        String template = (type != null && Products.ART_TYPES.contains(type)) ? template(type) : null;
        if (template == null || color == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String svg = template.replace("#COLOR#", color)
                             .replace("#DARK#", mix(color, 0, 0.38))
                             .replace("#LIGHT#", mix(color, 255, 0.55));
        // The browser keeps a copy but asks each time whether the picture changed; Tomcat answers
        // "304 Not Modified" (no picture sent again) unless the template or color is different.
        String etag = "\"" + Integer.toHexString(svg.hashCode()) + "\"";
        resp.setHeader("ETag", etag);
        resp.setHeader("Cache-Control", "no-cache");
        if (etag.equals(req.getHeader("If-None-Match"))) {
            resp.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
            return;
        }
        resp.setContentType("image/svg+xml");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(svg);
    }

    /** Reads WEB-INF/product-art/{type}.svg once and keeps it in memory. */
    private String template(String type) throws IOException {
        String cached = templates.get(type);
        if (cached != null) {
            return cached;
        }
        try (InputStream in = getServletContext().getResourceAsStream("/WEB-INF/product-art/" + type + ".svg")) {
            if (in == null) {
                return null;
            }
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            templates.put(type, text);
            return text;
        }
    }

    /** Moves a #rrggbb color toward black (target 0) or white (target 255) by the given amount (0 to 1). */
    private static String mix(String hex, int target, double amount) {
        int[] rgb = {Integer.parseInt(hex.substring(1, 3), 16),
                     Integer.parseInt(hex.substring(3, 5), 16),
                     Integer.parseInt(hex.substring(5, 7), 16)};
        StringBuilder out = new StringBuilder("#");
        for (int channel : rgb) {
            int mixed = (int) Math.round(channel + (target - channel) * amount);
            out.append(String.format("%02x", Math.max(0, Math.min(255, mixed))));
        }
        return out.toString();
    }
}
