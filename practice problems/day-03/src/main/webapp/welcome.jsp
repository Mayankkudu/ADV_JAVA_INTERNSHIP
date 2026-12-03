<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <html>

        <body>

            <c:choose>

                <c:when test="${param.username eq 'admin'
                        and param.password eq '1234'}">

                    <h2>
                        Welcome,
                        <c:out value="${param.username}" />!
                    </h2>

                    <p>Login Successful</p>

                </c:when>

                <c:otherwise>

                    <h2>Invalid Credentials</h2>

                    <a href="login.jsp">Try Again</a>

                </c:otherwise>

            </c:choose>

        </body>

        </html>