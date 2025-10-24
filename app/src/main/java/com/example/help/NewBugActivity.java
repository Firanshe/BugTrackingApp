package com.example.help;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NewBugActivity extends AppCompatActivity {

    private static final String TAG = "NewBugActivity";

    // UI Elements
    private TextInputEditText bugTitleInput, bugDescriptionInput;
    private RadioGroup priorityRadioGroup;
    private Button submitBugButton;
    private ProgressBar progressBar;
    private MaterialToolbar toolbar;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_bug);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        findViews();
        setupListeners();
    }

    private void findViews() {
        toolbar = findViewById(R.id.toolbar_new_bug);
        bugTitleInput = findViewById(R.id.bug_title_input);
        bugDescriptionInput = findViewById(R.id.bug_description_input);
        priorityRadioGroup = findViewById(R.id.priority_radio_group);
        submitBugButton = findViewById(R.id.submit_bug_button);
        progressBar = findViewById(R.id.new_bug_progress_bar);
    }

    private void setupListeners() {
        // Handle toolbar back button press
        toolbar.setNavigationOnClickListener(v -> finish());

        // Handle submit button click
        submitBugButton.setOnClickListener(v -> submitBugReport());
    }

    private void submitBugReport() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to report a bug.", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = bugTitleInput.getText().toString().trim();
        String description = bugDescriptionInput.getText().toString().trim();

        // --- Input Validation ---
        if (TextUtils.isEmpty(title)) {
            bugTitleInput.setError("Title cannot be empty.");
            bugTitleInput.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            bugDescriptionInput.setError("Description cannot be empty.");
            bugDescriptionInput.requestFocus();
            return;
        }

        setLoading(true);

        // --- Prepare Bug Data ---
        Map<String, Object> bug = new HashMap<>();
        bug.put("title", title);
        bug.put("description", description);
        bug.put("priority", getSelectedPriority());
        bug.put("status", "Open"); // All new bugs start as "Open"
        bug.put("reporterId", currentUser.getUid()); // Link the bug to the user
        bug.put("createdAt", FieldValue.serverTimestamp()); // Add a timestamp

        // --- Save to Firestore ---
        db.collection("bugs").add(bug)
                .addOnSuccessListener(documentReference -> {
                    setLoading(false);
                    Toast.makeText(NewBugActivity.this, "Bug reported successfully!", Toast.LENGTH_SHORT).show();
                    // Close the activity and return to the dashboard
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(NewBugActivity.this, "Error reporting bug. Please try again.", Toast.LENGTH_SHORT).show();
                });
    }

    private String getSelectedPriority() {
        int selectedId = priorityRadioGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.priority_low) {
            return "Low";
        } else if (selectedId == R.id.priority_high) {
            return "High";
        }
        // Default to Medium
        return "Medium";
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            submitBugButton.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            submitBugButton.setEnabled(true);
        }
    }
}
