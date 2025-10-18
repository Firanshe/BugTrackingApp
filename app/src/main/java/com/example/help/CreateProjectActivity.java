package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class CreateProjectActivity extends AppCompatActivity {

    private ImageButton backButton;
    private TextInputEditText projectNameInput;
    private TextInputEditText projectDescriptionInput;
    private Button saveButton;
    private Button cancelButton;
    private Spinner statusSpinner, prioritySpinner; // NEW

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_project);

        // --- Find Views ---
        backButton = findViewById(R.id.back_button_create_project);
        projectNameInput = findViewById(R.id.project_name_input);
        projectDescriptionInput = findViewById(R.id.project_description_input);
        saveButton = findViewById(R.id.save_project_button);
        cancelButton = findViewById(R.id.cancel_button);
        statusSpinner = findViewById(R.id.create_status_spinner); // NEW
        prioritySpinner = findViewById(R.id.create_priority_spinner); // NEW

        // --- Setup Spinners ---
        // Use the same arrays from the filter bar, but remove "All"
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);


        // --- Setup Listeners ---
        backButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        saveButton.setOnClickListener(v -> {
            String name = projectNameInput.getText().toString().trim();
            String description = projectDescriptionInput.getText().toString().trim();

            // Get selected spinner values
            String status = statusSpinner.getSelectedItem().toString();
            String priority = prioritySpinner.getSelectedItem().toString();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Project name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Don't allow "All Statuses" or "All Priorities" to be saved
            if (status.equals("All Statuses") || priority.equals("All Priorities")) {
                Toast.makeText(this, "Please select a valid Status and Priority", Toast.LENGTH_SHORT).show();
                return;
            }


            // Put the new data into the intent
            Intent resultIntent = new Intent();
            resultIntent.putExtra("NEW_PROJECT_NAME", name);
            resultIntent.putExtra("NEW_PROJECT_DESC", description);
            resultIntent.putExtra("NEW_PROJECT_STATUS", status); // NEW
            resultIntent.putExtra("NEW_PROJECT_PRIORITY", priority); // NEW

            setResult(RESULT_OK, resultIntent);
            finish();
        });

        cancelButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_CANCELED);
        super.onBackPressed();
    }
}

