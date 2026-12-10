/**
 * Project: ProjectWebStorefront
 * Purpose Details: Reads and checks the checkout form (name, email, delivery choice and shipping address) and
 *                  keeps what the shopper typed, so the form can be shown again with error messages. The
 *                  address is only required when the order is shipped, not for store pickup.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package servlet;

import jakarta.servlet.http.HttpServletRequest;
import store.ShippingMethod;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class CheckoutForm {

    /** US state abbreviations for the State drop-down. */
    public static final List<String> STATES = List.of("AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "DC", "FL",
            "GA", "HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS", "MO", "MT",
            "NE", "NV", "NH", "NJ", "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC", "SD", "TN", "TX",
            "UT", "VT", "VA", "WA", "WV", "WI", "WY");

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    private static final Pattern ZIP = Pattern.compile("^\\d{5}(-\\d{4})?$");

    private final Map<String, String> values = new HashMap<>();
    private final Map<String, String> errors = new LinkedHashMap<>();
    private ShippingMethod shippingMethod = ShippingMethod.STANDARD;

    /** A blank form with standard shipping and Pennsylvania selected. */
    public static CheckoutForm blank() {
        CheckoutForm form = new CheckoutForm();
        form.values.put("state", "PA");
        form.values.put("shippingMethod", ShippingMethod.STANDARD.name());
        return form;
    }

    /** Reads the posted checkout form and checks every field. */
    public static CheckoutForm fromRequest(HttpServletRequest req) {
        CheckoutForm form = new CheckoutForm();
        String name = form.keep(req, "fullName");
        String email = form.keep(req, "email");
        String street = form.keep(req, "street");
        String city = form.keep(req, "city");
        String state = form.keep(req, "state");
        String zip = form.keep(req, "zip");

        ShippingMethod method = ShippingMethod.parse(form.keep(req, "shippingMethod"));
        if (method == null) {
            form.errors.put("shippingMethod", "Choose how you'd like to get your order.");
        } else {
            form.shippingMethod = method;
        }

        form.check(name.isEmpty(), "fullName", "Enter your name.");
        form.check(name.length() > 60, "fullName", "Name must be 60 characters or fewer.");
        form.check(email.isEmpty(), "email", "Enter your email address.");
        form.check(!email.isEmpty() && (email.length() > 100 || !EMAIL.matcher(email).matches()),
                "email", "Enter an email address like angler@example.com.");

        boolean shipping = method != ShippingMethod.PICKUP;
        form.check(shipping && street.isEmpty(), "street", "Enter the street address.");
        form.check(street.length() > 100, "street", "Street address must be 100 characters or fewer.");
        form.check(shipping && city.isEmpty(), "city", "Enter the city.");
        form.check(city.length() > 50, "city", "City must be 50 characters or fewer.");
        form.check(shipping && !STATES.contains(state), "state", "Choose a state.");
        form.check(shipping && !ZIP.matcher(zip).matches(), "zip", "Enter a 5-digit ZIP code.");
        return form;
    }

    private String keep(HttpServletRequest req, String field) {
        String value = req.getParameter(field);
        value = value == null ? "" : value.trim();
        values.put(field, value);
        return value;
    }

    /** Records the message for a field when the problem is true (keeping the first message per field). */
    private void check(boolean problem, String field, String message) {
        if (problem) {
            errors.putIfAbsent(field, message);
        }
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    /** What the shopper typed, by field name. JSPs read ${form.values.fullName}. */
    public Map<String, String> getValues() {
        return values;
    }

    /** Error message for each field that failed. JSPs read ${form.errors.email}. */
    public Map<String, String> getErrors() {
        return errors;
    }

    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public String value(String field) {
        return values.getOrDefault(field, "");
    }
}
