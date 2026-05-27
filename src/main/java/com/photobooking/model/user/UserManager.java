package com.photobooking.model.user;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.ServletContext;
import com.photobooking.util.FileHandler;
import com.photobooking.util.ValidationUtil;

public class UserManager {
    private static final String USER_FILE_NAME = "users.txt";
    private List<User> users;
    private ServletContext servletContext;


    public UserManager() {
        this(null);
    }

    public UserManager(ServletContext servletContext) {
        this.servletContext = servletContext;
        this.users = new ArrayList<>();

        if (servletContext != null) {
            FileHandler.setServletContext(servletContext);
        }

        loadUsers();
    }

    private void loadUsers() {
        FileHandler.ensureFileExists(USER_FILE_NAME);

        List<String> lines = FileHandler.readLines(USER_FILE_NAME);

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            User user = User.fromFileString(line);
            if (user != null) {
                users.add(user);
            }
        }

        System.out.println("Total users loaded: " + users.size());
    }

    private boolean saveUsers() {
        FileHandler.deleteFile(USER_FILE_NAME);

        for (User user : users) {
            FileHandler.appendLine(USER_FILE_NAME, user.toFileString());
        }

        return true;
    }

    public boolean addUser(User user) {
        if (!validateUserInput(user)) {
            return false;
        }

        if (getUserByUsername(user.getUsername()) != null) {
            System.out.println("Username already exists: " + user.getUsername());
            return false;
        }

        users.add(user);
        return saveUsers();
    }

    private boolean validateUserInput(User user) {
        if (!ValidationUtil.isValidUsername(user.getUsername())) {
            System.out.println("Invalid username format");
            return false;
        }

        if (!ValidationUtil.isValidEmail(user.getEmail())) {
            System.out.println("Invalid email format");
            return false;
        }

        if (user.getPassword() != null && !ValidationUtil.isValidPassword(user.getPassword())) {
            System.out.println("Invalid password format");
            return false;
        }

        return true;
    }

    public User getUserById(String userId) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    public User getUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getUsersByType(User.UserType userType) {
        return users.stream()
                .filter(user -> user.getUserType() == userType)
                .collect(Collectors.toList());
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public boolean updateUser(User updatedUser) {
        if (!validateUserInput(updatedUser)) {
            return false;
        }

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(updatedUser.getUserId())) {
                users.set(i, updatedUser);
                return saveUsers();
            }
        }

        return false;
    }

    public boolean deleteUser(String userId) {
        boolean removed = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(userId)) {
                users.remove(i);
                removed = true;
                break;
            }
        }
        return removed && saveUsers();
    }


    public User authenticateUser(String username, String password) {
        User user = getUserByUsername(username);
        if (user != null && user.authenticate(password) && user.isActive()) {
            return user;
        }
        return null;
    }

    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;

        FileHandler.setServletContext(servletContext);

        users.clear();
        loadUsers();
    }
}