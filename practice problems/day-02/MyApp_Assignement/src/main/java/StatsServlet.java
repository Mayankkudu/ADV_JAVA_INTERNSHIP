import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/stats")
public class StatsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        ServletContext context = getServletContext();

        Date started = (Date) context.getAttribute("appStarted");

        AtomicInteger activeUsers = (AtomicInteger) context.getAttribute("activeUsers");

        int count = activeUsers == null
                ? 0
                : activeUsers.get();

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<h1>Application Statistics</h1>");

        out.println("<p>Application Started: "
                + started + "</p>");

        out.println("<p>Active Sessions: "
                + count + "</p>");

        out.println("<a href='stats'>Refresh Statistics</a>");

        out.println("<br><br>");

        out.println("<a href='sessionlogin'>Login</a>");
    }
}