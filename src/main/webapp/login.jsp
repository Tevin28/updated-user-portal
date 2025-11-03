<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.UUID" %>
<%
    // Generate CSRF token if not already in session
    String csrfToken = (String) session.getAttribute("csrfToken");
    if (csrfToken == null) {
        csrfToken = UUID.randomUUID().toString();
        session.setAttribute("csrfToken", csrfToken);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f9f9f9;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
        }
        form {
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 0 10px rgba(0,0,0,0.1);
            width: 300px;
        }
        input[type=text], input[type=password] {
            width: 100%;
            padding: 8px;
            margin: 10px 0;
            border-radius: 4px;
            border: 1px solid #ccc;
        }
        button {
            width: 100%;
            padding: 10px;
            background: #007bff;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }
        button:hover {
            background: #0056b3;
        }
        label { font-size: 14px; }
        .message { color: red; margin-bottom: 10px; }
        p { text-align: center; font-size: 14px; }
        a { color: #007bff; text-decoration: none; }
    </style>
</head>
<body>
    <form action="<%= request.getContextPath() %>/login" method="post">
        <h2 style="text-align:center;">User Login</h2>

        <% if (request.getAttribute("error") != null) { %>
            <div class="message"><%= request.getAttribute("error") %></div>
        <% } %>

        <!-- CSRF token -->
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">

        <!-- Username (prefilled if remembered) -->
        <input type="text" name="username" placeholder="Username" 
               value="<%= request.getAttribute("rememberedUsername") != null ? request.getAttribute("rememberedUsername") : "" %>" 
               required>

        <input type="password" name="password" placeholder="Password" required>

        <label>
            <input type="checkbox" name="remember"> Remember Me
        </label>

        <button type="submit">Login</button>

        <p>Don't have an account? <a href="<%= request.getContextPath() %>/register.jsp">Register here</a></p>
    </form>
</body>
</html>
