import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String user = req.getParameter("username");

        String pass = req.getParameter("password");

        if ("admin".equals(user) &&
                "1234".equals(pass)) {

            req.setAttribute("name", user);

            RequestDispatcher rd = req.getRequestDispatcher("/welcome");

            rd.forward(req, resp);

        } else {

            req.setAttribute(
                    "error",
                    "Invalid username or password");

            RequestDispatcher rd = req.getRequestDispatcher("/loginerror");

            rd.forward(req, resp);
        }
    }
}