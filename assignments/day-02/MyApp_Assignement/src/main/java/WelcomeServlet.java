import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/welcome")
public class WelcomeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String name = (String) req.getAttribute("name");

        if (name == null) {
            resp.sendRedirect(
                    req.getContextPath() + "/login.html");
            return;
        }

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<html><body>");

        req.getRequestDispatcher("/header")
                .include(req, resp);

        out.println("<h2>Login Successful!</h2>");

        out.println("<p>Welcome, " + name + "</p>");

        out.println("<p>You have successfully logged in.</p>");

        out.println("<a href='login.html'>Back to Login</a>");

        req.getRequestDispatcher("/footer")
                .include(req, resp);

        out.println("</body></html>");
    }

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        resp.sendRedirect(
                req.getContextPath() + "/login.html");
    }
}