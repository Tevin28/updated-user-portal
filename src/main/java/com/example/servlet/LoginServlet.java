package com.example.servlet;

import com.example.dao.UserDAO;
import com.example.model.User;
import com.example.dao.DBConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO;
    private static final Logger logger = Logger.getLogger(LoginServlet.class.getName());

    @Override
    public void init() throws ServletException {
        DBConnection db = DBConnection.fromContext(getServletContext());
        userDAO = new UserDAO(db);
    }

    // Prefill username if "remember me" cookie exists
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("rememberUser".equals(c.getName())) {
                    request.setAttribute("rememberedUsername", c.getValue());
                    break;
                }
            }
        }

        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    // Login form submission (Post)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Username and password are required.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        boolean remember = "on".equals(request.getParameter("remember"));

        try {
            Optional<User> userOpt = userDAO.authenticate(username, password);

            if (userOpt.isPresent()) {
                User user = userOpt.get();

                // Create session and store the user object
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("lastAccessTime", System.currentTimeMillis() / 1000);

                // Set session timeout to 30 minutes
                session.setMaxInactiveInterval(30 * 60);

                // "Remember Me"(stores username for 7 days)
                if (remember) {
                    Cookie cookie = new Cookie("rememberUser", user.getUsername());
                    cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
                    cookie.setHttpOnly(true);
                    cookie.setPath(request.getContextPath());
                    response.addCookie(cookie);
                } else {
                    // Delete cookie if unchecked
                    Cookie cookie = new Cookie("rememberUser", "");
                    cookie.setMaxAge(0);
                    cookie.setPath(request.getContextPath());
                    response.addCookie(cookie);
                }

                // Log successful login
                logger.info("User '" + user.getUsername() + "' logged in successfully. Role: " + user.getRole());

                // ✅ Role-based redirect
                if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                    response.sendRedirect(request.getContextPath() + "/admin");
                } else {
                    response.sendRedirect(request.getContextPath() + "/profile");
                }

            } else {
                logger.warning("⚠Failed login attempt for username: " + username);
                request.setAttribute("error", "Invalid username or password");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error during login for username: " + username, e);
            request.setAttribute("error", "Internal server error. Please try again later.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}
