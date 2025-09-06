package utils;

import models.User;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class FakeAuthManager {

    // Predefined dummy users
    private static Map<String, String> users = new HashMap<>();

    static {
        users.put("john.doe@example.com", "Password123");
        users.put("jane.smith@example.com", "Password123");
        users.put("testuser@example.com", "Password123");
    }

    // Simulate normal login
    public static String login(User user) {
        String pwd = users.get(user.getEmail());
        if (pwd == null || !pwd.equals(user.getPassword())) {
            throw new RuntimeException("Login failed for user: " + user.getEmail());
        }
        String token = Base64.getEncoder().encodeToString((user.getEmail() + ":" + System.currentTimeMillis()).getBytes());
        user.setToken(token);
        return token;
    }

    // Simulate Google login
    public static String googleLogin(User user) {
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new RuntimeException("Email required for Google login");
        }
        String token = Base64.getEncoder().encodeToString((user.getEmail() + ":google:" + System.currentTimeMillis()).getBytes());
        user.setToken(token);
        return token;
    }
}
