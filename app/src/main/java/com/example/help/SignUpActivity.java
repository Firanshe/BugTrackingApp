package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FieldValue; // Import FieldValue
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions; // Import SetOptions

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";

    private TextInputEditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    private AutoCompleteTextView roleDropdown;
    private Button signUpButton, backToLoginButton;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        // This is correct! Always specify your database name.
        db = FirebaseFirestore.getInstance("bugtracking-db");

        nameInput = findViewById(R.id.full_name_edit_text);
        emailInput = findViewById(R.id.email_edit_text_signup);
        passwordInput = findViewById(R.id.password_edit_text_signup);
        confirmPasswordInput = findViewById(R.id.confirm_password_edit_text);
        roleDropdown = findViewById(R.id.role_dropdown_menu);
        signUpButton = findViewById(R.id.signup_button);
        backToLoginButton = findViewById(R.id.back_to_login_button);

        setupDropdown();
        setupListeners();
    }

    private void setupDropdown() {
        String[] roles = new String[]{"Tester", "Developer", "Project Manager"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        roleDropdown.setAdapter(adapter);
    }

    private void setupListeners() {
        signUpButton.setOnClickListener(v -> registerUser());
        backToLoginButton.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();
        String role = roleDropdown.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || password.length() < 6 || !password.equals(confirmPassword) || TextUtils.isEmpty(role)) {
            // Your validation logic is good, just simplified the check
            if (TextUtils.isEmpty(name)) nameInput.setError("Full Name is required.");
            if (TextUtils.isEmpty(email)) emailInput.setError("Email is required.");
            if (password.length() < 6) passwordInput.setError("Password must be at least 6 characters.");
            if (!password.equals(confirmPassword)) confirmPasswordInput.setError("Passwords do not match.");
            if (TextUtils.isEmpty(role)) roleDropdown.setError("Please select a role.");
            return;
        }

        signUpButton.setEnabled(false);
        Toast.makeText(this, "Creating Account...", Toast.LENGTH_SHORT).show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "createUserWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        updateUserProfileAndFirestore(user, name, email, role);
                    } else {
                        Log.w(TAG, "createUserWithEmail:failure", task.getException());
                        Toast.makeText(SignUpActivity.this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        signUpButton.setEnabled(true);
                    }
                });
    }

    private void updateUserProfileAndFirestore(FirebaseUser user, String name, String email, String role) {
        if (user == null) {
            signUpButton.setEnabled(true);
            Toast.makeText(this, "Failed to get user after creation.", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();
        user.updateProfile(profileUpdates);

        Map<String, Object> userDocument = new HashMap<>();
        // BEST PRACTICE: Also store the UID in the document itself for easier queries later.
        userDocument.put("uid", user.getUid());
        userDocument.put("name", name); // Use 'name' instead of 'displayName' for consistency
        userDocument.put("email", email);
        userDocument.put("role", role);
        userDocument.put("createdAt", FieldValue.serverTimestamp());

        // Use SetOptions.merge() to be safe, though .set() is fine for new users.
        db.collection("users").document(user.getUid())
                .set(userDocument, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User document successfully created in Firestore.");
                    Toast.makeText(SignUpActivity.this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(SignUpActivity.this, DashboardActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error creating user document in Firestore", e);
                    signUpButton.setEnabled(true);
                    Toast.makeText(SignUpActivity.this, "Error saving user profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
