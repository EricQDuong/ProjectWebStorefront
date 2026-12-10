/**
 * Project: ProjectWebStorefront
 * Purpose Details: Reads the product fields posted by the create and update forms, checks them against the
 *                  PRODUCT table's limits (required values, column lengths, a valid price) and keeps what
 *                  the user typed, so a form with mistakes can be shown again with error messages.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import entity.Products;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProductForm {

    /** Column sizes from V1__Create_Product.sql. */
    public static final int NAME_MAX = 60;
    public static final int DESCRIPTION_MAX = 255;
    public static final int COLOR_MAX = 30;
    public static final int SIZE_MAX = 30;
    private static final BigDecimal PRICE_MAX = new BigDecimal("99999999.99");

    private final Map<String, String> values = new HashMap<>();
    private final Map<String, String> errors = new LinkedHashMap<>();
    private Products product;

    /** Reads and checks the posted fields. includeId is true for the update form. */
    public static ProductForm fromRequest(HttpServletRequest req, boolean includeId) {
        ProductForm form = new ProductForm();
        int id = 0;
        if (includeId) {
            id = parseId(form.keep(req, "productId"));
            if (id <= 0) {
                form.errors.put("productId", "Choose which product to update.");
            }
        }
        String name = form.requiredText(req, "productName", "Product name", NAME_MAX);
        String description = form.requiredText(req, "productDescription", "Description", DESCRIPTION_MAX);
        String color = form.requiredText(req, "productColor", "Color", COLOR_MAX);
        String size = form.requiredText(req, "productSize", "Size", SIZE_MAX);
        BigDecimal price = form.price(req);
        if (form.errors.isEmpty()) {
            form.product = new Products(id, name, description, color, size, price);
        }
        return form;
    }

    /** A form pre-filled from a product that is already in the database (used by the update page). */
    public static ProductForm fromProduct(Products existing) {
        ProductForm form = new ProductForm();
        form.values.put("productId", String.valueOf(existing.getProductId()));
        form.values.put("productName", existing.getProductName());
        form.values.put("productDescription", existing.getProductDescription());
        form.values.put("productColor", existing.getProductColor());
        form.values.put("productSize", existing.getProductSize());
        form.values.put("productPrice", existing.getProductPrice().toPlainString());
        form.product = existing;
        return form;
    }

    /** Turns "12" into 12; anything that isn't a whole number becomes 0 (no product has ID 0). */
    public static int parseId(String raw) {
        try {
            return raw == null ? 0 : Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private String keep(HttpServletRequest req, String field) {
        String value = req.getParameter(field);
        value = value == null ? "" : value.trim();
        values.put(field, value);
        return value;
    }

    private String requiredText(HttpServletRequest req, String field, String label, int maxLength) {
        String value = keep(req, field);
        if (value.isEmpty()) {
            errors.put(field, label + " is required.");
        } else if (value.length() > maxLength) {
            errors.put(field, label + " must be " + maxLength + " characters or fewer (it has " + value.length() + ").");
        }
        return value;
    }

    private BigDecimal price(HttpServletRequest req) {
        String raw = keep(req, "productPrice").replace("$", "").replace(",", "").trim();
        if (raw.isEmpty()) {
            errors.put("productPrice", "Price is required.");
            return null;
        }
        try {
            BigDecimal price = new BigDecimal(raw);
            if (price.signum() < 0) {
                errors.put("productPrice", "Price can't be negative.");
            } else if (price.compareTo(PRICE_MAX) > 0) {
                errors.put("productPrice", "Price must be $99,999,999.99 or less.");
            } else if (price.stripTrailingZeros().scale() > 2) {
                errors.put("productPrice", "Use at most two decimal places, for example 24.99.");
            } else {
                return price.setScale(2, RoundingMode.UNNECESSARY);
            }
        } catch (NumberFormatException | ArithmeticException ex) {
            errors.put("productPrice", "Enter a price in dollars, for example 24.99.");
        }
        return null;
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    /** What the user typed, by field name. JSPs read ${form.values.productName}. */
    public Map<String, String> getValues() {
        return values;
    }

    /** Error message for each field that failed, by field name. JSPs read ${form.errors.productName}. */
    public Map<String, String> getErrors() {
        return errors;
    }

    /** The checked product, or null when the form has errors. */
    public Products getProduct() {
        return product;
    }
}
