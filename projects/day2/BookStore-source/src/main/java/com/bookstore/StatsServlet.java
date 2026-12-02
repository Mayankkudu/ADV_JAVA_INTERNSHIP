package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/stats")
public class StatsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        Ui.start(r, p, "Statistics");
        AtomicInteger a = (AtomicInteger) getServletContext().getAttribute("activeSessions");
        p.getWriter().print("<h1>Application Statistics</h1>"
                + "<p>Application started: " + getServletContext().getAttribute("appStarted") + "</p>"
                + "<p>Active sessions: <b>" + (a == null ? 0 : a.get()) + "</b></p>"
                + "<p><a href='stats'>Refresh</a></p>");
        Ui.end(p);
    }
}
