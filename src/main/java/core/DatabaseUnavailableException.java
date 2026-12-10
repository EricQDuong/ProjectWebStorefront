/**
 * Project: ProjectWebStorefront
 * Purpose Details: Unchecked exception thrown when the embedded Derby database can't be opened or migrated.
 *                  It recognizes the most common cause - the database is already open in another program,
 *                  usually IntelliJ's Database tool - so error.jsp can tell the user exactly what to do.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package core;

import java.sql.SQLException;

public class DatabaseUnavailableException extends RuntimeException {

    /** Derby's SQLState when another program (JVM) has already booted the database. */
    private static final String ALREADY_BOOTED = "XSDB6";

    private final boolean lockedByAnotherProgram;

    public DatabaseUnavailableException(String message, Throwable cause) {
        this(message, cause, false);
    }

    private DatabaseUnavailableException(String message, Throwable cause, boolean lockedByAnotherProgram) {
        super(message, cause);
        this.lockedByAnotherProgram = lockedByAnotherProgram;
    }

    /** Wraps a Flyway or JDBC failure and works out whether another program has the database locked. */
    public static DatabaseUnavailableException from(Throwable cause) {
        if (cause instanceof DatabaseUnavailableException) {
            return (DatabaseUnavailableException) cause;
        }
        boolean locked = isLockedByAnotherProgram(cause);
        String message = locked
                ? "The Derby database at " + DB.DB_FOLDER + " is already open in another program, usually "
                  + "IntelliJ's Database tool. Disconnect it there, then reload this page."
                : "The Derby database at " + DB.DB_FOLDER + " could not be opened: " + deepestMessage(cause);
        return new DatabaseUnavailableException(message, cause, locked);
    }

    public boolean isLockedByAnotherProgram() {
        return lockedByAnotherProgram;
    }

    /** Walks the cause chain (and SQLException "next" chain) looking for Derby's "already booted" error. */
    private static boolean isLockedByAnotherProgram(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof SQLException) {
                for (SQLException sql = (SQLException) t; sql != null; sql = sql.getNextException()) {
                    if (ALREADY_BOOTED.equals(sql.getSQLState())
                            || String.valueOf(sql.getMessage()).contains("Another instance of Derby")) {
                        return true;
                    }
                }
            }
            if (String.valueOf(t.getMessage()).contains("Another instance of Derby")) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }

    private static String deepestMessage(Throwable error) {
        Throwable deepest = error;
        while (deepest.getCause() != null && deepest.getCause() != deepest) {
            deepest = deepest.getCause();
        }
        return String.valueOf(deepest.getMessage());
    }
}
