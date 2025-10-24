package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";

    // --- Views from your XML layout ---
    private TextInputEditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    private AutoCompleteTextView roleDropdown;
    private Button signUpButton, backToLoginButton;

    // --- Firebase ---
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // This must match your XML file name
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        // --- THIS IS THE FIX ---
        // Connect to your specific "bugtracking-db" database instance.
        db = FirebaseFirestore.getInstance("bugtracking-db");
        // --- END OF FIX ---

        // --- Find views using YOUR specific IDs ---
        nameInput = findViewById(R.id.full_name_edit_text);
        emailInput = findViewById(R.id.email_edit_text_signup);
        passwordInput = findViewById(R.id.password_edit_text_signup);
        confirmPasswordInput = findViewById(R.id.confirm_password_edit_text);
        roleDropdown = findViewById(R.id.role_dropdown_menu);
        signUpButton = findViewById(R.id.signup_button);
        backToLoginButton = findViewById(R.id.back_to_login_button);

        // --- Setup Listeners and Dropdown ---
        setupDropdown();
        setupListeners();
    }

    private void setupDropdown() {
        // You can define these roles in your strings.xml for better practice
        String[] roles = new String[]{"Tester", "Developer", "Project Manager"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        roleDropdown.setAdapter(adapter);
    }

    private void setupListeners() {
        signUpButton.setOnClickListener(v -> registerUser());
        backToLoginButton.setOnClickListener(v -> finish()); // Simply closes this activity
    }

    private void registerUser() {
        // --- 1. Get all user input ---
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();
        String role = roleDropdown.getText().toString();

        // --- 2. Validate all inputs ---
        if (TextUtils.isEmpty(name)) {
            nameInput.setError("Full Name is required.");
            nameInput.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required.");
            emailInput.requestFocus();
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters.");
            passwordInput.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match.");
            confirmPasswordInput.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(role)) {
            roleDropdown.setError("Please select a role.");
            roleDropdown.requestFocus();
            return;
        }

        // Show progress (if you add a ProgressBar to your XML) and disable button
        signUpButton.setEnabled(false);
        Toast.makeText(this, "Creating Account...", Toast.LENGTH_SHORT).show();

        // --- 3. Create User in Firebase Auth ---
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "createUserWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        // --- 4. If Auth succeeds, save all details to Firestore ---
                        updateUserProfileAndFirestore(user, name, email, role);
                    } else {
                        // If Auth fails, show an error and re-enable button
                        Log.w(TAG, "createUserWithEmail:failure", task.getException());
                        Toast.makeText(SignUpActivity.this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        signUpButton.setEnabled(true);
                    }
                });
    }

    private void updateUserProfileAndFirestore(FirebaseUser user, String name, String email, String role) {
        // Update the user's display name in Firebase Auth
        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();

        // It's good practice to handle the user object being null
        if (user == null) {
            signUpButton.setEnabled(true);
            Toast.makeText(this, "Failed to get user after creation.", Toast.LENGTH_SHORT).show();
            return;
        }

        user.updateProfile(profileUpdates);

        // --- Create a document in the 'users' collection in Firestore ---
        Map<String, Object> userDocument = new HashMap<>();
        userDocument.put("displayName", name);
        userDocument.put("email", email);
        userDocument.put("role", role); // Save the selected role
        userDocument.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection("users").document(user.getUid())
                .set(userDocument)
                .addOnSuccessListener(aVoid -> {
                    // --- SUCCESS! NAVIGATE TO DASHBOARD ---
                    Log.d(TAG, "User document successfully created in Firestore.");
                    Toast.makeText(SignUpActivity.this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();

                    // Navigate to the Dashboard
                    Intent intent = new Intent(SignUpActivity.this, DashboardActivity.class);
                    // Clear the back stack so the user can't go back to the sign-up page
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish(); // Close the SignUpActivity
                })
                .addOnFailureListener(e -> {
                    // If Firestore fails, show an error and re-enable the button
                    Log.w(TAG, "Error creating user document in Firestore", e);
                    signUpButton.setEnabled(true);
                    Toast.makeText(SignUpActivity.this, "Error saving user profile.", Toast.LENGTH_SHORT).show();
                });
    }
}
