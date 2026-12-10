/**
 * Project: ProjectWebStorefront
 * Purpose Details: Data Access Object for the ADMIN_USER table. Checks an admin login by loading the stored
 *                  salt and PBKDF2 hash for the username and comparing it with the typed password.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package entity;

import core.DB;
import core.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminUserDAO {

    /** Salt used only to spend the same hashing time when the username doesn't exist. */
    private static final String UNUSED_SALT = "00000000000000000000000000000000";

    /** Returns true when the username exists and the password matches its stored hash. */
    public boolean authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return false;
        }
        String sql = "SELECT password_salt, password_hash FROM admin_user WHERE username = ?";
        try (Connection conn = DB.getInstance().connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    PasswordHasher.hash(password, UNUSED_SALT); // a wrong username takes as long as a wrong password
                    return false;
                }
                return PasswordHasher.matches(password, rs.getString("password_salt"), rs.getString("password_hash"));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not check the admin login", ex);
        }
    }
}
