/**
 * Project: ProjectWebStorefront
 * Purpose Details: Data Access Object for the PRODUCT table. Performs create, read, update and delete with
 *                  JDBC PreparedStatements (which also protect against SQL injection) and converts each row
 *                  to and from a Products object. Also reads the products for one storefront department.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.1
 */
package entity;

import core.DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ProductsDAO implements DAO<Products> {

    private static final String COLUMNS =
            "product_id, product_name, product_description, product_color, product_size, product_price";

    /** Converts the current row of a ResultSet into a Products object. */
    private Products read(ResultSet rs) throws SQLException {
        return new Products(
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getString("product_description"),
                rs.getString("product_color"),
                rs.getString("product_size"),
                rs.getBigDecimal("product_price"));
    }

    /** Copies the editable fields into the first five ? placeholders of an INSERT or UPDATE. */
    private void bindFields(PreparedStatement stmt, Products product) throws SQLException {
        stmt.setString(1, product.getProductName());
        stmt.setString(2, product.getProductDescription());
        stmt.setString(3, product.getProductColor());
        stmt.setString(4, product.getProductSize());
        stmt.setBigDecimal(5, product.getProductPrice());
    }

    /** READ one product by product_id. */
    @Override
    public Optional<Products> get(int id) {
        String sql = "SELECT " + COLUMNS + " FROM product WHERE product_id = ?";
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(read(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not read product #" + id, ex);
        }
    }

    /** READ every product, ordered by product_id. */
    @Override
    public List<Products> getAll() {
        String sql = "SELECT " + COLUMNS + " FROM product ORDER BY product_id";
        List<Products> products = new ArrayList<>();
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                products.add(read(rs));
            }
            return products;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not read the product list", ex);
        }
    }

    /** READ the products in one storefront department (Rods &amp; Reels, Line &amp; Lures, ...). */
    public List<Products> getByCategory(Category category) {
        List<Products> matches = new ArrayList<>();
        for (Products product : getAll()) {
            if (product.getCategory() == category) {
                matches.add(product);
            }
        }
        return matches;
    }

    /** READ products whose name, description, color or size contains the keyword (not case-sensitive). */
    public List<Products> search(String keyword) {
        String pattern = "%" + escapeLike(keyword.trim().toLowerCase(Locale.ROOT)) + "%";
        String sql = "SELECT " + COLUMNS + " FROM product"
                + " WHERE LOWER(product_name) LIKE ? ESCAPE '!'"
                + " OR LOWER(product_description) LIKE ? ESCAPE '!'"
                + " OR LOWER(product_color) LIKE ? ESCAPE '!'"
                + " OR LOWER(product_size) LIKE ? ESCAPE '!'"
                + " ORDER BY product_id";
        List<Products> products = new ArrayList<>();
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                stmt.setString(i, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(read(rs));
                }
            }
            return products;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not search the products", ex);
        }
    }

    /** Number of rows in the PRODUCT table. */
    public int count() {
        try (Connection conn = DB.getInstance().connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM product")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not count the products", ex);
        }
    }

    /** CREATE a product. Derby generates product_id, which is returned. */
    @Override
    public int insert(Products product) {
        String sql = "INSERT INTO product (product_name, product_description, product_color, product_size, product_price)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(stmt, product);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                int newId = keys.next() ? keys.getInt(1) : 0;
                product.setProductId(newId);
                return newId;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not create the product", ex);
        }
    }

    /** UPDATE every column of an existing product (matched by product_id). */
    @Override
    public boolean update(Products product) {
        String sql = "UPDATE product SET product_name = ?, product_description = ?, product_color = ?,"
                + " product_size = ?, product_price = ? WHERE product_id = ?";
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            bindFields(stmt, product);
            stmt.setInt(6, product.getProductId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update product #" + product.getProductId(), ex);
        }
    }

    /** DELETE the product with this product_id. */
    @Override
    public boolean delete(int id) {
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM product WHERE product_id = ?")) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not delete product #" + id, ex);
        }
    }

    /** Column names exactly as Derby stores them (PRODUCT_ID, PRODUCT_NAME, ...). */
    @Override
    public List<String> getColumnNames() {
        List<String> names = new ArrayList<>();
        for (String column : describeColumns()) {
            names.add(column.substring(0, column.indexOf(' ')));
        }
        return names;
    }

    /** Each column with its SQL type, for example "PRODUCT_PRICE DECIMAL(10,2)". Read from the live table. */
    public List<String> describeColumns() {
        List<String> columns = new ArrayList<>();
        try (Connection conn = DB.getInstance().connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM product WHERE 1 = 0")) {
            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                String type = meta.getColumnTypeName(i);
                if ("VARCHAR".equals(type)) {
                    type += "(" + meta.getPrecision(i) + ")";
                } else if ("DECIMAL".equals(type)) {
                    type += "(" + meta.getPrecision(i) + "," + meta.getScale(i) + ")";
                }
                columns.add(meta.getColumnName(i) + " " + type);
            }
            return columns;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not read the PRODUCT table structure", ex);
        }
    }

    /** Escapes LIKE wildcards so a search for "50%" or "a_b" matches those characters literally. */
    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
