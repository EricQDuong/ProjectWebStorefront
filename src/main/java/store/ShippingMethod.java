/**
 * Project: ProjectWebStorefront
 * Purpose Details: Delivery choices offered at checkout and what each one costs. Standard shipping is free on
 *                  orders of $75 or more; store pickup is always free.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package store;

import java.math.BigDecimal;

public enum ShippingMethod {

    STANDARD("Standard shipping", "5-7 business days", new BigDecimal("6.99"), true),
    EXPRESS("Express shipping", "2 business days", new BigDecimal("14.99"), false),
    PICKUP("Store pickup", "Ready in about 2 hours", BigDecimal.ZERO, false);

    /** Order subtotal at which standard shipping becomes free. */
    public static final BigDecimal FREE_SHIPPING_MINIMUM = new BigDecimal("75.00");

    private final String label;
    private final String detail;
    private final BigDecimal price;
    private final boolean freeOverMinimum;

    ShippingMethod(String label, String detail, BigDecimal price, boolean freeOverMinimum) {
        this.label = label;
        this.detail = detail;
        this.price = price;
        this.freeOverMinimum = freeOverMinimum;
    }

    public String getLabel() {
        return label;
    }

    public String getDetail() {
        return detail;
    }

    /** Short price note for the checkout page. */
    public String getPriceNote() {
        if (price.signum() == 0) {
            return "Free";
        }
        return freeOverMinimum ? "$" + price + ", free on orders of $75+" : "$" + price;
    }

    /** Shipping charge for an order with this subtotal. */
    public BigDecimal costFor(BigDecimal subtotal) {
        if (freeOverMinimum && subtotal.compareTo(FREE_SHIPPING_MINIMUM) >= 0) {
            return BigDecimal.ZERO;
        }
        return price;
    }

    /** The method with this name (STANDARD, EXPRESS, PICKUP), or null when the name is unknown. */
    public static ShippingMethod parse(String name) {
        for (ShippingMethod method : values()) {
            if (method.name().equals(name)) {
                return method;
            }
        }
        return null;
    }
}
