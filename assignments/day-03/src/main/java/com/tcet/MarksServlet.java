package com.tcet;

import java.io.IOException;
import java.util.Locale;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/calculate")
public class MarksServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/marks.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String rawName = request.getParameter("name");
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Student name is required.");
            return;
        }

        try {
            int m1 = parseMark(request.getParameter("m1"));
            int m2 = parseMark(request.getParameter("m2"));
            int m3 = parseMark(request.getParameter("m3"));

            if (m1 < 0 || m1 > 100 ||
                    m2 < 0 || m2 > 100 ||
                    m3 < 0 || m3 > 100) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Marks must be between 0 and 100.");
                return;
            }

            int total = m1 + m2 + m3;
            double percentage = total / 3.0;
            String result = percentage >= 40 ? "PASS" : "FAIL";

            request.setAttribute("name", name);
            request.setAttribute("total", total);
            request.setAttribute("percentage", String.format(Locale.US, "%.2f", percentage));
            request.setAttribute("result", result);

            request.getRequestDispatcher("/resultMarks.jsp")
                    .forward(request, response);

        } catch (NumberFormatException ex) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter valid numeric marks.");
        }
    }

    private int parseMark(String value) {
        if (value == null) {
            throw new NumberFormatException("Missing mark");
        }
        return Integer.parseInt(value.trim());
    }
}
