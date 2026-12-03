import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/redirect")
public class RedirectServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        req.setAttribute(
                "message",
                "Hello from RedirectServlet");

        resp.sendRedirect(
                req.getContextPath() + "/login.html");
    }
}
