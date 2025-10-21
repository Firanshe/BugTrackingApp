package com.example.help;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateBugActivity extends AppCompatActivity {

    private static final String TAG = "CreateBugActivity";

    private TextInputEditText bugTitleInput, bugDescriptionInput, bugExpectedInput, bugActualInput, bugLogsInput;
    private Spinner projectSpinner, prioritySpinner, severitySpinner;
    private Button saveBugButton, addStepButton, uploadScreenshotButton, cancelBugButton;
    private LinearLayout stepsContainer;
    private TextView deviceInfoText, toolbarTitle;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_bug);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        findViews();
        setupListeners();
        setupSpinners();
        toolbarTitle.setText("Report New Bug");
    }

    private void findViews() {
        bugTitleInput = findViewById(R.id.bug_title_input);
        projectSpinner = findViewById(R.id.bug_project_spinner);
        prioritySpinner = findViewById(R.id.bug_priority_spinner);
        severitySpinner = findViewById(R.id.bug_severity_spinner);
        saveBugButton = findViewById(R.id.save_bug_button);
        stepsContainer = findViewById(R.id.steps_container);
        cancelBugButton = findViewById(R.id.cancel_bug_button);
        bugDescriptionInput = findViewById(R.id.bug_description_input);
        toolbarTitle = findViewById(R.id.toolbar_title_create_bug);
    }

    private void setupListeners() {
        ImageButton backButton = findViewById(R.id.back_button_create_bug);
        backButton.setOnClickListener(v -> finish());
        cancelBugButton.setOnClickListener(v -> finish());

        // This is the most important change: the save button now calls a new Firestore method.
        saveBugButton.setOnClickListener(v -> saveBugToFirestore());
    }

    private void setupSpinners() {
        // You should fetch these from Firestore in the future
        ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"Select Project", "Mobile App V2", "Website Redesign"});
        projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        projectSpinner.setAdapter(projectsAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this, R.array.create_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        ArrayAdapter<CharSequence> severityAdapter = ArrayAdapter.createFromResource(this, R.array.filter_severity_array, android.R.layout.simple_spinner_item);
        severityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        severitySpinner.setAdapter(severityAdapter);
    }

    private void saveBugToFirestore() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String title = bugTitleInput.getText().toString().trim();

        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to report a bug.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(title)) {
            bugTitleInput.setError("Bug title cannot be empty.");
            bugTitleInput.requestFocus();
            return;
        }
        if (projectSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a project.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> bugDocument = new HashMap<>();
        bugDocument.put("title", title);
        bugDocument.put("description", bugDescriptionInput.getText().toString().trim());
        bugDocument.put("projectName", projectSpinner.getSelectedItem().toString());
        bugDocument.put("priority", prioritySpinner.getSelectedItem().toString());
        bugDocument.put("severity", severitySpinner.getSelectedItem().toString());
        bugDocument.put("status", "New");
        bugDocument.put("reporterId", currentUser.getUid());
        bugDocument.put("reporterName", currentUser.getDisplayName());
        bugDocument.put("createdAt", FieldValue.serverTimestamp());

        saveBugButton.setEnabled(false);
        Toast.makeText(this, "Saving bug...", Toast.LENGTH_SHORT).show();

        db.collection("bugs")
                .add(bugDocument)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Bug saved successfully with ID: " + documentReference.getId());
                    Toast.makeText(this, "Bug reported successfully!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving bug to Firestore", e);
                    Toast.makeText(this, "Error: Could not save bug. Check logs.", Toast.LENGTH_LONG).show();
                    saveBugButton.setEnabled(true);
                });
    }
}
