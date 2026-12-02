package com.bookstore;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.*;

@WebFilter("/*")
public class LogFilter implements Filter {

    @Override
    public void doFilter(ServletRequest q, ServletResponse p, FilterChain c)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) q;
        long t = System.currentTimeMillis();
        System.out.println("Request: " + r.getMethod() + " " + r.getRequestURI());

        try {
            c.doFilter(q, p);
        } finally {
            System.out.println("Took " + (System.currentTimeMillis() - t) + " ms");
        }
    }
}
