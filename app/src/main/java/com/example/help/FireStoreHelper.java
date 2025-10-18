package com.example.help;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

class FirestoreHelper {

    private static final String TAG = "FirestoreHelper";
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Fixed method to save user data properly
    public static void addUser(String email, String displayName) {
        Map<String, Object> user = new HashMap<>();
        user.put("email", email);
        user.put("displayName", displayName != null ? displayName : "");
        user.put("createdAt", System.currentTimeMillis());
        user.put("lastLogin", System.currentTimeMillis());

        db.collection("users")
                .add(user)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "User added successfully: " + email + " with ID: " + documentReference.getId());

                    // Also save the document ID to UserManager for future reference
                    UserManager.getInstance().setCurrentUserId(documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding user: " + email, e);
                });
    }

    // Method to update existing user document
    public static void updateUser(String documentId, String email, String displayName) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", email);
        userData.put("displayName", displayName != null ? displayName : "");
        userData.put("lastLogin", System.currentTimeMillis());

        db.collection("users").document(documentId)
                .set(userData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User data updated successfully for: " + email);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error updating user data for: " + email, e);
                });
    }

    // Method to get all users (for debugging)
    public static void getAllUsers() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "=== ALL REGISTERED USERS ===");
                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : task.getResult()) {
                            Log.d(TAG, "User ID: " + document.getId());
                            Log.d(TAG, "Data: " + document.getData());
                            Log.d(TAG, "----------------------------");
                        }
                        Log.d(TAG, "Total users: " + task.getResult().size());
                    } else {
                        Log.w(TAG, "Error getting users: ", task.getException());
                    }
                });
    }

    // Temporary method to fix empty user documents - call this once
    public static void fixEmptyUsers() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : task.getResult()) {
                            Map<String, Object> data = document.getData();
                            if (data.isEmpty()) {
                                // This document is empty, add basic data
                                Map<String, Object> userData = new HashMap<>();
                                userData.put("email", "unknown@example.com");
                                userData.put("displayName", "User " + document.getId());
                                userData.put("createdAt", System.currentTimeMillis());
                                userData.put("lastLogin", System.currentTimeMillis());
                                userData.put("needsUpdate", true); // Mark for proper update later

                                document.getReference().set(userData)
                                        .addOnSuccessListener(aVoid -> {
                                            Log.d(TAG, "Fixed empty user: " + document.getId());
                                        });
                            }
                        }
                    }
                });
    }

    // Temporary method to delete empty documents - run this once
    public static void cleanEmptyUsers() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : task.getResult()) {
                            Map<String, Object> data = document.getData();
                            if (data.isEmpty()) {
                                // Delete empty document
                                document.getReference().delete()
                                        .addOnSuccessListener(aVoid -> {
                                            Log.d(TAG, "Deleted empty user: " + document.getId());
                                        });
                            }
                        }
                    }
                });
    }

    // Quick test method
    public static void checkIfUsersExist() {
        db.collection("users")
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            Log.d(TAG, "No users found in Firestore");
                        } else {
                            Log.d(TAG, "Users collection exists with data");
                        }
                    }
                });
    }
}