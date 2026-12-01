import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/loginerror")
public class ErrorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String error = (String) req.getAttribute("error");

        if (error == null) {
            resp.sendRedirect(
                    req.getContextPath() + "/login.html");
            return;
        }

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<html><body>");

        req.getRequestDispatcher("/header")
                .include(req, resp);

        out.println("<h2>Login Failed!</h2>");

        out.println("<p style='color:red'>"
                + error + "</p>");

        out.println("<a href='login.html'>Try Again</a>");

        req.getRequestDispatcher("/footer")
                .include(req, resp);

        out.println("</body></html>");
    }
}
