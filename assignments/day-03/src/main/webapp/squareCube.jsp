<%@ page contentType="text/html;charset=UTF-8" %>

    <html>

    <body>

        <h2>Square and Cube Calculator</h2>

        <%! int square(int n) { return n * n; } int cube(int n) { return n * n * n; } %>

            <% int number=5; %>

                <p>Number: <%= number %>
                </p>

                <p>Square: <%= square(number) %>
                </p>

                <p>Cube: <%= cube(number) %>
                </p>

    </body>

    </html>