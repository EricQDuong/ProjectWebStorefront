/**
 * Project: ProjectWebStorefront
 * Purpose Details: One line of the cart or of a placed order: a product, how many, and the line total. The
 *                  resolve method turns the IDs in a Cart into lines with current prices from the database.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package store;

import entity.Products;
import entity.ProductsDAO;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class CartLine implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Products product;
    private final int quantity;

    public CartLine(Products product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /**
     * Builds the cart's lines with today's prices. A product the admin has deleted since it was added is taken
     * out of the cart.
     */
    public static List<CartLine> resolve(Cart cart, ProductsDAO productsDAO) {
        List<CartLine> lines = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : cart.getQuantities().entrySet()) {
            Optional<Products> product = productsDAO.get(entry.getKey());
            if (product.isPresent()) {
                lines.add(new CartLine(product.get(), entry.getValue()));
            } else {
                cart.remove(entry.getKey());
            }
        }
        return lines;
    }

    public Products getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Price times quantity. */
    public BigDecimal getLineTotal() {
        return product.getProductPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public String getFormattedLineTotal() {
        return NumberFormat.getCurrencyInstance(Locale.US).format(getLineTotal());
    }
}
