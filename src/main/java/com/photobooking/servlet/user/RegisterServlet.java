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
import com.photobooking.model.photographer.Photographer;
import com.photobooking.model.photographer.PhotographerManager;
import com.photobooking.model.photographer.PhotographerServiceManager;
import com.photobooking.util.ValidationUtil;
import com.photobooking.util.FileHandler;

import java.util.ArrayList;
import java.util.logging.Logger;
import java.util.logging.Level;


@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(RegisterServlet.class.getName());

    @Override
    public void init() throws ServletException {
        super.init();
        FileHandler.createDirectory("data");
        FileHandler.ensureFileExists("users.txt");
        FileHandler.ensureFileExists("photographers.txt");
        FileHandler.ensureFileExists("services.txt");
    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            switch (user.getUserType()) {
                case CLIENT:
                    response.sendRedirect(request.getContextPath() + "/client/dashboard.jsp");
                    break;
                case PHOTOGRAPHER:
                    response.sendRedirect(request.getContextPath() + "/photographer/dashboard.jsp");
                    break;
                case ADMIN:
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard.jsp");
                    break;
            }
            return;
        }

        request.getRequestDispatcher("/user/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = ValidationUtil.cleanInput(request.getParameter("fullName"));
        String username = ValidationUtil.cleanInput(request.getParameter("username"));
        String email = ValidationUtil.cleanInput(request.getParameter("email"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String userTypeStr = request.getParameter("userType");

        if (ValidationUtil.isNullOrEmpty(fullName) ||
                ValidationUtil.isNullOrEmpty(username) ||
                ValidationUtil.isNullOrEmpty(email) ||
                ValidationUtil.isNullOrEmpty(password) ||
                ValidationUtil.isNullOrEmpty(userTypeStr)) {

            request.setAttribute("errorMessage", "All fields are required");

            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidFullName(fullName)) {
            request.setAttribute("errorMessage", "Invalid full name format");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidUsername(username)) {
            request.setAttribute("errorMessage", "Invalid username format");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isValidPassword(password)) {
            request.setAttribute("errorMessage", "Password does not meet requirements");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Passwords do not match");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        UserManager userManager = new UserManager(getServletContext());

        if (userManager.getUserByUsername(username) != null) {
            request.setAttribute("errorMessage", "Username already exists");
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            return;
        }

        try {
            User.UserType userType;
            try {
                userType = User.UserType.valueOf(userTypeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                request.setAttribute("errorMessage", "Invalid user type");
                request.getRequestDispatcher("/user/register.jsp").forward(request, response);
                return;
            }

            User newUser = new User(username, password, email, fullName, userType);

            boolean registrationSuccess = userManager.addUser(newUser);

            if (registrationSuccess) {
                if (userType == User.UserType.PHOTOGRAPHER) {
                    try {
                        FileHandler.ensureFileExists("photographers.txt");

                        PhotographerManager photographerManager = new PhotographerManager();

                        Photographer photographer = new Photographer();
                        photographer.setUserId(newUser.getUserId());
                        photographer.setBusinessName(fullName + "'s Photography");
                        photographer.setBiography("Professional photographer offering various photography services.");
                        photographer.setSpecialties(new ArrayList<>());
                        photographer.getSpecialties().add("General");
                        photographer.setLocation("Not specified");
                        photographer.setBasePrice(100.0);
                        photographer.setEmail(email);

                        boolean photographerProfileCreated = photographerManager.addPhotographer(photographer);

                        if (photographerProfileCreated) {
                            LOGGER.info("Photographer profile created for user: " + username);

                            try {
                                FileHandler.ensureFileExists("services.txt");

                                PhotographerServiceManager serviceManager = new PhotographerServiceManager();
                                serviceManager.createDefaultServices(photographer.getPhotographerId());
                                LOGGER.info("Default services created for photographer: " + username);
                            } catch (Exception e) {
                                LOGGER.log(Level.WARNING, "Error creating default services: " + e.getMessage(), e);
                            }
                        } else {
                            LOGGER.log(Level.WARNING, "Failed to create photographer profile for user: " + username);
                        }
                    } catch (Exception e) {
                        LOGGER.log(Level.WARNING, "Error during photographer profile creation: " + e.getMessage(), e);
                    }
                }

                LOGGER.info("User registered successfully: " + username + " (" + userType + ")");

                HttpSession session = request.getSession(true);
                session.setAttribute("successMessage", "Registration successful! Please log in.");

                response.sendRedirect(request.getContextPath() + "/user/login.jsp");
            } else {
                request.setAttribute("errorMessage", "Registration failed. Please try again.");
                request.getRequestDispatcher("/user/register.jsp").forward(request, response);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during user registration: " + e.getMessage(), e);

            request.setAttribute("errorMessage", "An unexpected error occurred: " + e.getMessage());
            request.getRequestDispatcher("/user/register.jsp").forward(request, response);
        }
    }
}
