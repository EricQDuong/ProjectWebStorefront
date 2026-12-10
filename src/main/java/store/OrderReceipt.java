/**
 * Project: ProjectWebStorefront
 * Purpose Details: The result of a simulated checkout: an order number, who it is for, where it goes, the
 *                  items and the totals. It is kept in the shopper's session so the confirmation page can show
 *                  it; no payment is taken and nothing is shipped.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package store;

import java.io.Serializable;
import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class OrderReceipt implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Session attribute holding the most recent order. */
    public static final String SESSION_KEY = "lastOrder";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US);

    private final String orderNumber;
    private final LocalDateTime placedAt;
    private final String fullName;
    private final String email;
    private final String street;
    private final String city;
    private final String state;
    private final String zip;
    private final List<CartLine> lines;
    private final OrderTotals totals;

    public OrderReceipt(String fullName, String email, String street, String city, String state, String zip,
                        List<CartLine> lines, OrderTotals totals) {
        this.placedAt = LocalDateTime.now();
        this.orderNumber = "TL-" + placedAt.format(DateTimeFormatter.ofPattern("yyMMdd"))
                + "-" + (1000 + RANDOM.nextInt(9000));
        this.fullName = fullName;
        this.email = email;
        this.street = street;
        this.city = city;
        this.state = state;
        this.zip = zip;
        this.lines = List.copyOf(lines);
        this.totals = totals;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getFormattedPlacedAt() {
        return placedAt.format(DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm a", Locale.US));
    }

    public String getFullName() {
        return fullName;
    }

    /** First word of the name, for "Thanks, Eric!". */
    public String getFirstName() {
        return fullName.trim().split("\\s+")[0];
    }

    public String getEmail() {
        return email;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getZip() {
        return zip;
    }

    public List<CartLine> getLines() {
        return lines;
    }

    public OrderTotals getTotals() {
        return totals;
    }

    public ShippingMethod getShippingMethod() {
        return totals.getShippingMethod();
    }

    public boolean isPickup() {
        return totals.getShippingMethod() == ShippingMethod.PICKUP;
    }

    public int getItemCount() {
        int count = 0;
        for (CartLine line : lines) {
            count += line.getQuantity();
        }
        return count;
    }

    /** When the order would arrive (or be ready), counting business days only. */
    public String getDeliveryEstimate() {
        LocalDate today = placedAt.toLocalDate();
        switch (totals.getShippingMethod()) {
            case PICKUP:
                return "Ready for pickup in about 2 hours";
            case EXPRESS:
                return "Arrives " + addBusinessDays(today, 2).format(DAY);
            default:
                return "Arrives " + addBusinessDays(today, 5).format(DAY) + " - " + addBusinessDays(today, 7).format(DAY);
        }
    }

    private static LocalDate addBusinessDays(LocalDate start, int days) {
        LocalDate date = start;
        int added = 0;
        while (added < days) {
            date = date.plusDays(1);
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                added++;
            }
        }
        return date;
    }
}
