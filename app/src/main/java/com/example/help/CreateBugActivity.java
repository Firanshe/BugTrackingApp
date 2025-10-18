package com.example.help;

import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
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
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CreateBugActivity extends AppCompatActivity {

    private static final int PICK_IMAGES_REQUEST = 1;

    // View references
    private TextInputEditText bugTitleInput, bugDescriptionInput, bugExpectedInput, bugActualInput, bugLogsInput;
    private Spinner projectSpinner, prioritySpinner, severitySpinner;
    private Button saveBugButton, addStepButton, uploadScreenshotButton, cancelBugButton;
    private LinearLayout stepsContainer;
    private TextView deviceInfoText, toolbarTitle;

    // Data holders
    private ArrayList<Uri> screenshotUris = new ArrayList<>();
    private BugItem existingBug = null;
    private int existingBugIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_bug);

        // --- Find all views ---
        findViews();

        // --- Check for Edit Mode ---
        if (getIntent().hasExtra("BUG_INDEX")) {
            existingBugIndex = getIntent().getIntExtra("BUG_INDEX", -1);
            if (existingBugIndex != -1) {
                existingBug = BugManager.getInstance().getBugList().get(existingBugIndex);
            }
        }

        // --- Setup Listeners ---
        setupListeners();

        // --- Setup Spinners ---
        setupSpinners();

        // --- Populate fields based on mode (New vs. Edit) ---
        if (existingBug != null) {
            toolbarTitle.setText("Edit Bug");
            populateFieldsForEdit();
        } else {
            toolbarTitle.setText("Report New Bug");
            populateDeviceInfo();
            addFirstStepField();
        }
    }

    private void findViews() {
        bugTitleInput = findViewById(R.id.bug_title_input);
        projectSpinner = findViewById(R.id.bug_project_spinner);
        prioritySpinner = findViewById(R.id.bug_priority_spinner);
        severitySpinner = findViewById(R.id.bug_severity_spinner);
        saveBugButton = findViewById(R.id.save_bug_button);
        addStepButton = findViewById(R.id.add_step_button);
        stepsContainer = findViewById(R.id.steps_container);
        deviceInfoText = findViewById(R.id.device_info_text);
        cancelBugButton = findViewById(R.id.cancel_bug_button);
        uploadScreenshotButton = findViewById(R.id.upload_screenshot_button);
        bugDescriptionInput = findViewById(R.id.bug_description_input);
        bugExpectedInput = findViewById(R.id.bug_expected_input);
        bugActualInput = findViewById(R.id.bug_actual_input);
        bugLogsInput = findViewById(R.id.bug_logs_input);
        toolbarTitle = findViewById(R.id.toolbar_title_create_bug);
    }

    private void setupListeners() {
        ImageButton backButton = findViewById(R.id.back_button_create_bug);
        backButton.setOnClickListener(v -> finish());
        cancelBugButton.setOnClickListener(v -> finish());
        addStepButton.setOnClickListener(v -> addStepField(null));
        uploadScreenshotButton.setOnClickListener(v -> openGallery());
        saveBugButton.setOnClickListener(v -> saveBug());
    }

    private void populateFieldsForEdit() {
        bugTitleInput.setText(existingBug.bugName);
        bugDescriptionInput.setText(existingBug.bugDescription);
        bugExpectedInput.setText(existingBug.expectedBehaviour);
        bugActualInput.setText(existingBug.actualBehaviour);
        bugLogsInput.setText(existingBug.crashLogs);
        deviceInfoText.setText(existingBug.deviceInfo);

        // Set spinner selections
        setSpinnerSelection(projectSpinner, existingBug.projectName);
        setSpinnerSelection(prioritySpinner, existingBug.priority);
        setSpinnerSelection(severitySpinner, existingBug.severity);

        // Populate steps
        stepsContainer.removeAllViews();
        if (existingBug.stepsToReproduce != null && !existingBug.stepsToReproduce.isEmpty()) {
            for (String step : existingBug.stepsToReproduce) {
                addStepField(step);
            }
        } else {
            addFirstStepField();
        }

        // Populate screenshots
        if (existingBug.screenshotUris != null) {
            for (String uriString : existingBug.screenshotUris) {
                screenshotUris.add(Uri.parse(uriString));
            }
            uploadScreenshotButton.setText(screenshotUris.size() + " IMAGES ATTACHED");
        }
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(Intent.createChooser(intent, "Select Pictures"), PICK_IMAGES_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK && data != null) {
            screenshotUris.clear();
            final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
            if (data.getClipData() != null) {
                ClipData clipData = data.getClipData();
                for (int i = 0; i < clipData.getItemCount(); i++) {
                    Uri imageUri = clipData.getItemAt(i).getUri();
                    screenshotUris.add(imageUri);
                    getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
                }
            } else if (data.getData() != null) {
                Uri imageUri = data.getData();
                screenshotUris.add(imageUri);
                getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
            }
            Toast.makeText(this, screenshotUris.size() + " images selected.", Toast.LENGTH_SHORT).show();
            uploadScreenshotButton.setText(screenshotUris.size() + " IMAGES ATTACHED");
        }
    }

    private void setupSpinners() {
        // Project Spinner
        List<String> projectNames = new ArrayList<>();
        projectNames.add("Select Project");
        for (ProjectItem item : ProjectManager.getInstance().getProjectList()) {
            projectNames.add(item.projectName);
        }
        ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        projectSpinner.setAdapter(projectsAdapter);

        // Priority Spinner
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this, R.array.filter_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        // Severity Spinner
        ArrayAdapter<CharSequence> severityAdapter = ArrayAdapter.createFromResource(this, R.array.filter_severity_array, android.R.layout.simple_spinner_item);
        severityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        severitySpinner.setAdapter(severityAdapter);
    }

    private void populateDeviceInfo() {
        String appVersion = "Unknown";
        try {
            PackageInfo pInfo = this.getPackageManager().getPackageInfo(this.getPackageName(), 0);
            appVersion = pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("CreateBugActivity", "PackageManager.NameNotFoundException: " + e.getMessage());
        }
        String deviceInfo = "OS Version: " + Build.VERSION.RELEASE + "\n" +
                "Device Model: " + Build.MANUFACTURER + " " + Build.MODEL + "\n" +
                "App Version: " + appVersion;
        deviceInfoText.setText(deviceInfo);
    }

    private void addFirstStepField() {
        addStepField(null);
    }

    private void addStepField(@Nullable String text) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View stepView = inflater.inflate(R.layout.item_step_input, stepsContainer, false);
        EditText stepDescription = stepView.findViewById(R.id.step_description_input);
        if (text != null) {
            stepDescription.setText(text);
        }
        ImageButton removeButton = stepView.findViewById(R.id.remove_step_button);
        removeButton.setOnClickListener(v -> {
            stepsContainer.removeView(stepView);
            updateStepNumbers();
        });
        stepsContainer.addView(stepView);
        updateStepNumbers();
    }

    private void updateStepNumbers() {
        for (int i = 0; i < stepsContainer.getChildCount(); i++) {
            View stepView = stepsContainer.getChildAt(i);
            TextView stepNumber = stepView.findViewById(R.id.step_number_text);
            stepNumber.setText((i + 1) + ".");
            ImageButton removeButton = stepView.findViewById(R.id.remove_step_button);
            removeButton.setVisibility(stepsContainer.getChildCount() > 1 ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private ArrayList<String> getSteps() {
        ArrayList<String> steps = new ArrayList<>();
        for (int i = 0; i < stepsContainer.getChildCount(); i++) {
            View stepView = stepsContainer.getChildAt(i);
            EditText stepDescription = stepView.findViewById(R.id.step_description_input);
            String text = stepDescription.getText().toString().trim();
            if (!text.isEmpty()) {
                steps.add(text);
            }
        }
        return steps;
    }

    private void saveBug() {
        String title = bugTitleInput.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Bug title cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (projectSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a project.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert Uris to Strings for transport
        ArrayList<String> screenshotUriStrings = new ArrayList<>();
        for (Uri uri : screenshotUris) {
            screenshotUriStrings.add(uri.toString());
        }

        // --- UPDATE OR CREATE BUG by passing data back ---
        Intent resultIntent = new Intent();
        resultIntent.putExtra("BUG_INDEX", existingBugIndex); // Pass back index (-1 for new)
        resultIntent.putExtra("NEW_BUG_TITLE", title);
        resultIntent.putExtra("NEW_BUG_PROJECT", projectSpinner.getSelectedItem().toString());
        resultIntent.putExtra("NEW_BUG_PRIORITY", prioritySpinner.getSelectedItem().toString());
        resultIntent.putExtra("NEW_BUG_SEVERITY", severitySpinner.getSelectedItem().toString());
        resultIntent.putExtra("NEW_BUG_DESC", bugDescriptionInput.getText().toString().trim());
        resultIntent.putStringArrayListExtra("NEW_BUG_STEPS", getSteps());
        resultIntent.putExtra("NEW_BUG_EXPECTED", bugExpectedInput.getText().toString().trim());
        resultIntent.putExtra("NEW_BUG_ACTUAL", bugActualInput.getText().toString().trim());
        resultIntent.putExtra("NEW_BUG_DEVICE", deviceInfoText.getText().toString());
        resultIntent.putExtra("NEW_BUG_LOGS", bugLogsInput.getText().toString().trim());
        resultIntent.putStringArrayListExtra("NEW_BUG_SCREENSHOTS", screenshotUriStrings);

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
