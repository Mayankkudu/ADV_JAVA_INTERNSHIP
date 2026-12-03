import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/sessionlogin")
public class SessionLoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        String savedUser = "";

        Cookie[] cookies = req.getCookies();

        if (cookies != null) {

            for (Cookie c : cookies) {

                if ("savedUser".equals(c.getName())) {

                    savedUser = c.getValue();

                    break;
                }
            }
        }

        // Only accept our demonstration usernames
        if (!"admin".equals(savedUser) &&
                !"student".equals(savedUser)) {

            savedUser = "";
        }

        out.println("<h1>Library Portal</h1>");

        out.println("<h2>Session Login</h2>");

        out.println("<form action='" +
                resp.encodeURL("sessionlogin") +
                "' method='post'>");

        out.println("Username: ");

        out.println("<input type='text' name='username' "
                + "value='" + savedUser + "' required>");

        out.println("<br><br>");

        out.println("Password: ");

        out.println("<input type='password' "
                + "name='password' required>");

        out.println("<br><br>");

        out.println("<input type='checkbox' name='remember'>"
                + "Remember Username");

        out.println("<br><br>");

        out.println("<button type='submit'>Login</button>");

        out.println("</form>");
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        String user = req.getParameter("username");

        String pass = req.getParameter("password");

        boolean valid = ("admin".equals(user) && "1234".equals(pass))
                ||
                ("student".equals(user) && "java123".equals(pass));

        if (valid) {

            HttpSession session = req.getSession();

            req.changeSessionId();

            session.setAttribute("user", user);

            session.setAttribute("authenticated", true);

            session.setMaxInactiveInterval(15 * 60);

            Cookie cookie = new Cookie(
                    "savedUser", user);

            cookie.setPath(req.getContextPath() + "/");

            cookie.setHttpOnly(true);

            cookie.setSecure(req.isSecure());

            if (req.getParameter("remember") != null) {

                cookie.setMaxAge(7 * 24 * 60 * 60);

            } else {

                cookie.setMaxAge(0);
            }

            resp.addCookie(cookie);

            resp.sendRedirect(
                    resp.encodeRedirectURL("dashboard"));

        } else {

            resp.setContentType("text/html;charset=UTF-8");

            PrintWriter out = resp.getWriter();

            out.println("<h2>Login Failed!</h2>");

            out.println("<p>Invalid username or password</p>");

            out.println("<a href='sessionlogin'>Try Again</a>");
        }
    }
}
