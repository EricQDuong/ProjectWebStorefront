/**
 * Project: ProjectWebStorefront
 * Purpose Details: Adds up an order: subtotal of all lines, shipping for the chosen delivery method, an
 *                  estimated 6% sales tax, and the grand total. Used by the cart, checkout and confirmation
 *                  pages so they always agree.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package store;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderTotals implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Estimated sales tax rate (6%). */
    public static final BigDecimal TAX_RATE = new BigDecimal("0.06");

    private final ShippingMethod shippingMethod;
    private final BigDecimal subtotal;
    private final BigDecimal shipping;
    private final BigDecimal tax;
    private final BigDecimal total;

    private OrderTotals(ShippingMethod shippingMethod, BigDecimal subtotal, BigDecimal shipping, BigDecimal tax) {
        this.shippingMethod = shippingMethod;
        this.subtotal = subtotal;
        this.shipping = shipping;
        this.tax = tax;
        this.total = subtotal.add(shipping).add(tax);
    }

    /** Totals for these lines with this delivery method. An empty order costs nothing. */
    public static OrderTotals of(List<CartLine> lines, ShippingMethod method) {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
        for (CartLine line : lines) {
            subtotal = subtotal.add(line.getLineTotal());
        }
        BigDecimal shipping = lines.isEmpty() ? BigDecimal.ZERO : method.costFor(subtotal);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        return new OrderTotals(method, subtotal, shipping.setScale(2), tax);
    }

    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getShipping() {
        return shipping;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getFormattedSubtotal() {
        return dollars(subtotal);
    }

    /** "FREE" when shipping costs nothing, otherwise the dollar amount. */
    public String getShippingLabel() {
        return shipping.signum() == 0 ? "FREE" : dollars(shipping);
    }

    public String getFormattedTax() {
        return dollars(tax);
    }

    public String getFormattedTotal() {
        return dollars(total);
    }

    /** How much more to spend for free standard shipping, or null when it already applies (or isn't standard). */
    public String getAmountToFreeShipping() {
        if (shippingMethod != ShippingMethod.STANDARD || subtotal.signum() == 0
                || subtotal.compareTo(ShippingMethod.FREE_SHIPPING_MINIMUM) >= 0) {
            return null;
        }
        return dollars(ShippingMethod.FREE_SHIPPING_MINIMUM.subtract(subtotal));
    }

    private static String dollars(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount);
    }
}
