package com.mobileapp.utils;

import com.mobileapp.model.User;

public class AuthUtils {
    private static User currentUser = null;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && "admin".equals(currentUser.getRole());
    }

    public static boolean isNormalUser() {
        return currentUser != null && "normal".equals(currentUser.getRole());
    }

    public static void logout() {
        currentUser = null;
    }

    // Validate email format
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // Simple email validation pattern
        String emailPattern = "[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";
        return email.matches(emailPattern);
    }

    // Validate phone number (basic validation - at least 7 digits)
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        // Remove any non-digit characters and check length
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 7;
    }

    // Validate password strength (at least 6 characters)
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // Validate full name (at least 2 characters)
    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }
}