package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText fullNameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private AutoCompleteTextView roleDropdownMenu;
    private Button signUpButton, backToLoginButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        fullNameEditText = findViewById(R.id.full_name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text_signup);
        passwordEditText = findViewById(R.id.password_edit_text_signup);
        confirmPasswordEditText = findViewById(R.id.confirm_password_edit_text);
        roleDropdownMenu = findViewById(R.id.role_dropdown_menu);
        signUpButton = findViewById(R.id.signup_button);
        backToLoginButton = findViewById(R.id.back_to_login_button);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        String[] roles = {"Tester", "Developer"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        roleDropdownMenu.setAdapter(adapter);

        signUpButton.setOnClickListener(v -> createAccount());
        backToLoginButton.setOnClickListener(v -> finish());
    }

    private void createAccount() {
        String fullName = fullNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        String role = roleDropdownMenu.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || role.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Firebase Auth successful - now update profile and save to Firestore
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                updateUserProfile(user, fullName, email, role);
                            }
                        } else {
                            Toast.makeText(SignUpActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void updateUserProfile(FirebaseUser user, String fullName, String email, String role) {
        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(fullName)
                .build();

        user.updateProfile(profileUpdates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("SignUp", "User profile updated with display name");
                        saveUserToFirestore(user, fullName, email, role);
                    } else {
                        Log.w("SignUp", "Failed to update profile, but still saving to Firestore");
                        saveUserToFirestore(user, fullName, email, role);
                    }
                });
    }

    private void saveUserToFirestore(FirebaseUser user, String fullName, String email, String role) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("fullName", fullName);
        userData.put("email", email);
        userData.put("role", role);
        userData.put("uid", user.getUid()); // Store Firebase UID
        userData.put("createdAt", System.currentTimeMillis());
        userData.put("lastLogin", System.currentTimeMillis());
        userData.put("displayName", fullName); // Add displayName for consistency

        // Use auto-generated document ID (like your empty documents) but WITH data
        db.collection("users")
                .add(userData)
                .addOnSuccessListener(documentReference -> {
                    Log.d("Firestore", "User saved to Firestore with ID: " + documentReference.getId());

                    // Also save to local UserManager
                    UserManager.getInstance().setLoggedInUsername(fullName);
                    UserManager.getInstance().setCurrentUserId(documentReference.getId());

                    Toast.makeText(SignUpActivity.this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SignUpActivity.this, DashboardActivity.class));
                    finishAffinity();
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error saving user to Firestore: " + e.getMessage());
                    Toast.makeText(SignUpActivity.this, "Account created but error saving details: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    // Still proceed to dashboard even if Firestore fails
                    proceedToDashboard(fullName);
                });
    }

    private void proceedToDashboard(String fullName) {
        // Save to local UserManager
        UserManager.getInstance().setLoggedInUsername(fullName);

        Intent intent = new Intent(SignUpActivity.this, DashboardActivity.class);
        startActivity(intent);
        finishAffinity();
    }
}