import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/visit")
public class VisitServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession();

        int count;

        synchronized (session) {

            Integer previous = (Integer) session.getAttribute("count");

            count = (previous == null)
                    ? 1
                    : previous + 1;

            session.setAttribute("count", count);
        }

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<h1>Session Visit Counter</h1>");

        out.println("<p>You have visited "
                + count
                + " times in this session.</p>");

        out.println("<a href='"
                + resp.encodeURL("visit")
                + "'>Visit Again</a>");

        out.println("<br><br>");

        out.println("<a href='"
                + resp.encodeURL("dashboard")
                + "'>Dashboard</a>");
    }
}