import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/removeattributes")
public class RemoveAttributeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        // Remove request attribute
        req.removeAttribute("message");

        // Remove session attribute
        HttpSession session = req.getSession(false);

        if (session != null) {
            session.removeAttribute("user");
        }

        // Remove application attribute
        getServletContext().removeAttribute("visitors");

        resp.sendRedirect(
                req.getContextPath() + "/getattributes");
    }
}