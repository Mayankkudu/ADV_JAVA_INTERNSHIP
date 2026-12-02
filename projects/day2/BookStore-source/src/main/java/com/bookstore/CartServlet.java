package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        HttpSession s = r.getSession();
        Map<String, Integer> cart = cart(s);
        Ui.start(r, p, "Cart");
        PrintWriter o = p.getWriter();
        o.print("<h1>Your Cart</h1>");
        double total = 0;

        if (cart.isEmpty()) {
            o.print("<p>Your cart is empty.</p>");
        } else {
            o.print("<table><tr><th>Book</th><th>Qty</th><th>Price</th><th>Action</th></tr>");
            for (var e : cart.entrySet()) {
                Book b = BookCatalog.find(e.getKey());
                if (b == null) {
                    continue;
                }
                double sub = b.price() * e.getValue();
                total += sub;
                o.print("<tr><td>" + Ui.e(b.title()) + "</td>"
                        + "<td>" + e.getValue() + "</td>"
                        + "<td>₹" + String.format("%.2f", sub) + "</td>"
                        + "<td><form method='post'>"
                        + "<input type='hidden' name='id' value='" + b.id() + "'>"
                        + "<button class='small' name='action' value='add'>+</button> "
                        + "<button class='small danger' name='action' value='remove'>Remove</button>"
                        + "</form></td></tr>");
            }
            o.print("</table>"
                    + "<h2>Total: ₹" + String.format("%.2f", total) + "</h2>"
                    + "<a class='button' href='checkout'>Checkout</a>");
        }

        Ui.end(p);
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) throws IOException {
        Map<String, Integer> c = cart(r.getSession());
        String id = r.getParameter("id");

        if (BookCatalog.find(id) != null) {
            if ("remove".equals(r.getParameter("action"))) {
                c.remove(id);
            } else {
                c.merge(id, 1, Integer::sum);
            }
        }

        p.sendRedirect(r.getContextPath() + "/cart");
    }

    @SuppressWarnings("unchecked")
    static Map<String, Integer> cart(HttpSession s) {
        Map<String, Integer> c = (Map<String, Integer>) s.getAttribute("cart");
        if (c == null) {
            c = new LinkedHashMap<>();
            s.setAttribute("cart", c);
        }
        return c;
    }
}
