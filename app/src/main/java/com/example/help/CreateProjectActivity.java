package com.example.help;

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

    // --- FIX 1: Use the ProjectRepository instead of a direct Firestore instance ---
    private ProjectRepository projectRepository;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_project);

        // --- Initialize Repository and Auth ---
        projectRepository = new ProjectRepository(); // Initialize the repository
        mAuth = FirebaseAuth.getInstance();

        // --- Find Views, Setup Spinners, and Setup Listeners ---
        findViews();
        setupSpinners();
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
        // This part is already correct.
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
        saveButton.setOnClickListener(v -> saveProject()); // Changed method name for clarity
    }

    // --- FIX 2: This method now uses the ProjectRepository ---
    private void saveProject() {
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

        // --- 2. Use the Repository's createProject method ---
        saveButton.setEnabled(false); // Disable button to prevent double clicks
        Toast.makeText(this, "Saving project...", Toast.LENGTH_SHORT).show();

        // The repository's createProject method already handles the logic of building the Map
        projectRepository.createProject(name, description, currentUser.getUid(), status, priority)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Project saved with ID: " + documentReference.getId());
                    Toast.makeText(this, "Project created successfully!", Toast.LENGTH_LONG).show();

                    // Notify the previous activity that a new project was created
                    setResult(RESULT_OK);
                    finish(); // Close this screen and go back
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving project", e);
                    Toast.makeText(this, "Error: Could not save project.", Toast.LENGTH_LONG).show();
                    saveButton.setEnabled(true); // Re-enable the button on failure
                });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
