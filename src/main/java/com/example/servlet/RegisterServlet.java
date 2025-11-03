package com.example.servlet;

import org.mindrot.jbcrypt.BCrypt;

import com.example.dao.DBConnection;
import com.example.dao.UserDAO;
import com.example.model.User;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

public class RegisterServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

	@Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String username = req.getParameter("username");
		String fullName = req.getParameter("fullName");
		String email = req.getParameter("email");
		String password = req.getParameter("password");
		String confirmPassword = req.getParameter("confirmPassword");

		// Validation
		if (username == null || username.trim().isEmpty() ||
		    email == null || email.trim().isEmpty() ||
		    password == null || password.trim().isEmpty()) {

			req.setAttribute("error", "All fields are required.");
			req.getRequestDispatcher("register.jsp").forward(req, resp);
		    return;
		}

		// Validate the email format
		if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
			req.setAttribute("error", "Invalid email format.");
		    req.getRequestDispatcher("register.jsp").forward(req, resp);
		    return;
		}

		// Validate password strength (min 8 chars, at least 1 number)
		if (!password.matches("^(?=.*[0-9]).{8,}$")) {
			req.setAttribute("error", "Password must be at least 8 characters and include a number.");
		    req.getRequestDispatcher("register.jsp").forward(req, resp);
		    return;
		}

		// Check if the passwords match
		if (!password.equals(confirmPassword)) {
			req.setAttribute("error", "Passwords do not match.");
			req.getRequestDispatcher("register.jsp").forward(req, resp);
		    return;
		}


        DBConnection dbc = DBConnection.fromContext(getServletContext());
        UserDAO dao = new UserDAO(dbc);

        try {
            if (dao.findByUsername(username).isPresent()) {
                req.setAttribute("error", "Username already exists");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }

            User u = new User();
            u.setUsername(username);
            u.setEmail(email);
            u.setFullName(fullName);
            u.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(12)));
            u.setRole("USER");

            dao.create(u);  // implement create() from UserDAO
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

}
