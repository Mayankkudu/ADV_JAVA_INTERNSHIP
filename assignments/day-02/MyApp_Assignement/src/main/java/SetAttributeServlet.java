import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/setattributes")
public class SetAttributeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        // Request scope
        req.setAttribute("message", "Hello from request");

        // Session scope
        HttpSession session = req.getSession();

        session.setAttribute("user", "Asha");

        // Application scope
        ServletContext context = getServletContext();

        context.setAttribute("visitors", 100);

        // Forward the same request
        RequestDispatcher rd = req.getRequestDispatcher("/getattributes");

        rd.forward(req, resp);
    }
}
