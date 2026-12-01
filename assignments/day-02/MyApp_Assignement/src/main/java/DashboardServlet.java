import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("user") == null) {

            resp.sendRedirect("sessionlogin");

            return;
        }

        String user = (String) session.getAttribute("user");

        resp.setHeader("Cache-Control", "no-store");

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<h1>Library Portal Dashboard</h1>");

        out.println("<h2>Welcome, " + user + "</h2>");

        out.println("<p>You are logged in.</p>");

        out.println("<p>Session Timeout: "
                + session.getMaxInactiveInterval()
                + " seconds</p>");

        out.println("<a href='"
                + resp.encodeURL("visit")
                + "'>Visit Counter</a>");

        out.println("<br><br>");

        out.println("<a href='"
                + resp.encodeURL("stats")
                + "'>Application Statistics</a>");

        out.println("<br><br>");

        out.println("<a href='"
                + resp.encodeURL("cookie")
                + "'>Cookie Demonstration</a>");

        out.println("<br><br>");

        out.println("<a href='"
                + resp.encodeURL("attributes.html")
                + "'>Servlet Attributes</a>");

        out.println("<br><br>");

        out.println("<a href='"
                + resp.encodeURL("index.html")
                + "'>Home</a>");

        out.println("<br><br>");

        out.println("<form action='"
                + resp.encodeURL("logout")
                + "' method='post'>");

        out.println("<button type='submit'>Logout</button>");

        out.println("</form>");
    }
}