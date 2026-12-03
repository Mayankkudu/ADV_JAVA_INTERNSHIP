<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <html>

        <body>

            <h2>Student Result</h2>

            <c:set var="marks" value="85" />

            <p>Marks: ${marks}</p>

            <c:if test="${marks >= 40}">
                <p>Result: PASS</p>
            </c:if>

            <c:if test="${marks < 40}">
                <p>Result: FAIL</p>
            </c:if>

            <c:choose>

                <c:when test="${marks >= 75}">
                    <p>Grade: Distinction</p>
                </c:when>

                <c:when test="${marks >= 40}">
                    <p>Grade: Pass</p>
                </c:when>

                <c:otherwise>
                    <p>Grade: Fail</p>
                </c:otherwise>

            </c:choose>

        </body>

        </html>