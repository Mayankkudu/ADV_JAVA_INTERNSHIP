import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/footer")
public class FooterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        PrintWriter out = resp.getWriter();

        out.println("<hr>");

        out.println("<p>Advanced Java Internship</p>");

        out.println("<p>Library Portal - Day 2</p>");
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        doGet(req, resp);
    }
}