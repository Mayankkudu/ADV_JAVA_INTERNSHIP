import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/header")
public class HeaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        PrintWriter out = resp.getWriter();

        out.println("<h1>Library Portal</h1>");

        out.println("<a href='index.html'>Home</a>");

        out.println(" | ");

        out.println("<a href='login.html'>Login</a>");

        out.println("<hr>");
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        doGet(req, resp);
    }
}
