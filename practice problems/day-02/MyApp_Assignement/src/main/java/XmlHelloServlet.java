import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;

public class XmlHelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String greeting = getServletConfig()
                .getInitParameter("greeting");

        String appName = getServletContext()
                .getInitParameter("appName");

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<h1>" + greeting + "</h1>");

        out.println("<h2>" + appName + "</h2>");

        out.println("<p>This servlet is configured using web.xml</p>");
    }
}