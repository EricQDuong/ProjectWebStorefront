/**
 * Project: ProjectWebStorefront
 * Purpose Details: A shopper's cart, kept in their session. It only remembers which product IDs were added and
 *                  how many of each; prices always come fresh from the PRODUCT table when the cart is shown,
 *                  so a price change by the admin is picked up right away.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package store;

import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Session attribute holding the cart; JSPs read ${sessionScope.cart.itemCount}. */
    public static final String SESSION_KEY = "cart";

    /** Most of one product a shopper can buy in one order. */
    public static final int MAX_PER_ITEM = 20;

    private final LinkedHashMap<Integer, Integer> quantities = new LinkedHashMap<>();

    /** The shopper's cart, created the first time it is needed. */
    public static Cart from(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(SESSION_KEY, cart);
        }
        return cart;
    }

    /** Adds some of a product (up to MAX_PER_ITEM in total) and returns the new quantity. */
    public synchronized int add(int productId, int quantity) {
        int newQuantity = Math.min(MAX_PER_ITEM, getQuantity(productId) + Math.max(0, quantity));
        if (newQuantity > 0) {
            quantities.put(productId, newQuantity);
        }
        return newQuantity;
    }

    /** Sets a product's quantity; 0 or less takes it out of the cart. */
    public synchronized void setQuantity(int productId, int quantity) {
        if (quantity <= 0) {
            quantities.remove(productId);
        } else {
            quantities.put(productId, Math.min(MAX_PER_ITEM, quantity));
        }
    }

    public synchronized void remove(int productId) {
        quantities.remove(productId);
    }

    public synchronized void clear() {
        quantities.clear();
    }

    public synchronized int getQuantity(int productId) {
        return quantities.getOrDefault(productId, 0);
    }

    /** Total number of items (2 rods + 1 net = 3). Shown on the Cart button in the navigation bar. */
    public synchronized int getItemCount() {
        int count = 0;
        for (int quantity : quantities.values()) {
            count += quantity;
        }
        return count;
    }

    /** Product ID to quantity, in the order the products were first added. */
    public synchronized Map<Integer, Integer> getQuantities() {
        return new LinkedHashMap<>(quantities);
    }
}
