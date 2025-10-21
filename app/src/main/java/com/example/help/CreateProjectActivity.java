package com.example.help;

import android.content.Intent; // You need to import Intent
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class CreateProjectActivity extends AppCompatActivity {

    private static final String TAG = "CreateProjectActivity";

    // --- Views ---
    private ImageButton backButton;
    private TextInputEditText projectNameInput;
    private TextInputEditText projectDescriptionInput;
    private Button saveButton;
    private Button cancelButton;
    private Spinner statusSpinner, prioritySpinner;

    // --- Firebase ---
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_project);

        // --- Initialize Firebase ---
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // --- Find Views ---
        findViews();

        // --- Setup Spinners ---
        setupSpinners();

        // --- Setup Listeners ---
        setupListeners();
    }

    private void findViews() {
        backButton = findViewById(R.id.back_button_create_project);
        projectNameInput = findViewById(R.id.project_name_input);
        projectDescriptionInput = findViewById(R.id.project_description_input);
        saveButton = findViewById(R.id.save_project_button);
        cancelButton = findViewById(R.id.cancel_button);
        statusSpinner = findViewById(R.id.create_status_spinner);
        prioritySpinner = findViewById(R.id.create_priority_spinner);
    }

    private void setupSpinners() {
        // Use the new 'create' arrays instead of the 'filter' arrays.
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.create_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.create_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> finish());
        cancelButton.setOnClickListener(v -> finish());

        // The save button now calls the new Firestore method
        saveButton.setOnClickListener(v -> saveProjectToFirestore());
    }

    private void saveProjectToFirestore() {
        // --- 1. Get User Input and Validate ---
        String name = projectNameInput.getText().toString().trim();
        String description = projectDescriptionInput.getText().toString().trim();
        String status = statusSpinner.getSelectedItem().toString();
        String priority = prioritySpinner.getSelectedItem().toString();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to create a project.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(name)) {
            projectNameInput.setError("Project name cannot be empty.");
            projectNameInput.requestFocus();
            return;
        }

        // --- 2. Build the Project Document as a Map ---
        Map<String, Object> projectDocument = new HashMap<>();
        projectDocument.put("projectName", name);
        projectDocument.put("description", description);
        projectDocument.put("status", status);
        projectDocument.put("priority", priority);
        projectDocument.put("ownerId", currentUser.getUid());
        projectDocument.put("createdAt", FieldValue.serverTimestamp());

        // --- 3. Save the Document to the 'projects' Collection ---
        saveButton.setEnabled(false);
        Toast.makeText(this, "Saving project...", Toast.LENGTH_SHORT).show();

        db.collection("projects")
                .add(projectDocument)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Project saved successfully with ID: " + documentReference.getId());
                    Toast.makeText(this, "Project created successfully!", Toast.LENGTH_LONG).show();

                    // --- THIS IS THE FIX ---
                    // 1. Set a success result that the previous activity can receive.
                    setResult(RESULT_OK);
                    // 2. Now, close this activity and go back.
                    finish();
                    // --- END OF FIX ---

                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving project to Firestore", e);
                    Toast.makeText(this, "Error: Could not save project. Check logs.", Toast.LENGTH_LONG).show();
                    saveButton.setEnabled(true);
                });
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
