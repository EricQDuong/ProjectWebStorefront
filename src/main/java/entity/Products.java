/**
 * Project: ProjectWebStorefront
 * Purpose Details: Entity (JavaBean) for one row of the PRODUCT table: product_id, product_name,
 *                  product_description, product_color, product_size and product_price. JSP pages read its
 *                  getters through EL, for example ${product.productName}. It also works out each product's
 *                  storefront department and picture from its name and color.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.1
 */
package entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Products implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productId;
    private String productName;
    private String productDescription;
    private String productColor;
    private String productSize;
    private BigDecimal productPrice;

    public Products() {
    }

    public Products(int productId, String productName, String productDescription,
                    String productColor, String productSize, BigDecimal productPrice) {
        this.productId = productId;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productColor = productColor;
        this.productSize = productSize;
        this.productPrice = productPrice;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductColor() {
        return productColor;
    }

    public void setProductColor(String productColor) {
        this.productColor = productColor;
    }

    public String getProductSize() {
        return productSize;
    }

    public void setProductSize(String productSize) {
        this.productSize = productSize;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    /** Price as US dollars for display, for example $1,249.99. */
    public String getFormattedPrice() {
        return productPrice == null ? "" : NumberFormat.getCurrencyInstance(Locale.US).format(productPrice);
    }

    // ---------------------------------------------------------------------------------------------
    // Storefront helpers: department, picture and color swatch, all worked out from name and color.
    // ---------------------------------------------------------------------------------------------

    /** Kinds of gear that have a picture, checked in this order against the words of the product name. */
    private static final List<Map.Entry<String, Set<String>>> ART_KEYWORDS = List.of(
            Map.entry("combo", Set.of("combo", "combos")),
            Map.entry("reel", Set.of("reel", "reels")),
            Map.entry("rod", Set.of("rod", "rods")),
            Map.entry("worm", Set.of("worm", "worms", "plastic", "plastics", "grub", "grubs")),
            Map.entry("line", Set.of("line", "lines", "leader", "leaders", "braid", "braided", "fluorocarbon",
                    "monofilament", "mono")),
            Map.entry("lure", Set.of("lure", "lures", "crankbait", "crankbaits", "jig", "jigs", "spinnerbait",
                    "spinnerbaits", "spoon", "spoons", "swimbait", "swimbaits", "popper", "poppers", "topwater",
                    "minnow", "minnows")),
            Map.entry("tacklebox", Set.of("box", "boxes", "tackle", "bag", "bags")),
            Map.entry("net", Set.of("net", "nets")),
            Map.entry("sunglasses", Set.of("sunglasses", "glasses", "eyewear", "shades")),
            Map.entry("apparel", Set.of("bib", "bibs", "overalls", "jacket", "jackets", "rain", "waders", "shirt",
                    "hoodie", "hat", "cap", "gloves", "boots", "apparel")));

    /** Every picture template in WEB-INF/product-art ("gear" is the fallback fish). */
    public static final Set<String> ART_TYPES = Set.of("combo", "reel", "rod", "worm", "line", "lure",
            "tacklebox", "net", "sunglasses", "apparel", "gear");

    /** Which picture to show: rod, reel, lure, net, ... or "gear" when the name matches nothing. */
    public String getArtType() {
        List<String> words = wordsOf(productName);
        for (Map.Entry<String, Set<String>> entry : ART_KEYWORDS) {
            for (String word : words) {
                if (entry.getValue().contains(word)) {
                    return entry.getKey();
                }
            }
        }
        return "gear";
    }

    /** Storefront department: Rods &amp; Reels, Line &amp; Lures, or Tackle &amp; Accessories. */
    public Category getCategory() {
        return Category.forArtType(getArtType());
    }

    /** Known color word in product_color (for example "olive" in "Olive Green"), or "default". */
    public String getColorKey() {
        for (String word : wordsOf(productColor)) {
            if (SWATCHES.containsKey(word)) {
                return word;
            }
        }
        return DEFAULT_KEY;
    }

    /** Relative address of this product's picture, for example product-art/reel/gunmetal.svg. */
    public String getImageUrl() {
        return "product-art/" + getArtType() + "/" + getColorKey() + ".svg";
    }

    /**
     * Color for the small swatch dot. Because the value always comes from the fixed list below, it is safe to
     * place in a style attribute.
     */
    public String getSwatchColor() {
        return swatchHex(getColorKey());
    }

    /** Hex color for a color key from getColorKey(), or null for an unknown key. */
    public static String swatchHex(String colorKey) {
        return DEFAULT_KEY.equals(colorKey) ? DEFAULT_HEX : SWATCHES.get(colorKey);
    }

    private static List<String> wordsOf(String text) {
        return text == null ? List.of() : Arrays.asList(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"));
    }

    private static final String DEFAULT_KEY = "default";
    private static final String DEFAULT_HEX = "#94a3b8";

    private static final Map<String, String> SWATCHES = Map.ofEntries(
            Map.entry("black", "#1f2933"), Map.entry("white", "#f8fafc"), Map.entry("gray", "#6b7280"),
            Map.entry("grey", "#6b7280"), Map.entry("silver", "#c0c7cf"), Map.entry("gunmetal", "#2a3439"),
            Map.entry("graphite", "#3f4549"), Map.entry("smoke", "#8a9299"), Map.entry("clear", "#dbeefe"),
            Map.entry("red", "#c53030"), Map.entry("orange", "#ed8936"), Map.entry("yellow", "#ecc94b"),
            Map.entry("chartreuse", "#a3d32a"), Map.entry("firetiger", "#b7d51f"), Map.entry("green", "#2f855a"),
            Map.entry("moss", "#6b7f3a"), Map.entry("olive", "#708238"), Map.entry("watermelon", "#4f7a3a"),
            Map.entry("pumpkin", "#c56a1c"), Map.entry("blue", "#2b6cb0"), Map.entry("navy", "#1e3a5f"),
            Map.entry("teal", "#0f766e"), Map.entry("purple", "#6b46c1"), Map.entry("pink", "#d53f8c"),
            Map.entry("brown", "#7b4a2a"), Map.entry("tortoise", "#6b4423"), Map.entry("tan", "#d2b48c"),
            Map.entry("sand", "#d8c39a"), Map.entry("gold", "#d4a017"), Map.entry("camo", "#5b5f3a"),
            Map.entry("bronze", "#a0662b"), Map.entry("copper", "#b87333"));

    @Override
    public String toString() {
        return "Products{productId=" + productId + ", productName=" + productName
                + ", productDescription=" + productDescription + ", productColor=" + productColor
                + ", productSize=" + productSize + ", productPrice=" + productPrice + '}';
    }
}
