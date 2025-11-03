package com.example.servlet;

import com.example.dao.UserDAO;
import com.example.model.User;
import com.example.dao.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet("/changePassword")
public class ChangePasswordServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        // Initialize DB connection and DAO
        DBConnection db = DBConnection.fromContext(getServletContext());
        userDAO = new UserDAO(db);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");

        // Get form parameters
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        // Server side validation
        if (currentPassword == null || currentPassword.trim().isEmpty() ||
            newPassword == null || newPassword.trim().isEmpty() ||
            confirmPassword == null || confirmPassword.trim().isEmpty()) {

            request.setAttribute("passwordError", "All password fields are required.");
            request.getRequestDispatcher("profile.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("passwordError", "New passwords do not match.");
            request.getRequestDispatcher("profile.jsp").forward(request, response);
            return;
        }

        // Password strength validation (min 8 characters, and at least one number)
        if (!newPassword.matches("^(?=.*[0-9]).{8,}$")) {
            request.setAttribute("passwordError", "Password must be at least 8 characters and include a number.");
            request.getRequestDispatcher("profile.jsp").forward(request, response);
            return;
        }

        try {
            // Verify current password
            Optional<User> authenticatedUser = userDAO.authenticate(user.getUsername(), currentPassword);
            if (!authenticatedUser.isPresent()) {
                request.setAttribute("passwordError", "Current password is incorrect.");
                request.getRequestDispatcher("profile.jsp").forward(request, response);
                return;
            }

            // Hash new password and update in DB
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            user.setPasswordHash(hashedPassword);
            userDAO.updatePassword(user);

            request.setAttribute("passwordSuccess", "Password changed successfully!");
            request.getRequestDispatcher("profile.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Database error while changing password", e);
        }
    }
}
