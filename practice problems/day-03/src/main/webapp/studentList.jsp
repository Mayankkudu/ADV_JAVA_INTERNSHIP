<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <html>

        <body>

            <h2>Student List</h2>

            <% String[] students={ "Rahul" , "Amit" , "Priya" , "Foram" , "Sneha" }; request.setAttribute("students",
                students); %>

                <table border="1" cellpadding="10">

                    <tr>
                        <th>Sr. No.</th>
                        <th>Student Name</th>
                    </tr>

                    <c:forEach var="student" items="${requestScope.students}" varStatus="status">

                        <tr>
                            <td>${status.count}</td>

                            <td>
                                <c:out value="${student}" />
                            </td>
                        </tr>

                    </c:forEach>

                </table>

        </body>

        </html>