/**
 * Project: ProjectWebStorefront
 * Purpose Details: Tomcat calls this listener when the web app starts and stops. On start it opens the
 *                  Derby database (running any new Flyway migrations) so problems show up right away in
 *                  the Tomcat log; on stop it shuts Derby down so the database files are released.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package core;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppLifecycleListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        try {
            DB.getInstance();
            context.log("[Storefront] Derby database ready at " + DB.DB_FOLDER);
        } catch (DatabaseUnavailableException ex) {
            // The app still starts; pages show a friendly message and retry on the next request.
            context.log("[Storefront] Database not ready yet: " + ex.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DB.shutdown();
        event.getServletContext().log("[Storefront] Derby database shut down.");
    }
}
