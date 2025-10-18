package com.example.help;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BugDetailsActivity extends AppCompatActivity {

    private static final int EDIT_BUG_REQUEST = 3;
    public static final int RESULT_DATA_CHANGED = 100;

    // Data
    private BugItem bug;
    private int bugIndex;
    private boolean dataHasChanged = false;

    // Views
    private TextView title, project, priority, severity, description, expected, actual, noScreenshotsText, deviceInfo, logs, toolbarTitle;
    private LinearLayout stepsContainer, screenshotsContainer;
    private ImageButton backButton, editButton;
    private RecyclerView commentsRecyclerView;
    private EditText commentInput;
    private Button postCommentButton;
    private Button squashBugButton; // New button view
    private CommentAdapter commentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bug_details);

        bugIndex = getIntent().getIntExtra("BUG_INDEX", -1);
        if (bugIndex == -1 || bugIndex >= BugManager.getInstance().getBugList().size()) {
            Toast.makeText(this, "Error: Bug not found or index out of bounds.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        bug = BugManager.getInstance().getBugList().get(bugIndex);

        findViews();
        setupListeners();
        setupComments();
        populateViews();
        updateButtonState(); // Set the initial state of the squash button
    }

    private void findViews() {
        title = findViewById(R.id.detail_bug_title);
        project = findViewById(R.id.detail_bug_project);
        priority = findViewById(R.id.detail_bug_priority);
        severity = findViewById(R.id.detail_bug_severity);
        description = findViewById(R.id.detail_bug_description);
        stepsContainer = findViewById(R.id.detail_steps_container);
        expected = findViewById(R.id.detail_bug_expected);
        actual = findViewById(R.id.detail_bug_actual);
        screenshotsContainer = findViewById(R.id.detail_screenshots_container);
        noScreenshotsText = findViewById(R.id.no_screenshots_text);
        deviceInfo = findViewById(R.id.detail_bug_device);
        logs = findViewById(R.id.detail_bug_logs);
        backButton = findViewById(R.id.back_button_bug_details);
        editButton = findViewById(R.id.edit_bug_button);
        toolbarTitle = findViewById(R.id.toolbar_title_bug_details);
        commentsRecyclerView = findViewById(R.id.comments_recycler_view);
        commentInput = findViewById(R.id.comment_input);
        postCommentButton = findViewById(R.id.post_comment_button);
        squashBugButton = findViewById(R.id.squash_bug_button); // Find the new button
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> finish());

        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateBugActivity.class);
            intent.putExtra("BUG_INDEX", bugIndex);
            startActivityForResult(intent, EDIT_BUG_REQUEST);
        });

        postCommentButton.setOnClickListener(v -> {
            String commentText = commentInput.getText().toString().trim();
            if (!commentText.isEmpty()) {
                dataHasChanged = true;
                Comment newComment = new Comment("Current User", commentText, "Just now", R.drawable.ic_launcher_foreground);
                bug.comments.add(newComment);
                commentAdapter.notifyItemInserted(bug.comments.size() - 1);
                commentsRecyclerView.scrollToPosition(bug.comments.size() - 1);
                commentInput.setText(""); // Clear input field
            }
        });

        // --- NEW: Squash Bug Button Logic ---
        squashBugButton.setOnClickListener(v -> {
            if (bug != null && !"Completed".equals(bug.getStatus())) {
                // 1. Update the bug's status
                bug.setStatus("Completed");

                // 2. Mark data as changed
                dataHasChanged = true;

                // 3. Add an entry to the global Activity feed
                String activityDescription = "You squashed the bug: '" + bug.getBugName() + "'";
                ActivityManager.getInstance().addActivity(
                        new ActivityItem(R.drawable.ic_launcher_foreground, activityDescription, "Just now")
                );

                // 4. Show confirmation and update UI
                Toast.makeText(this, "Bug Squashed!", Toast.LENGTH_SHORT).show();
                updateButtonState();
            }
        });
    }

    private void populateViews() {
        // Clear dynamic views before repopulating
        stepsContainer.removeAllViews();
        screenshotsContainer.removeAllViews();

        title.setText(bug.bugName);
        toolbarTitle.setText(bug.bugName);
        project.setText("Project: " + bug.projectName);
        description.setText(bug.bugDescription);
        expected.setText(bug.expectedBehaviour);
        actual.setText(bug.actualBehaviour);
        deviceInfo.setText(bug.deviceInfo);

        // Set Priority and Severity with colored backgrounds
        priority.setText("Priority: " + bug.priority);
        setTagColor(priority, bug.priority);
        severity.setText("Severity: " + bug.severity);
        setTagColor(severity, bug.severity);

        // Populate Steps to Reproduce
        if (bug.stepsToReproduce != null && !bug.stepsToReproduce.isEmpty()) {
            for (int i = 0; i < bug.stepsToReproduce.size(); i++) {
                TextView stepView = new TextView(this);
                stepView.setText((i + 1) + ". " + bug.stepsToReproduce.get(i));
                stepView.setTextSize(14f);
                stepView.setPadding(0, 4, 0, 4);
                stepsContainer.addView(stepView);
            }
        }

        // Populate Screenshots
        if (bug.screenshotUris != null && !bug.screenshotUris.isEmpty()) {
            noScreenshotsText.setVisibility(View.GONE);
            screenshotsContainer.setVisibility(View.VISIBLE);
            for (String uriString : bug.screenshotUris) {
                ImageView imageView = new ImageView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(250, LinearLayout.LayoutParams.MATCH_PARENT);
                params.setMargins(0, 0, 16, 0);
                imageView.setLayoutParams(params);
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imageView.setImageURI(Uri.parse(uriString));
                screenshotsContainer.addView(imageView);
            }
        } else {
            noScreenshotsText.setVisibility(View.VISIBLE);
            screenshotsContainer.setVisibility(View.GONE);
        }

        // Populate Logs
        if (bug.crashLogs != null && !bug.crashLogs.isEmpty()) {
            logs.setText(bug.crashLogs);
        } else {
            logs.setText("No crash logs provided.");
        }
    }

    private void setupComments() {
        if (bug.comments == null) {
            bug.comments = new ArrayList<>();
        }
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter(bug.comments);
        commentsRecyclerView.setAdapter(commentAdapter);
    }

    // --- NEW: Method to update the button's state based on the bug status ---
    private void updateButtonState() {
        if ("Completed".equals(bug.getStatus())) {
            squashBugButton.setText("Bug Already Squashed");
            squashBugButton.setEnabled(false);
            squashBugButton.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.darker_gray));
        } else {
            squashBugButton.setText("Squash Bug");
            squashBugButton.setEnabled(true);
            squashBugButton.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.black));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_BUG_REQUEST && resultCode == RESULT_OK) {
            dataHasChanged = true;
            // Re-fetch bug object in case it was replaced by the edit activity
            bug = BugManager.getInstance().getBugList().get(bugIndex);
            populateViews();
            setupComments(); // Re-setup comments in case they were part of the edit
            Toast.makeText(this, "Bug details updated.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void finish() {
        if (dataHasChanged) {
            setResult(RESULT_DATA_CHANGED);
        }
        super.finish();
    }

    private void setTagColor(TextView textView, String text) {
        int colorRes = R.color.gray;
        if (text == null) text = "";
        if (text.contains("High") || text.contains("Critical")) {
            colorRes = R.color.red;
        } else if (text.contains("Medium") || text.contains("Major")) {
            colorRes = R.color.orange;
        } else if (text.contains("Low") || text.contains("Minor")) {
            colorRes = R.color.blue;
        }
        textView.getBackground().setTint(ContextCompat.getColor(this, colorRes));
    }
}
