package com.bookstore;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.*;

@WebFilter(urlPatterns = { "/cart", "/checkout", "/logout", "/visit" })
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest q, ServletResponse p, FilterChain c)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) q;
        HttpSession s = r.getSession(false);

        if (s != null && Boolean.TRUE.equals(s.getAttribute("authenticated"))) {
            c.doFilter(q, p);
        } else {
            ((HttpServletResponse) p).sendRedirect(r.getContextPath() + "/login");
        }
    }
}
