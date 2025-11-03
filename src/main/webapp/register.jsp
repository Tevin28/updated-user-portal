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
<html>
<head>
    <title>User Registration</title>
    <style>
        body { font-family: Arial, sans-serif; background:#f9f9f9; display:flex; justify-content:center; align-items:center; height:100vh; }
        form { background:white; padding:30px; border-radius:8px; box-shadow:0 0 10px rgba(0,0,0,0.1); width:320px; }
        input[type=text], input[type=email], input[type=password] { width:100%; padding:8px; margin:10px 0; border-radius:4px; border:1px solid #ccc; }
        button { width:100%; padding:10px; background:#28a745; color:white; border:none; border-radius:4px; cursor:pointer; }
        button:hover { background:#218838; }
        .message { color:red; margin-bottom:10px; }
        p { text-align:center; font-size:14px; }
        a { color:#007bff; text-decoration:none; }
    </style>
</head>
<body>
    <form id="registerForm" action="<%= request.getContextPath() %>/register" method="post" onsubmit="return validateRegister()">
        <h2 style="text-align:center;">Register</h2>

        <% if (request.getAttribute("error") != null) { %>
            <div class="message"><%= request.getAttribute("error") %></div>
        <% } %>

        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">

        <input type="text" name="fullName" placeholder="Full Name" required>
        <input type="text" name="username" placeholder="Username" required>
        <input type="email" name="email" placeholder="Email" required>
        <input type="password" name="password" placeholder="Password" required minlength="8">
        <input type="password" name="confirmPassword" placeholder="Confirm Password" required minlength="8">

        <button type="submit">Register</button>

        <p>Already have an account? <a href="login.jsp">Login here</a></p>
    </form>

    <script>
        function validateRegister() {
            const form = document.getElementById('registerForm');
            const fullName = form.fullName.value.trim();
            const password = form.password.value;
            const confirmPassword = form.confirmPassword.value;
            const email = form.email.value;

            if (!fullName) {
                alert("Full Name cannot be empty.");
                return false;
            }

            if (password !== confirmPassword) {
                alert("Passwords do not match.");
                return false;
            }

            const passRegex = /^(?=.*[0-9]).{8,}$/;
            if (!passRegex.test(password)) {
                alert("Password must be at least 8 characters and include a number.");
                return false;
            }

            const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;
            if (!emailRegex.test(email)) {
                alert("Invalid email format.");
                return false;
            }

            return true;
        }
    </script>
</body>
</html>
