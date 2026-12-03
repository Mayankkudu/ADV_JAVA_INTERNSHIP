package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        HttpSession s = r.getSession(false);
        if (s != null) {
            s.invalidate();
        }
        p.sendRedirect(r.getContextPath() + "/index.html");
    }
}
