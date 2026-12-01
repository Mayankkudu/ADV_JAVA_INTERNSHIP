import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/getattributes")
public class GetAttributeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        displayAttributes(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        displayAttributes(req, resp);
    }

    private void displayAttributes(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        // Retrieve request attribute
        String message = (String) req.getAttribute("message");

        // Retrieve session attribute
        HttpSession session = req.getSession(false);

        String user = null;

        if (session != null) {
            user = (String) session.getAttribute("user");
        }

        // Retrieve application attribute
        ServletContext context = getServletContext();

        Integer visitors = (Integer) context.getAttribute("visitors");

        // Generate response
        resp.setContentType("text/plain;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("ATTRIBUTES IN SERVLET");
        out.println("---------------------");

        out.println("Request Attribute: " + message);

        out.println("Session Attribute: " + user);

        out.println("Application Attribute: " + visitors);
    }
}