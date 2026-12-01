import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/info")
public class InfoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/plain;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("Method: " + req.getMethod());

        out.println("URI: " + req.getRequestURI());

        out.println("Browser: " + req.getHeader("User-Agent"));

        out.println("Client IP: " + req.getRemoteAddr());

        out.println("Name param: " + req.getParameter("name"));
    }
}
