package com.bookstore;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/catalogue")
public class CatalogueServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest r, HttpServletResponse p) throws IOException {
        Ui.start(r, p, "Catalogue");
        PrintWriter o = p.getWriter();
        o.print("<h1>Book Catalogue</h1><div class='grid'>");

        for (Book b : BookCatalog.BOOKS) {
            o.print("<section class='book card'>"
                    + "<h2>" + Ui.e(b.title()) + "</h2>"
                    + "<p class='muted'>by " + Ui.e(b.author()) + "</p>"
                    + "<p class='price'>₹" + String.format("%.2f", b.price()) + "</p>"
                    + "<form method='post' action='cart'>"
                    + "<input type='hidden' name='id' value='" + b.id() + "'>"
                    + "<input type='hidden' name='action' value='add'>"
                    + "<button>Add to Cart</button>"
                    + "</form></section>");
        }

        o.print("</div>");
        Ui.end(p);
    }
}
