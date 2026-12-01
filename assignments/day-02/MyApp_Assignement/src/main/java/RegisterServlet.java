import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        resp.sendRedirect("register.html");
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String name = req.getParameter("name");

        String gender = req.getParameter("gender");

        String city = req.getParameter("city");

        String[] skills = req.getParameterValues("skill");

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<h2>Registration Details</h2>");

        out.println("<p>Name: " + escape(name) + "</p>");

        out.println("<p>Gender: " + escape(gender) + "</p>");

        out.println("<p>City: " + escape(city) + "</p>");

        out.println("<p>Skills: " +
                (skills == null
                        ? "none"
                        : escape(String.join(", ", skills)))
                + "</p>");

        out.println("<a href='register.html'>Register Again</a>");
    }

    private String escape(String text) {

        if (text == null) {
            return "";
        }

        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
