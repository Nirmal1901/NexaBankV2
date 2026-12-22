<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<body>
<%
    String lang = request.getParameter("lang");
    if (lang != null) {
        response.sendRedirect(lang);
    }
%>
<h3>Preferred Language: <%= request.getParameter("theme") %></h3>
</body>
</html>
