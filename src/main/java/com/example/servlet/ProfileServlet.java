package com.example.servlet;

import com.example.dao.UserDAO;
import com.example.model.User;
import com.example.dao.DBConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/profile")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,   // 1MB
        maxFileSize = 5 * 1024 * 1024,     // 5MB
        maxRequestSize = 10 * 1024 * 1024  // 10MB
)
public class ProfileServlet extends HttpServlet {

    private UserDAO userDAO;

    private File uploadDir;

    @Override
    public void init() throws ServletException {
        DBConnection db = DBConnection.fromContext(getServletContext());
        userDAO = new UserDAO(db);

        String absolutePath = getServletContext().getRealPath("/") + "WEB-INF/uploads/profile_pics";
        uploadDir = new File(absolutePath);
        if (!uploadDir.exists()) uploadDir.mkdirs();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        request.setAttribute("user", user);
        request.getRequestDispatcher("profile.jsp").forward(request, response);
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

        // Get form data
        String fullName = request.getParameter("fullName").trim();
        String email = request.getParameter("email").trim();
        String phone = request.getParameter("phone").trim();
        String address = request.getParameter("address").trim();

        Part profilePicPart = request.getPart("profilePic");
        String newProfilePicFileName = null;

        // Validate input
        String error = null;
        if (fullName.isEmpty() || email.isEmpty()) {
            error = "Full Name and Email are required.";
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            error = "Invalid email format.";
        }

        if (profilePicPart != null && profilePicPart.getSize() > 0) {
            String contentType = profilePicPart.getContentType();
            if (!contentType.startsWith("image/")) {
                error = "Uploaded file must be an image (PNG, JPG, GIF).";
            } else {
                // Generate a unique file name for pp
                String extension = getFileExtension(profilePicPart.getSubmittedFileName());
                newProfilePicFileName = UUID.randomUUID().toString() + extension;

                File file = new File(uploadDir, newProfilePicFileName);
                Files.copy(profilePicPart.getInputStream(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);

                // Delete the old pp if it exists
                if (user.getProfilePic() != null && !user.getProfilePic().isEmpty()) {
                    File oldFile = new File(uploadDir, user.getProfilePic());
                    if (oldFile.exists()) oldFile.delete();
                }

                user.setProfilePic(newProfilePicFileName);
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("user", user);
            request.getRequestDispatcher("profile.jsp").forward(request, response);
            return;
        }

        // Update the user object
        user.setFullName(fullName);
        user.setEmail(email);
        user.setAddress(address);

        try {
            userDAO.updateProfile(user);
            session.setAttribute("user", user); // update session
            request.setAttribute("success", "Profile updated successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error while updating profile.");
        }

        request.setAttribute("user", user);
        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

    private String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex >= 0) ? fileName.substring(dotIndex).toLowerCase() : "";
    }
}
