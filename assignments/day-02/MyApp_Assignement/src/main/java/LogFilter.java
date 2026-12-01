import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebFilter;
import java.io.IOException;

@WebFilter("/*")
public class LogFilter implements Filter {

    @Override
    public void init(FilterConfig config)
            throws ServletException {

        System.out.println("LogFilter initialized");
    }

    @Override
    public void doFilter(ServletRequest req,
            ServletResponse resp,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        long start = System.currentTimeMillis();

        System.out.println(
                "Request: " + request.getMethod()
                        + " " + request.getRequestURI());

        try {

            chain.doFilter(req, resp);

        } finally {

            long end = System.currentTimeMillis();

            System.out.println(
                    "Took " + (end - start) + " ms");
        }
    }

    @Override
    public void destroy() {

        System.out.println("LogFilter destroyed");
    }
}