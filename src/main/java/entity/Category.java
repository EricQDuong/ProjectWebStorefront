/**
 * Project: ProjectWebStorefront
 * Purpose Details: The three storefront departments - Rods & Reels, Line & Lures and Tackle & Accessories.
 *                  Each one knows its page address and JSP. A product's department is worked out from the
 *                  kind of gear its name describes (see Products.getArtType), so the PRODUCT table keeps
 *                  exactly its six assignment columns.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package entity;

public enum Category {

    RODS_AND_REELS("rods-and-reels", "Rods & Reels", "/rods_reels.jsp"),
    LINE_AND_LURES("line-and-lures", "Line & Lures", "/line_lures.jsp"),
    TACKLE_AND_ACCESSORIES("tackle-and-accessories", "Tackle & Accessories", "/tackle_accessories.jsp");

    private final String slug;
    private final String title;
    private final String jsp;

    Category(String slug, String title, String jsp) {
        this.slug = slug;
        this.title = title;
        this.jsp = jsp;
    }

    /** Address piece used in the URL, for example rods-and-reels. */
    public String getSlug() {
        return slug;
    }

    /** Name shown to shoppers, for example Rods &amp; Reels. */
    public String getTitle() {
        return title;
    }

    /** The JSP page that shows this department. */
    public String getJsp() {
        return jsp;
    }

    /** Servlet path of the department page, for example /rods-and-reels. */
    public String getPath() {
        return "/" + slug;
    }

    /** The department for a servlet path such as /line-and-lures, or null if there is none. */
    public static Category fromPath(String servletPath) {
        for (Category category : values()) {
            if (category.getPath().equals(servletPath)) {
                return category;
            }
        }
        return null;
    }

    /** The department a kind of gear belongs in (the art types come from Products.getArtType). */
    public static Category forArtType(String artType) {
        switch (artType) {
            case "rod":
            case "reel":
            case "combo":
                return RODS_AND_REELS;
            case "line":
            case "lure":
            case "worm":
                return LINE_AND_LURES;
            default:
                return TACKLE_AND_ACCESSORIES;
        }
    }
}
