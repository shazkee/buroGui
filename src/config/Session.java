package config;

import Main.login;
import java.awt.Window;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class Session {

    private static String username;
    private static String fullName;
    private static String email;
    private static String role;

    public static void startSession(String name, String user, String userEmail, String userRole) {
        fullName = name;
        username = user;
        email = userEmail;
        role = userRole;
    }

    public static void setUsername(String user) {
        username = user;
    }

    public static void updateProfile(String name, String user, String userEmail) {
        fullName = name;
        username = user;
        email = userEmail;
    }

    public static void clearSession() {
        username = null;
        fullName = null;
        email = null;
        role = null;
        CartManager.clear();
    }

    public static boolean isLoggedIn() {
        return username != null && !username.trim().isEmpty();
    }

    public static boolean hasRole(String expectedRole) {
        return isLoggedIn()
                && role != null
                && role.equalsIgnoreCase(expectedRole);
    }

    public static boolean ensureAccess(JFrame frame, String expectedRole) {
        if (!isLoggedIn()) {
            redirectToLogin(frame, "Please login first.");
            return false;
        }

        if (expectedRole != null && !hasRole(expectedRole)) {
            redirectToLogin(frame, "Unauthorized access. Please login with a valid " + expectedRole + " account.");
            return false;
        }

        return true;
    }

    public static void logout(Window currentWindow) {
        clearSession();
        java.awt.EventQueue.invokeLater(() -> new login().setVisible(true));
        if (currentWindow != null) {
            currentWindow.dispose();
        }
    }

    private static void redirectToLogin(Window currentWindow, String message) {
        JOptionPane.showMessageDialog(currentWindow, message);
        logout(currentWindow);
    }

    public static String getUsername() {
        return username;
    }

    public static String getFullName() {
        return fullName;
    }

    public static String getEmail() {
        return email;
    }

    public static String getRole() {
        return role;
    }
}
