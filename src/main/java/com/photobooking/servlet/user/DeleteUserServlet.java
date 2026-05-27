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

@WebServlet("/delete-account")
public class DeleteUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            return;
        }

        request.getRequestDispatcher("/user/delete-account.jsp").forward(request, response);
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
        String username = (String) session.getAttribute("username");

        String confirmDelete = request.getParameter("confirmDelete");
        String currentPassword = request.getParameter("currentPassword");

        if (!"yes".equals(confirmDelete)) {
            request.setAttribute("errorMessage", "Account deletion requires confirmation");
            request.getRequestDispatcher("/user/delete-account.jsp").forward(request, response);
            return;
        }

        UserManager userManager = new UserManager(getServletContext());

        User user = userManager.getUserById(userId);

        if (user == null || !user.authenticate(currentPassword)) {
            request.setAttribute("errorMessage", "Incorrect password. Account deletion cancelled.");
            request.getRequestDispatcher("/user/delete-account.jsp").forward(request, response);
            return;
        }

        try {
            boolean deleted = userManager.deleteUser(userId);

            if (deleted) {
                System.out.println("User account deleted: " + username + " (ID: " + userId + ")");

                session.invalidate();

                session = request.getSession(true);
                session.setAttribute("successMessage", "Your account has been permanently deleted.");

                response.sendRedirect(request.getContextPath() + "/index.jsp");
            } else {
                request.setAttribute("errorMessage", "Failed to delete account. Please try again.");
                request.getRequestDispatcher("/user/delete-account.jsp").forward(request, response);
            }
        } catch (Exception e) {
            System.err.println("Error during account deletion:");
            e.printStackTrace();

            request.setAttribute("errorMessage", "An unexpected error occurred: " + e.getMessage());
            request.getRequestDispatcher("/user/delete-account.jsp").forward(request, response);
        }
    }
}
