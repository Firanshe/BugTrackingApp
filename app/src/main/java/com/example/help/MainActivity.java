package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private TextView registerButton;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    // --- FIX: Add Firestore instance variable ---
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        // --- FIX: Initialize Firestore using the correct database name ---
        db = FirebaseFirestore.getInstance("bugtracking-db");

        emailInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.progressBar);

        loginButton.setOnClickListener(v -> loginUser());

        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            navigateToDashboard();
        }
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            if(TextUtils.isEmpty(email)) emailInput.setError("Email is required.");
            if(TextUtils.isEmpty(password)) passwordInput.setError("Password is required.");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "signInWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        // --- BEST PRACTICE: Always ensure user data exists in Firestore after login ---
                        saveOrUpdateUserInFirestore(user);
                    } else {
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(MainActivity.this, "Authentication failed. Please check your credentials.", Toast.LENGTH_LONG).show();
                        progressBar.setVisibility(View.GONE);
                        loginButton.setEnabled(true);
                    }
                });
    }

    /**
     * This method ensures a user document exists in Firestore.
     * If it doesn't, it creates one. If it does, it merges the data (non-destructive).
     */
    private void saveOrUpdateUserInFirestore(FirebaseUser user) {
        if (user == null) return;

        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", user.getUid());
        if (user.getDisplayName() != null) {
            userData.put("name", user.getDisplayName());
        }
        userData.put("email", user.getEmail());

        // SetOptions.merge() is crucial. It creates the document if it's missing,
        // or updates the fields if it exists, without deleting other fields like 'role' or 'teamIds'.
        db.collection("users").document(user.getUid())
                .set(userData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User data confirmed in Firestore.");
                    navigateToDashboard();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving user data to Firestore", e);
                    // Even if Firestore fails, the user is logged in. Proceed to the app.
                    navigateToDashboard();
                });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
