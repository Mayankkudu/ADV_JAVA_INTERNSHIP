package com.bookstore;

import jakarta.servlet.http.*;
import java.io.*;

public final class Ui {

    private Ui() {
    }

    public static String e(String s) {
        return s == null ? "" : s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static void start(HttpServletRequest r, HttpServletResponse p, String title) throws IOException {
        p.setContentType("text/html;charset=UTF-8");
        PrintWriter o = p.getWriter();
        o.print("<!doctype html><html><head><meta charset='UTF-8'><title>" + e(title)
                + "</title><link rel='stylesheet' href='" + r.getContextPath()
                + "/css/style.css'></head><body><nav class='nav'>"
                + "<a class='brand' href='" + r.getContextPath() + "/catalogue'>Online Book Store</a>"
                + "<a href='" + r.getContextPath() + "/catalogue'>Catalogue</a>"
                + "<a href='" + r.getContextPath() + "/cart'>Cart</a>"
                + "<a href='" + r.getContextPath() + "/stats'>Stats</a>");

        HttpSession s = r.getSession(false);
        if (s != null && Boolean.TRUE.equals(s.getAttribute("authenticated"))) {
            o.print("<a href='" + r.getContextPath() + "/logout'>Logout ("
                    + e((String) s.getAttribute("user")) + ")</a>");
        } else {
            o.print("<a href='" + r.getContextPath() + "/login'>Login</a>");
        }

        o.print("</nav><main class='wrap'><div class='card'>");
    }

    public static void end(HttpServletResponse p) throws IOException {
        p.getWriter().print("</div></main></body></html>");
    }
}
