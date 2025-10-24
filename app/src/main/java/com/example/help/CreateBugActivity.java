// CreateBugActivity.java - CORRECTED
package com.example.help;

import android.app.Activity;import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CreateBugActivity extends AppCompatActivity {

    private static final String TAG = "CreateBugActivity";

    // --- UI Elements ---
    private TextInputEditText bugTitleInput, bugDescriptionInput, bugExpectedInput, bugActualInput, bugLogsInput;
    private Spinner projectSpinner, prioritySpinner, severitySpinner;
    private LinearLayout stepsContainer;
    private Button addStepButton, saveBugButton, cancelButton, uploadScreenshotButton;
    private TextView deviceInfoText;
    private ImageView screenshotPreview;
    private ImageButton backButton;

    // --- Firebase & Data ---
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseAuth mAuth;
    private Uri imageUri = null;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ArrayList<String> projectIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_bug);

        db = FirebaseFirestore.getInstance("bugtracking-db");
        storage = FirebaseStorage.getInstance();
        mAuth = FirebaseAuth.getInstance();

        findViews();
        setupListeners();
        setupSpinners();
        populateInitialData();
        setupImagePicker();
    }

    private void findViews() {
        backButton = findViewById(R.id.back_button_create_bug);
        bugTitleInput = findViewById(R.id.bug_title_input);

        // *** THIS IS THE FIX ***
        // The ID in the XML is "bug_project_spinner", not "projectSpinner".
        projectSpinner = findViewById(R.id.bug_project_spinner);
        // *** END OF FIX ***

        prioritySpinner = findViewById(R.id.bug_priority_spinner);
        severitySpinner = findViewById(R.id.bug_severity_spinner);
        bugDescriptionInput = findViewById(R.id.bug_description_input);
        stepsContainer = findViewById(R.id.steps_container);
        addStepButton = findViewById(R.id.add_step_button);
        bugExpectedInput = findViewById(R.id.bug_expected_input);
        bugActualInput = findViewById(R.id.bug_actual_input);
        deviceInfoText = findViewById(R.id.device_info_text);
        bugLogsInput = findViewById(R.id.bug_logs_input);
        saveBugButton = findViewById(R.id.save_bug_button);
        cancelButton = findViewById(R.id.cancel_bug_button);
        uploadScreenshotButton = findViewById(R.id.upload_screenshot_button);
        screenshotPreview = findViewById(R.id.screenshot_preview);
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> finish());
        cancelButton.setOnClickListener(v -> finish());
        addStepButton.setOnClickListener(v -> addStepField());
        uploadScreenshotButton.setOnClickListener(v -> openImagePicker());
        saveBugButton.setOnClickListener(v -> validateAndSaveBug());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_levels, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);
        prioritySpinner.setSelection(2); // Default to Medium

        ArrayAdapter<CharSequence> severityAdapter = ArrayAdapter.createFromResource(this,
                R.array.severity_levels, android.R.layout.simple_spinner_item);
        severityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        severitySpinner.setAdapter(severityAdapter);
        severitySpinner.setSelection(2); // Default to Medium
    }

    private void populateInitialData() {
        String deviceInfo = "OS: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                + "Model: " + Build.MANUFACTURER + " " + Build.MODEL;
        deviceInfoText.setText(deviceInfo);
        addStepField();

        List<String> projectNames = new ArrayList<>();
        projectNames.add("Select Project");
        ArrayAdapter<String> projectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        projectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        projectSpinner.setAdapter(projectAdapter);

        projectIds.clear();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.e(TAG, "FATAL: Current user is NULL when trying to load projects.");
            Toast.makeText(this, "ERROR: User is not logged in!", Toast.LENGTH_LONG).show();
            return;
        }

        Log.d(TAG, "Attempting to load projects from Firestore 'bugtracking-db'...");
        db.collection("projects").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Log.w(TAG, "SUCCESS, but found 0 projects in the 'projects' collection.");
                        Toast.makeText(this, "No projects found. Please create a project first.", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.d(TAG, "SUCCESS: Found " + queryDocumentSnapshots.size() + " projects.");
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String name = document.getString("name");
                            if (name != null) {
                                Log.d(TAG, "  - Adding project: " + name);
                                projectNames.add(name);
                                projectIds.add(document.getId());
                            } else {
                                Log.w(TAG, "  - Found a project document (" + document.getId() + ") but it has no 'name' field.");
                            }
                        }
                        projectAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "FAILURE: Error loading projects from Firestore.", e);
                    Toast.makeText(this, "Error loading projects: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void addStepField() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View stepView = inflater.inflate(R.layout.item_step_input, stepsContainer, false);
        ImageButton removeStepButton = stepView.findViewById(R.id.remove_step_button);
        removeStepButton.setOnClickListener(v -> {
            if (stepsContainer.getChildCount() > 1) {
                stepsContainer.removeView(stepView);
                updateStepNumbers();
            } else {
                Toast.makeText(this, "You must have at least one step.", Toast.LENGTH_SHORT).show();
            }
        });
        stepsContainer.addView(stepView);
        updateStepNumbers();
    }

    private void updateStepNumbers() {
        for (int i = 0; i < stepsContainer.getChildCount(); i++) {
            View view = stepsContainer.getChildAt(i);
            TextView numberTextView = view.findViewById(R.id.step_number_text);
            String stepNum = (i + 1) + ".";
            numberTextView.setText(stepNum);
        }
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        screenshotPreview.setImageURI(imageUri);
                        screenshotPreview.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void validateAndSaveBug() {
        if (TextUtils.isEmpty(bugTitleInput.getText())) {
            bugTitleInput.setError("Title cannot be empty.");
            bugTitleInput.requestFocus();
            return;
        }
        if (projectSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a project.", Toast.LENGTH_SHORT).show();
            return;
        }
        saveBugButton.setEnabled(false);
        saveBugButton.setText("Saving...");
        if (imageUri != null) {
            uploadImageAndSaveBug();
        } else {
            saveBugData(null);
        }
    }

    private void uploadImageAndSaveBug() {
        String filename = "bug_screenshots/" + UUID.randomUUID().toString();
        StorageReference screenshotRef = storage.getReference().child(filename);
        screenshotRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> screenshotRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> saveBugData(uri.toString())))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: Screenshot upload failed.", Toast.LENGTH_LONG).show();
                    saveBugButton.setEnabled(true);
                    saveBugButton.setText("Report Bug");
                });
    }

    private void saveBugData(String imageUrl) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to report a bug.", Toast.LENGTH_SHORT).show();
            saveBugButton.setEnabled(true);
            saveBugButton.setText("Report Bug");
            return;
        }

        List<String> steps = new ArrayList<>();
        for (int i = 0; i < stepsContainer.getChildCount(); i++) {
            EditText stepEditText = stepsContainer.getChildAt(i).findViewById(R.id.step_description_input);
            String stepText = stepEditText.getText().toString().trim();
            if (!stepText.isEmpty()) steps.add(stepText);
        }

        int selectedProjectPosition = projectSpinner.getSelectedItemPosition();
        if (selectedProjectPosition <= 0 || selectedProjectPosition > projectIds.size()) {
            Toast.makeText(this, "Invalid project selected.", Toast.LENGTH_SHORT).show();
            saveBugButton.setEnabled(true);
            saveBugButton.setText("Report Bug");
            return;
        }
        String selectedProjectId = projectIds.get(selectedProjectPosition - 1);

        Map<String, Object> bug = new HashMap<>();
        bug.put("title", bugTitleInput.getText().toString().trim());
        bug.put("projectId", selectedProjectId);
        bug.put("projectName", projectSpinner.getSelectedItem().toString());
        bug.put("priority", prioritySpinner.getSelectedItem().toString());
        bug.put("severity", severitySpinner.getSelectedItem().toString());
        bug.put("description", bugDescriptionInput.getText().toString().trim());
        bug.put("stepsToReproduce", steps);
        bug.put("expectedBehavior", bugExpectedInput.getText().toString().trim());
        bug.put("actualBehavior", bugActualInput.getText().toString().trim());
        bug.put("deviceInfo", deviceInfoText.getText().toString());
        bug.put("crashLog", bugLogsInput.getText().toString().trim());
        bug.put("reporterId", currentUser.getUid());
        bug.put("status", "Open");
        bug.put("createdAt", FieldValue.serverTimestamp());
        if (imageUrl != null) bug.put("screenshotUrl", imageUrl);

        db.collection("bugs").add(bug)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Bug reported successfully!", Toast.LENGTH_LONG).show();
                    setResult(Activity.RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving bug", e);
                    Toast.makeText(this, "Error: Failed to save bug: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    saveBugButton.setEnabled(true);
                    saveBugButton.setText("Report Bug");
                });
    }
}
