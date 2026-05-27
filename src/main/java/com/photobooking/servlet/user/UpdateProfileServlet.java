package com.photobooking.servlet.user;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.photobooking.model.user.User;
import com.photobooking.model.user.UserManager;
import com.photobooking.util.ValidationUtil;

@WebServlet("/update-profile")
public class UpdateProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        String userId = (String) session.getAttribute("userId");

        UserManager userManager = new UserManager(getServletContext());
        User user = userManager.getUserById(userId);

        if (user == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        request.setAttribute("user", user);

        request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        String userId = (String) session.getAttribute("userId");

        UserManager userManager = new UserManager(getServletContext());
        User user = userManager.getUserById(userId);

        if (user == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        String email = ValidationUtil.cleanInput(request.getParameter("email"));
        String fullName = ValidationUtil.cleanInput(request.getParameter("fullName"));
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (ValidationUtil.isNullOrEmpty(email) || ValidationUtil.isNullOrEmpty(fullName)) {
            request.setAttribute("errorMessage", "Email and Full Name are required");
            request.setAttribute("user", user);
            request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format");
            request.setAttribute("user", user);
            request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isNullOrEmpty(newPassword)) {
            if (ValidationUtil.isNullOrEmpty(currentPassword) || !user.authenticate(currentPassword)) {
                request.setAttribute("errorMessage", "Current password is incorrect");
                request.setAttribute("user", user);
                request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
                return;
            }

            if (!ValidationUtil.isValidPassword(newPassword)) {
                request.setAttribute("errorMessage", "Invalid new password format");
                request.setAttribute("user", user);
                request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                request.setAttribute("errorMessage", "New passwords do not match");
                request.setAttribute("user", user);
                request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
                return;
            }

            user.setPassword(newPassword);
        }

        user.setEmail(email);
        user.setFullName(fullName);

        boolean updateSuccess = userManager.updateUser(user);

        if (updateSuccess) {
            session.setAttribute("user", user);
            session.setAttribute("username", user.getUsername());

            session.setAttribute("successMessage", "Profile updated successfully!");

            response.sendRedirect(request.getContextPath() + "/user/profile.jsp");
        } else {
            request.setAttribute("errorMessage", "Failed to update profile. Please try again.");
            request.setAttribute("user", user);
            request.getRequestDispatcher("/user/update-profile.jsp").forward(request, response);
        }
    }

}