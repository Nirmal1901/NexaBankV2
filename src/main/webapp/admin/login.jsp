<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<body>
<h2>Admin Portal</h2>
<div>Message: <% out.print(request.getParameter("msg")); %></div>
</body>
</html>
