package com.example.help;

public class UserManager {
    private static UserManager instance;
    private String loggedInUsername;
    private String currentUserId; // Added field for Firestore document ID

    private UserManager() {
        // Private constructor for singleton pattern
    }

    public static synchronized UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public String getLoggedInUsername() {
        return loggedInUsername;
    }

    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;
    }

    // Added methods for Firestore document ID
    public String getCurrentUserId() {
        return currentUserId;
    }

    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    public void clearData() {
        loggedInUsername = null;
        currentUserId = null; // Also clear the user ID
    }
}