package com.pharmacy.config;

public final class SessionManager {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CASHIER = "CASHIER";

    private static String username;
    private static String fullName;
    private static String role;

    private SessionManager() {
    }

    public static void login(String username, String fullName, String role) {
        SessionManager.username = username;
        SessionManager.fullName = fullName;
        SessionManager.role = role;
    }

    public static void logout() {
        username = null;
        fullName = null;
        role = null;
    }

    public static String getUsername() {
        return username;
    }

    public static String getFullName() {
        return fullName;
    }

    public static String getRole() {
        return role;
    }

    public static boolean isLoggedIn() {
        return username != null && role != null;
    }

    public static boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    public static boolean isCashier() {
        return ROLE_CASHIER.equalsIgnoreCase(role);
    }
}
