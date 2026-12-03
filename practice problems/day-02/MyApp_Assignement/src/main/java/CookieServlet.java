import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/cookie")
public class CookieServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        Cookie[] cookies = req.getCookies();

        String username = null;

        if (cookies != null) {

            for (Cookie c : cookies) {

                if ("demoUsername".equals(c.getName())) {

                    username = c.getValue();

                    break;
                }
            }
        }

        out.println("<h1>Cookie Demonstration</h1>");

        if ("asha".equals(username)) {

            out.println("<p>Cookie value: asha</p>");

        } else {

            out.println("<p>No demonstration cookie found.</p>");
        }

        out.println("<form action='cookie' method='post'>");

        out.println("<button name='action' value='create'>"
                + "Create Cookie</button>");

        out.println("<button name='action' value='delete'>"
                + "Delete Cookie</button>");

        out.println("</form>");
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        String action = req.getParameter("action");

        Cookie c;

        if ("create".equals(action)) {

            c = new Cookie("demoUsername", "asha");

            c.setMaxAge(7 * 24 * 60 * 60);

        } else if ("delete".equals(action)) {

            c = new Cookie("demoUsername", "");

            c.setMaxAge(0);

        } else {

            resp.sendError(400);

            return;
        }

        c.setPath(req.getContextPath() + "/");

        c.setHttpOnly(true);

        c.setSecure(req.isSecure());

        resp.addCookie(c);

        resp.sendRedirect("cookie");
    }
}