package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        Ui.start(r, p, "Login");
        String saved = "";

        if (r.getCookies() != null) {
            for (Cookie c : r.getCookies()) {
                if ("rememberUser".equals(c.getName())) {
                    saved = c.getValue();
                }
            }
        }

        p.getWriter().print("<h1>Login</h1>"
                + "<form method='post'>"
                + "<label>Username</label><input name='username' value='" + Ui.e(saved) + "' required>"
                + "<label>Password</label><input name='password' type='password' required>"
                + "<label><input style='width:auto' type='checkbox' name='remember'> Remember username</label>"
                + "<button>Login</button>"
                + "</form>"
                + "<p class='muted'>Demo credentials: student / java123</p>");
        Ui.end(p);
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) throws IOException {
        String u = r.getParameter("username");
        String pw = r.getParameter("password");

        if ("student".equals(u) && "java123".equals(pw)) {
            HttpSession s = r.getSession();
            r.changeSessionId();
            s.setAttribute("user", u);
            s.setAttribute("authenticated", true);
            s.setAttribute("visits", 0);

            if (r.getParameter("remember") != null) {
                Cookie c = new Cookie("rememberUser", u);
                c.setMaxAge(7 * 24 * 3600);
                c.setPath(r.getContextPath().isEmpty() ? "/" : r.getContextPath());
                p.addCookie(c);
            }

            p.sendRedirect(r.getContextPath() + "/catalogue");
        } else {
            Ui.start(r, p, "Login failed");
            p.getWriter().print("<div class='error'>Invalid credentials.</div>"
                    + "<p><a href='login'>Try again</a></p>");
            Ui.end(p);
        }
    }
}
