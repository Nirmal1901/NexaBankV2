<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<body>
<%
    String lang = request.getParameter("lang");
    if (lang != null) {
        String target = "en".equals(lang) ? "/bank/main.jsp?lang=en"
                : "fr".equals(lang) ? "/bank/main.jsp?lang=fr"
                : null;
        if (target != null) {
            response.sendRedirect(target);
        }
    }
%>
<h3>Preferred Language: <c:out value="${param.theme}"/></h3>
</body>
</html>
