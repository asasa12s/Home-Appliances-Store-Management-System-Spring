package com.appliances.web;

import com.appliances.data.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@org.springframework.stereotype.Controller
public class UserController {
    private final StoreMapper store;

    private final com.appliances.service.AccountService accounts;

    public UserController(StoreMapper store, com.appliances.service.AccountService accounts) {
        this.store = store;
        this.accounts = accounts;
    }

    @org.springframework.web.bind.annotation.GetMapping("/user")
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("logout".equals(action)) {
            handleLogout(request, response);
        } else if ("getProfilePicture".equals(action)) {
            getProfilePicture(request, response);
        } else {
            response.sendRedirect("index.jsp");
        }
    }

    @org.springframework.web.bind.annotation.PostMapping("/user")
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("register".equals(action)) {
            handleRegister(request, response);
        } else if ("login".equals(action)) {
            handleLogin(request, response);
        } else if ("logout".equals(action)) {
            handleLogout(request, response);
        } else if ("update-profile".equals(action)) {
            handleUpdateProfile(request, response);
        } else if ("uploadProfilePicture".equals(action)) {
            handleProfilePictureUpload(request, response);
        } else if ("change-password".equals(action)) {
            handleChangePassword(request, response);
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {

            // Check for duplicate username/email
            Rows rs = Rows.of(store.duplicateAccount(username, email));

            if (rs.next() && rs.getInt("value") > 0) {
                response.sendRedirect("register.jsp?error=Username or email already exists");
                return;
            }

            int result = accounts.register(username, email, password, fullname);

            if (result > 0) {
                response.sendRedirect("login.jsp?success=Registration successful! Please login.");
            } else {
                response.sendRedirect("register.jsp?error=Registration failed. Please try again.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("register.jsp?error=Registration failed: " + e.getMessage());
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {

            Rows rs = Rows.of(accounts.authenticate(username, password));

            if (rs.next()) {
                // Login successful - create session
                HttpSession session = request.getSession();
                request.changeSessionId();
                session.setAttribute("userId", rs.getInt("id"));
                session.setAttribute("username", rs.getString("username"));
                session.setAttribute("email", rs.getString("email"));
                session.setAttribute("fullName", rs.getString("full_name"));
                session.setAttribute("role", rs.getString("role"));
                session.setAttribute("created_at", rs.getTimestamp("created_at"));
                session.setAttribute("phone", rs.getString("phone"));
                session.setAttribute("address", rs.getString("address"));
                session.setAttribute("profilePicture", rs.getString("profile_picture"));
                session.setMaxInactiveInterval(30 * 60); // 30 minutes

                response.sendRedirect("index.jsp");
            } else {
                response.sendRedirect("login.jsp?error=Invalid username or password");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.jsp?error=Login failed: " + e.getMessage());
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect("index.jsp");
    }

    private void handleUpdateProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        try {

            int result = store.updateProfile(fullname, email, phone, address, userId);

            if (result > 0) {
                // Update session attributes
                session.setAttribute("fullName", fullname);
                session.setAttribute("email", email);
                session.setAttribute("phone", phone);
                session.setAttribute("address", address);

                response.sendRedirect("Profile.jsp?success=Profile updated successfully");
            } else {
                response.sendRedirect("Profile.jsp?error=Failed to update profile");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("Profile.jsp?error=Update failed: " + e.getMessage());
        }
    }

    private void handleProfilePictureUpload(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Please login first\"}");
            return;
        }

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try {
            Part filePart = request.getPart("profilePicture");
            if (filePart != null && filePart.getSize() > 0) {
                // Validate file type
                String contentType = filePart.getContentType();
                if (contentType == null || !java.util.Set.of("image/jpeg", "image/png", "image/gif", "image/webp").contains(contentType)) {
                    out.write("{\"success\":false,\"message\":\"Only image files are allowed\"}");
                    return;
                }

                // Validate file size (max 5MB)
                if (filePart.getSize() > 5 * 1024 * 1024) {
                    out.write("{\"success\":false,\"message\":\"File size should not exceed 5MB\"}");
                    return;
                }

                // Generate unique filename
                int userId = (Integer) session.getAttribute("userId");
                String fileName = "profile_" + userId + "_" + System.currentTimeMillis() + "." + contentType.substring(6).replace("jpeg", "jpg");

                // Create uploads directory if it doesn't exist
                String uploadPath = System.getenv("STORE_UPLOADS_DIR");
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdir();
                }

                // Save file
                String filePath = uploadPath + File.separator + fileName;
                filePart.write(filePath);

                // Update database

                // First, check if user has existing profile picture and delete it
                Rows rs = Rows.of(store.profilePicture(userId));

                if (rs.next()) {
                    String oldFileName = rs.getString("profile_picture");
                    if (oldFileName != null && !oldFileName.isEmpty()) {
                        // Delete old file
                        File oldFile = new File(uploadPath + File.separator + oldFileName);
                        if (oldFile.exists()) {
                            oldFile.delete();
                        }
                    }
                }

                // Update database with new filename
                store.updatePicture(fileName, userId);

                // Update session
                session.setAttribute("profilePicture", fileName);

                out.write("{\"success\":true,\"filename\":\"" + fileName + "\"}");
            } else {
                out.write("{\"success\":false,\"message\":\"No file uploaded\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.write("{\"success\":false,\"message\":\"Upload failed: " + e.getMessage() + "\"}");
        }
    }

    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String currentPassword = request.getParameter("current_password");
        String newPassword = request.getParameter("new_password");
        String confirmPassword = request.getParameter("confirm_password");

        // Validate inputs
        if (newPassword == null || newPassword.length() < 6) {
            response.sendRedirect("Profile.jsp?error=Password must be at least 6 characters long");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            response.sendRedirect("Profile.jsp?error=New passwords do not match");
            return;
        }

        try {

            if (accounts.changePassword(userId, currentPassword, newPassword)) {
                response.sendRedirect("Profile.jsp?success=Password changed successfully");
            } else {
                response.sendRedirect("Profile.jsp?error=Current password is incorrect");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("Profile.jsp?error=Password change failed: " + e.getMessage());
        }
    }

    private void getProfilePicture(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            int userId = (Integer) session.getAttribute("userId");

            Rows rs = Rows.of(store.profilePicture(userId));

            response.setContentType("application/json");
            PrintWriter out = response.getWriter();

            if (rs.next()) {
                String profilePicture = rs.getString("profile_picture");
                out.write("{\"profilePicture\":\"" + (profilePicture != null ? profilePicture : "") + "\"}");
            } else {
                out.write("{\"profilePicture\":\"\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Failed to get profile picture\"}");
        }
    }
}
