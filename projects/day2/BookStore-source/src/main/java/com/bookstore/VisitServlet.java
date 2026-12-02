package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/visit")
public class VisitServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        HttpSession s = r.getSession();
        Integer n = (Integer) s.getAttribute("visits");
        n = n == null ? 1 : n + 1;
        s.setAttribute("visits", n);

        Ui.start(r, p, "Visits");
        p.getWriter().print("<h1>Session Visit Counter</h1>"
                + "<p>You have visited this page <b>" + n + "</b> time(s) in this session.</p>");
        Ui.end(p);
    }
}
