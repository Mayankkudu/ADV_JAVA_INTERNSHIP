<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <% request.setCharacterEncoding("UTF-8"); String name=request.getParameter("name"); if (name !=null &&
            !name.trim().isEmpty()) { session.setAttribute("studentName", name); } %>

            <html>

            <body>

                <h2>Session Demonstration</h2>

                <form action="session.jsp" method="post">

                    Enter Student Name:
                    <input type="text" name="name" required>

                    <input type="submit" value="Save">

                </form>

                <h3>
                    Welcome,
                    <c:out value="${sessionScope.studentName}" />
                </h3>

            </body>

            </html>