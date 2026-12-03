import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.WebInitParam;
import java.io.*;

@WebServlet(urlPatterns = "/admin", initParams = {
        @WebInitParam(name = "greeting", value = "Welcome Administrator!"),
        @WebInitParam(name = "role", value = "Admin")
})
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        ServletConfig config = getServletConfig();

        ServletContext context = getServletContext();

        String greeting = config.getInitParameter("greeting");

        String role = config.getInitParameter("role");

        String appName = context.getInitParameter("appName");

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<h1>" + greeting + "</h1>");

        out.println("<p>Role: " + role + "</p>");

        out.println("<p>Application: " + appName + "</p>");

        out.println("<p>Servlet Name: "
                + config.getServletName() + "</p>");

        out.println("<p>Server: "
                + context.getServerInfo() + "</p>");

        out.println("<p>Context Path: "
                + context.getContextPath() + "</p>");

        context.log("AdminServlet was called");
    }
}