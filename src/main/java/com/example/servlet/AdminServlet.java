package com.example.servlet;

import com.example.dao.DBConnection;
import com.example.dao.UserDAO;
import com.example.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private UserDAO userDAO;
    private static final int PAGE_SIZE = 10;

    @Override
    public void init() throws ServletException {
        DBConnection db = DBConnection.fromContext(getServletContext());
        this.userDAO = new UserDAO(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect("login.jsp");
            return;
        }

        String search = request.getParameter("search");
        if (search == null) search = "";

        int page = 1;
        try {
            if (request.getParameter("page") != null) {
                page = Integer.parseInt(request.getParameter("page"));
                if (page < 1) page = 1;
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        int offset = (page - 1) * PAGE_SIZE;

        try {
            List<User> users = userDAO.getUsers(search, offset, PAGE_SIZE);
            int totalUsers = userDAO.getUserCount(search);
            int totalPages = (int) Math.ceil((double) totalUsers / PAGE_SIZE);

            request.setAttribute("users", users);
            request.setAttribute("search", search);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Unable to load users.");
        }

        request.getRequestDispatcher("admin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        int userId = Integer.parseInt(request.getParameter("userId"));
        String message = null;

        try {
            if ("delete".equals(action)) {
                if (userId == currentUser.getId()) {
                    message = "You cannot delete your own account!";
                } else {
                    userDAO.deleteUser(userId);
                    message = "User deleted successfully.";
                }
            } else if ("updateRole".equals(action)) {
                String newRole = request.getParameter("role");
                if (userId == currentUser.getId() && !"ADMIN".equalsIgnoreCase(newRole)) {
                    message = "You cannot remove your own ADMIN role!";
                } else {
                    userDAO.updateUserRole(userId, newRole);
                    message = "User role updated successfully.";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            message = "An error occurred while processing the action.";
        }

        session.setAttribute("adminMessage", message);
        response.sendRedirect(request.getContextPath() + "/admin");
    }
}
