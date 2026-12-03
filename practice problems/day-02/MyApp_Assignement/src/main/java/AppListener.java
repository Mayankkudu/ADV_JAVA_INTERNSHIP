import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebListener;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class AppListener implements
        ServletContextListener,
        HttpSessionListener {

    private final AtomicInteger activeUsers = new AtomicInteger(0);

    @Override
    public void contextInitialized(ServletContextEvent e) {

        ServletContext context = e.getServletContext();

        context.setAttribute("appStarted", new Date());

        context.setAttribute("activeUsers", activeUsers);

        System.out.println("Application started");
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {

        System.out.println("Application stopped");
    }

    @Override
    public void sessionCreated(HttpSessionEvent e) {

        int n = activeUsers.incrementAndGet();

        System.out.println("Session created");

        System.out.println("Active sessions: " + n);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent e) {

        int n = activeUsers.decrementAndGet();

        System.out.println("Session destroyed");

        System.out.println("Active sessions: " + n);
    }
}