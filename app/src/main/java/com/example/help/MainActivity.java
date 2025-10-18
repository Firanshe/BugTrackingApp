package com.example.help;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginButton, registerButton;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private static final String TAG = "MainActivity";

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart called");
        // ✅ Auto-login if already signed in
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            Log.d(TAG, "User already logged in: " + currentUser.getEmail());
            // Update user in Firestore and go to dashboard
            updateUserInFirestore(currentUser);
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        } else {
            Log.d(TAG, "No user logged in");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate called");

        emailInput = findViewById(R.id.email_edit_text);
        passwordInput = findViewById(R.id.password_edit_text);
        loginButton = findViewById(R.id.login_button);
        registerButton = findViewById(R.id.signup_button);
        progressBar = findViewById(R.id.progressBar);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Login button
        loginButton.setOnClickListener(v -> {
            Log.d(TAG, "Login button clicked");
            loginUser();
        });

        // Go to SignUp
        registerButton.setOnClickListener(v -> {
            Log.d(TAG, "Register button clicked");
            Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        Log.d(TAG, "Login attempt for: " + email);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Invalid email");
            Log.d(TAG, "Invalid email format");
            return;
        }

        if (password.isEmpty() || password.length() < 6) {
            passwordInput.setError("Password must be 6+ characters");
            Log.d(TAG, "Invalid password");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false); // Disable button to prevent multiple clicks

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Firebase Auth successful");
                            // Login successful - save/update user in Firestore
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                Log.d(TAG, "User object retrieved: " + user.getEmail());
                                saveOrUpdateUserInFirestore(user);
                            } else {
                                Log.e(TAG, "User is null after successful auth");
                                proceedToDashboard();
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                            loginButton.setEnabled(true);
                            String errorMessage = task.getException() != null ?
                                    task.getException().getMessage() : "Unknown error";
                            Log.e(TAG, "Login failed: " + errorMessage);
                            Toast.makeText(MainActivity.this, "Login Failed: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveOrUpdateUserInFirestore(FirebaseUser user) {
        String email = user.getEmail();
        String displayName = user.getDisplayName();
        String uid = user.getUid();

        Log.d(TAG, "Saving/updating user in Firestore: " + email);

        // Create user data
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", email);
        userData.put("displayName", displayName != null ? displayName : email.split("@")[0]);
        userData.put("lastLogin", System.currentTimeMillis());
        userData.put("uid", uid);

        // Check if user already exists in Firestore by UID
        db.collection("users")
                .whereEqualTo("uid", uid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (!task.getResult().isEmpty()) {
                            // User exists - update their record
                            String documentId = task.getResult().getDocuments().get(0).getId();
                            Log.d(TAG, "User exists in Firestore, updating document: " + documentId);

                            db.collection("users").document(documentId)
                                    .set(userData) // This updates the existing document
                                    .addOnSuccessListener(aVoid -> {
                                        Log.d(TAG, "User updated in Firestore: " + email);
                                        proceedToDashboard();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e(TAG, "Error updating user in Firestore: " + e.getMessage());
                                        proceedToDashboard(); // Still proceed even if Firestore fails
                                    });
                        } else {
                            // User doesn't exist - create new record with auto-generated ID
                            Log.d(TAG, "User doesn't exist in Firestore, creating new record");
                            userData.put("createdAt", System.currentTimeMillis());
                            userData.put("role", "User"); // Default role
                            userData.put("fullName", displayName != null ? displayName : email.split("@")[0]);

                            db.collection("users")
                                    .add(userData)
                                    .addOnSuccessListener(documentReference -> {
                                        Log.d(TAG, "New user added to Firestore: " + email + " with ID: " + documentReference.getId());
                                        proceedToDashboard();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e(TAG, "Error adding user to Firestore: " + e.getMessage());
                                        proceedToDashboard(); // Still proceed even if Firestore fails
                                    });
                        }
                    } else {
                        Log.e(TAG, "Error checking if user exists in Firestore: " + task.getException());
                        proceedToDashboard(); // Proceed anyway
                    }
                });
    }

    private void updateUserInFirestore(FirebaseUser user) {
        String email = user.getEmail();
        String uid = user.getUid();

        Log.d(TAG, "Updating last login for user: " + email);

        Map<String, Object> userData = new HashMap<>();
        userData.put("lastLogin", System.currentTimeMillis());

        // Update user's last login time
        db.collection("users")
                .whereEqualTo("uid", uid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        String documentId = task.getResult().getDocuments().get(0).getId();
                        db.collection("users").document(documentId)
                                .update(userData)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "User last login updated: " + email);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Error updating user last login: " + e.getMessage());
                                });
                    } else {
                        // If user doesn't exist in Firestore but is authenticated, create them
                        Log.w(TAG, "User authenticated but not found in Firestore, creating new record");
                        saveOrUpdateUserInFirestore(user);
                    }
                });
    }

    private void proceedToDashboard() {
        Log.d(TAG, "Proceeding to dashboard");
        progressBar.setVisibility(View.GONE);
        loginButton.setEnabled(true);

        Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

        // Also save to local UserManager
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String username = user.getDisplayName() != null ? user.getDisplayName() : user.getEmail();
            UserManager.getInstance().setLoggedInUsername(username);
            Log.d(TAG, "Saved to UserManager: " + username);
        }

        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }
}