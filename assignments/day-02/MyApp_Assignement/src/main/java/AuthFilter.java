import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebFilter;
import java.io.IOException;

@WebFilter(urlPatterns = {
        "/dashboard",
        "/cart",
        "/checkout"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req,
            ServletResponse resp,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        HttpServletResponse response = (HttpServletResponse) resp;

        HttpSession session = request.getSession(false);

        boolean loggedIn = session != null &&
                Boolean.TRUE.equals(
                        session.getAttribute("authenticated"))
                &&
                session.getAttribute("user") != null;

        if (loggedIn) {

            System.out.println("Access granted");

            chain.doFilter(req, resp);

        } else {

            System.out.println("Access denied");

            response.sendRedirect(
                    request.getContextPath() + "/sessionlogin");
        }
    }
}
