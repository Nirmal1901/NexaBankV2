<%@ page contentType="text/html;charset=UTF-8" language="java" %>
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
<h3>Preferred Language: <%= org.owasp.encoder.Encode.forHtml(request.getParameter("theme")) %></h3>
</body>
</html>
