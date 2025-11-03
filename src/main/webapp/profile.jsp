<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.example.model.User" %>
<%@ page import="java.util.UUID" %>
<%
    // Ensure user is logged in
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    // Generate CSRF token if not already in session
    String csrfToken = (String) session.getAttribute("csrfToken");
    if (csrfToken == null) {
        csrfToken = UUID.randomUUID().toString();
        session.setAttribute("csrfToken", csrfToken);
    }

    // Profile picture URL
    String profilePic = user.getProfilePic() != null && !user.getProfilePic().isEmpty()
                        ? request.getContextPath() + "/profile-pic?file=" + user.getProfilePic()
                        : "default-avatar.png"; // fallback
%>
<!DOCTYPE html>
<html>
<head>
    <title>User Profile</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #f0f4f8;
            display: flex;
            justify-content: center;
            align-items: flex-start;
            min-height: 100vh;
            padding-top: 40px;
            margin: 0;
        }
        .profile-container {
            background: #ffffff;
            padding: 40px 30px;
            border-radius: 10px;
            box-shadow: 0 8px 20px rgba(0,0,0,0.15);
            width: 500px;
        }
        h2, h3 { color: #333; text-align: center; }
        h3 { margin-top: 30px; }
        input[type="text"], input[type="email"], input[type="password"], input[type="file"] {
            width: 100%;
            padding: 12px;
            margin: 8px 0 20px 0;
            border: 1px solid #ccc;
            border-radius: 6px;
            box-sizing: border-box;
            transition: 0.3s;
        }
        input:focus { border-color: #007bff; box-shadow: 0 0 5px rgba(0,123,255,0.5); outline: none; }
        input[type="submit"] {
            width: 100%;
            padding: 12px;
            background-color: #007bff;
            color: #fff;
            border: none;
            border-radius: 6px;
            font-size: 16px;
            cursor: pointer;
            transition: background 0.3s;
            margin-top: 10px;
        }
        input[type="submit"]:hover { background-color: #0056b3; }
        .message { padding: 12px; border-radius: 6px; margin-bottom: 20px; text-align: center; font-weight: bold; }
        .success { background-color: #d4edda; color: #155724; }
        .error { background-color: #f8d7da; color: #721c24; }
        .logout-btn { background-color: #dc3545; margin-top: 20px; }
        .logout-btn:hover { background-color: #a71d2a; }
        .form-section { border-bottom: 1px solid #ccc; padding-bottom: 20px; margin-bottom: 20px; }
        .profile-pic { width: 120px; height: 120px; border-radius: 50%; object-fit: cover; margin-bottom: 15px; border: 2px solid #007bff; }
    </style>
</head>
<body>
<div class="profile-container">
    <h2>Welcome, <%= user.getFullName() %>!</h2>

    <% if (request.getAttribute("success") != null) { %>
        <div class="message success"><%= request.getAttribute("success") %></div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <div class="message error"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="form-section">
        <h3>Update Profile</h3>
        <form id="profileForm" action="<%= request.getContextPath() %>/profile" 
              method="post" enctype="multipart/form-data" onsubmit="return validateProfile()">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">

            <div style="text-align:center;">
                <img src="<%= profilePic %>" alt="Profile Picture" class="profile-pic">
            </div>
            <input type="file" name="profilePic" accept="image/*">

            <input type="text" name="fullName" value="<%= user.getFullName() %>" placeholder="Full Name" required>
            <input type="email" name="email" value="<%= user.getEmail() %>" placeholder="Email" required>
            <input type="text" name="phone" value="<%= user.getPhone() != null ? user.getPhone() : "" %>" placeholder="Phone">
            <input type="text" name="address" value="<%= user.getAddress() != null ? user.getAddress() : "" %>" placeholder="Address">

            <input type="submit" value="Update Profile">
        </form>
    </div>

    <script>
        function validateProfile() {
            const form = document.forms["profileForm"];
            const fullName = form.fullName.value.trim();
            const email = form.email.value.trim();
            if (!fullName || !email) { alert("Full Name and Email cannot be empty."); return false; }
            const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;
            if (!emailRegex.test(email)) { alert("Invalid email format."); return false; }
            return true;
        }
    </script>

    <div class="form-section">
        <h3>Change Password</h3>
        <form id="passwordForm" action="<%= request.getContextPath() %>/changePassword" method="post" onsubmit="return validatePassword()">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <input type="password" name="currentPassword" placeholder="Current Password" required>
            <input type="password" name="newPassword" placeholder="New Password" required minlength="8">
            <input type="password" name="confirmPassword" placeholder="Confirm New Password" required minlength="8">
            <input type="submit" value="Change Password">
        </form>
    </div>

    <script>
        function validatePassword() {
            const form = document.getElementById('passwordForm');
            const newPassword = form.newPassword.value;
            const confirmPassword = form.confirmPassword.value;
            if (newPassword !== confirmPassword) { alert("New passwords do not match."); return false; }
            const passRegex = /^(?=.*[0-9]).{8,}$/;
            if (!passRegex.test(newPassword)) { alert("Password must be at least 8 characters and include a number."); return false; }
            return true;
        }
    </script>

    <form action="<%= request.getContextPath() %>/logout" method="post">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <input type="submit" class="logout-btn" value="Logout">
    </form>
</div>
</body>
</html>
