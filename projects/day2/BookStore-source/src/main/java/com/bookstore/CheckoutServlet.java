package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        HttpSession s = r.getSession();
        Map<String, Integer> c = CartServlet.cart(s);
        Ui.start(r, p, "Checkout");
        PrintWriter o = p.getWriter();

        if (c.isEmpty()) {
            o.print("<h1>Checkout</h1><p>Cart is empty.</p>");
        } else {
            o.print("<h1>Checkout</h1><p>Review your order and confirm.</p>"
                    + "<form method='post'>"
                    + "<label>Delivery name</label><input name='name' required>"
                    + "<label>Address</label><input name='address' required>"
                    + "<button>Place Order</button>"
                    + "</form>");
        }

        Ui.end(p);
    }

    @Override
    protected void doPost(HttpServletRequest r, HttpServletResponse p) throws IOException {
        HttpSession s = r.getSession();
        Map<String, Integer> c = CartServlet.cart(s);
        double total = 0;

        for (var e : c.entrySet()) {
            Book b = BookCatalog.find(e.getKey());
            if (b != null) {
                total += b.price() * e.getValue();
            }
        }

        c.clear();
        Ui.start(r, p, "Order placed");
        p.getWriter().print("<h1>Order placed successfully</h1>"
                + "<div class='notice'>Thank you, " + Ui.e(r.getParameter("name"))
                + ". Your total is ₹" + String.format("%.2f", total) + ".</div>"
                + "<p><a href='catalogue'>Continue shopping</a></p>");
        Ui.end(p);
    }
}
