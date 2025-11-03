<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.example.model.User" %>
<%@ page import="java.util.List" %>
<%
    List<User> users = (List<User>) request.getAttribute("users");
    int currentPage = request.getAttribute("currentPage") != null ? (Integer) request.getAttribute("currentPage") : 1;
    int totalPages = request.getAttribute("totalPages") != null ? (Integer) request.getAttribute("totalPages") : 1;
    String searchParam = (String) request.getAttribute("search");

    String adminMessage = (String) session.getAttribute("adminMessage");
    if (adminMessage != null) session.removeAttribute("adminMessage");

    String csrfToken = (String) session.getAttribute("csrfToken");
    if (csrfToken == null) {
        csrfToken = java.util.UUID.randomUUID().toString();
        session.setAttribute("csrfToken", csrfToken);
    }
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Admin Dashboard</title>
<style>
    body { font-family: Arial, sans-serif; max-width: 1000px; margin: auto; padding: 20px; background-color: #f9f9f9; }
    .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    h2 { margin: 0; color: #333; }
    form { margin: 0; }
    button { padding: 5px 12px; background-color: #007bff; color: white; border: none; cursor: pointer; border-radius: 4px; }
    button:hover { background-color: #0056b3; }
    input[type=text] { padding: 6px; width: 220px; border: 1px solid #ccc; border-radius: 4px; }
    .message { padding: 10px; margin-bottom: 15px; border-radius: 4px; }
    .success { background-color: #d4edda; color: #155724; }
    .error { background-color: #f8d7da; color: #721c24; }
    table { width: 100%; border-collapse: collapse; margin-top: 15px; background-color: white; }
    th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }
    th { background-color: #f2f2f2; }
    select { padding: 4px; border-radius: 4px; }
    .pagination { margin-top: 20px; text-align: center; }
    .pagination a { padding: 5px 10px; border: 1px solid #ccc; margin: 0 2px; text-decoration: none; color: #333; border-radius: 4px; }
    .pagination a.active { background-color: #007bff; color: white; border-color: #007bff; }
    .actions form { display: inline-block; margin: 0; }
    .logout-container { text-align:right; }
</style>
</head>
<body>

<div class="header">
    <h2>Admin Dashboard</h2>
    <div class="logout-container">
        <form method="post" action="logout">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <button type="submit">Logout</button>
        </form>
    </div>
</div>

<% if (adminMessage != null) { %>
    <div class="message success"><%= adminMessage %></div>
<% } %>

<form method="get" action="admin" style="margin-bottom: 15px;">
    <input type="text" name="search" placeholder="Search by username or email" value="<%= searchParam != null ? searchParam : "" %>">
    <button type="submit">Search</button>
</form>

<table>
    <thead>
        <tr>
            <th>ID</th>
            <th>Username</th>
            <th>Full Name</th>
            <th>Email</th>
            <th>Role</th>
            <th>Update Role</th>
            <th>Delete</th>
        </tr>
    </thead>
    <tbody>
        <% if (users != null && !users.isEmpty()) {
            for (User u : users) { %>
                <tr>
                    <td><%= u.getId() %></td>
                    <td><%= u.getUsername() %></td>
                    <td><%= u.getFullName() %></td>
                    <td><%= u.getEmail() %></td>
                    <td><%= u.getRole() %></td>
                    <td>
                        <form method="post" action="admin" class="actions">
                            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                            <input type="hidden" name="userId" value="<%= u.getId() %>">
                            <input type="hidden" name="action" value="updateRole">
                            <select name="role">
                                <option value="USER" <%= "USER".equals(u.getRole()) ? "selected" : "" %>>USER</option>
                                <option value="ADMIN" <%= "ADMIN".equals(u.getRole()) ? "selected" : "" %>>ADMIN</option>
                            </select>
                            <button type="submit">Update</button>
                        </form>
                    </td>
                    <td>
                        <% if (u.getId() != ((User)session.getAttribute("user")).getId()) { %>
                            <form method="post" action="admin" class="actions" onsubmit="return confirm('Are you sure you want to delete this user?');">
                                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                                <input type="hidden" name="userId" value="<%= u.getId() %>">
                                <input type="hidden" name="action" value="delete">
                                <button type="submit" style="background-color:#dc3545;">Delete</button>
                            </form>
                        <% } else { %>
                            N/A
                        <% } %>
                    </td>
                </tr>
        <%  }
        } else { %>
            <tr><td colspan="7" style="text-align:center;">No users found.</td></tr>
        <% } %>
    </tbody>
</table>

<div class="pagination">
    <% for (int i = 1; i <= totalPages; i++) { %>
        <a href="admin?page=<%= i %>&search=<%= searchParam != null ? searchParam : "" %>" class="<%= (i == currentPage) ? "active" : "" %>"><%= i %></a>
    <% } %>
</div>

</body>
</html>