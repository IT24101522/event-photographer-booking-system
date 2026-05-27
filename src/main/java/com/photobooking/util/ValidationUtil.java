package com.photobooking.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{3,20}$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    private static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,20}$";
    private static final String FULL_NAME_REGEX = "^[A-Za-z\\s'-]{2,50}$";
    private static final String PHONE_REGEX = "^\\+?[1-9]\\d{9,14}$";


    public static boolean isValidUsername(String username) {
        return username != null && Pattern.matches(USERNAME_REGEX, username);
    }


    public static boolean isValidEmail(String email) {
        return email != null && Pattern.matches(EMAIL_REGEX, email);
    }

    public static boolean isValidPassword(String password) {
        return password != null && Pattern.matches(PASSWORD_REGEX, password);
    }


    public static boolean isValidFullName(String fullName) {
        return fullName != null && Pattern.matches(FULL_NAME_REGEX, fullName);
    }


    public static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && Pattern.matches(PHONE_REGEX, phoneNumber);
    }


    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }


    public static String cleanInput(String input) {
        return input != null ? input.trim() : "";
    }


    public static boolean isValidAge(int age, int minAge) {
        return age >= minAge;
    }

    public static String sanitizeInput(String input) {
        if (input == null) return null;

        return input.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("&", "&amp;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#x27;");
    }
}