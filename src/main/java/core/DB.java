/**
 * Project: ProjectWebStorefront
 * Purpose Details: Singleton gateway to the embedded Apache Derby database. The first time it is used it
 *                  runs the Flyway migrations in src/main/resources/db/migrations (product table, starter
 *                  inventory and admin account), then hands out JDBC connections to the DAO classes.
 *                  It also shuts Derby down cleanly when Tomcat stops the app.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package core;

import org.flywaydb.core.Flyway;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

public final class DB {

    /**
     * Folder that holds the Derby database files: the "storefrontdb" folder inside this project, which is
     * C:/Users/ericq/IdeaProjects/ProjectWebStorefront/storefrontdb on Eric's computer. It is built from the
     * user.home property, so the same code also works on another computer without editing.
     * To keep the database somewhere else, add -Dstorefront.db.folder=C:/your/folder to Tomcat's VM options.
     */
    public static final String DB_FOLDER = System.getProperty("storefront.db.folder",
            System.getProperty("user.home").replace('\\', '/') + "/IdeaProjects/ProjectWebStorefront/storefrontdb");

    /** JDBC URL of the embedded database. create=true builds it the first time the app runs. */
    public static final String URL = "jdbc:derby:" + DB_FOLDER + ";create=true";

    /** Classpath folder holding the Flyway SQL scripts (V1__Create_Product.sql, ...). */
    private static final String MIGRATION_LOCATION = "db/migrations";

    private static DB instance;
    private static boolean driverLoaded;

    private DB() {
        try {
            // Loading the driver class registers Derby with DriverManager inside Tomcat's web-app class loader.
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            driverLoaded = true;
        } catch (ClassNotFoundException ex) {
            throw new DatabaseUnavailableException("The Apache Derby driver (derby.jar) is missing from WEB-INF/lib.", ex);
        }
        try {
            Flyway flyway = new Flyway();
            flyway.setDataSource(URL, null, null);   // the database to migrate
            flyway.setLocations(MIGRATION_LOCATION);  // where the SQL scripts live
            flyway.migrate();                         // runs only the scripts that have not run yet
        } catch (RuntimeException ex) {
            throw DatabaseUnavailableException.from(ex);
        }
    }

    /**
     * Returns the single DB instance and runs the migrations on the first call. If the database can't be
     * opened (for example, IntelliJ's Database tool has it open), nothing is cached, so the next request
     * simply tries again once the database is free.
     */
    public static synchronized DB getInstance() {
        if (instance == null) {
            instance = new DB();
        }
        return instance;
    }

    /** Opens a new connection. Callers close it with try-with-resources when they are done. */
    public Connection connect() throws SQLException {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException ex) {
            throw DatabaseUnavailableException.from(ex);
        }
    }

    /**
     * Shuts down the embedded Derby engine and unregisters its driver. Called when Tomcat stops or redeploys
     * the app, so the database files are released (embedded Derby lets only one program open them).
     */
    public static synchronized void shutdown() {
        if (!driverLoaded) {
            return;
        }
        try {
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException ex) {
            // Derby reports a successful engine shutdown by throwing an SQLException with SQLState XJ015.
            if (!"XJ015".equals(ex.getSQLState())) {
                System.err.println("Derby shutdown problem: " + ex.getMessage());
            }
        }
        ClassLoader appClassLoader = DB.class.getClassLoader();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == appClassLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ignored) {
                    // Nothing else to clean up.
                }
            }
        }
        instance = null;
        driverLoaded = false;
    }
}
