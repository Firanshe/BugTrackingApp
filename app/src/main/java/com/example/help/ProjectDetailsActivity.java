package com.example.help;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.stream.Collectors;

// --- THIS IS THE FIX (Part 1) ---
// Implement the OnBugDeletedListener interface
public class ProjectDetailsActivity extends AppCompatActivity implements BugAdapter.OnBugDeletedListener {

    private ProjectItem currentProject;
    private ArrayList<BugItem> associatedBugs = new ArrayList<>();
    private ArrayList<Comment> commentList = new ArrayList<>();

    private ImageButton backButton, editButton;
    private TextView titleTextView, statusTextView, priorityTextView, descriptionTextView, noBugsTextView;
    private RecyclerView bugsRecyclerView, commentsRecyclerView;
    private EditText commentInput;
    private Button postCommentButton;

    private BugAdapter bugAdapter;
    private CommentAdapter commentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_details);

        int projectIndex = getIntent().getIntExtra("PROJECT_INDEX", -1);

        if (projectIndex == -1) {
            Toast.makeText(this, "Error: Project not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        currentProject = ProjectManager.getInstance().getProjectList().get(projectIndex);

        findViews();
        setupListeners();
        populateViews();
        loadAssociatedBugs();
        setupRecyclerViews();
        loadComments();
    }

    // --- THIS IS THE FIX (Part 2) ---
    // Add the required onBugDeleted method from the interface
    @Override
    public void onBugDeleted() {
        // When a bug is deleted from the adapter, reload the list to update the UI
        loadAssociatedBugs();
    }

    private void findViews() {
        backButton = findViewById(R.id.back_button_project_details);
        editButton = findViewById(R.id.edit_project_button);
        titleTextView = findViewById(R.id.detail_project_title);
        statusTextView = findViewById(R.id.detail_project_status);
        priorityTextView = findViewById(R.id.detail_project_priority);
        descriptionTextView = findViewById(R.id.detail_project_description);
        bugsRecyclerView = findViewById(R.id.associated_bugs_recycler_view);
        noBugsTextView = findViewById(R.id.no_bugs_text);
        commentsRecyclerView = findViewById(R.id.comments_recycler_view);
        commentInput = findViewById(R.id.comment_input);
        postCommentButton = findViewById(R.id.post_comment_button);

        TextView toolbarTitle = findViewById(R.id.toolbar_title_project_details);
        toolbarTitle.setText(currentProject.projectName);
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> finish());

        editButton.setOnClickListener(v -> {
            Toast.makeText(this, "Edit functionality not yet implemented.", Toast.LENGTH_SHORT).show();
        });

        postCommentButton.setOnClickListener(v -> {
            String commentText = commentInput.getText().toString().trim();
            if (!commentText.isEmpty()) {
                commentList.add(0, new Comment("You", commentText, "Just now", R.drawable.ic_launcher_foreground));
                commentAdapter.notifyItemInserted(0);
                commentsRecyclerView.scrollToPosition(0);
                commentInput.setText("");
            } else {
                Toast.makeText(this, "Cannot post an empty comment.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateViews() {
        titleTextView.setText(currentProject.projectName);
        descriptionTextView.setText(currentProject.projectDescription);

        statusTextView.setText("Status: " + currentProject.status);
        setTagBackgroundColor(statusTextView, currentProject.status);

        priorityTextView.setText("Priority: " + currentProject.priority);
        setTagBackgroundColor(priorityTextView, currentProject.priority);
    }

    private void setupRecyclerViews() {
        bugAdapter = new BugAdapter(associatedBugs, this);
        bugsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bugsRecyclerView.setAdapter(bugAdapter);

        commentAdapter = new CommentAdapter(commentList);
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentsRecyclerView.setAdapter(commentAdapter);
    }

    private void loadAssociatedBugs() {
        ArrayList<BugItem> allBugs = BugManager.getInstance().getBugList();
        associatedBugs.clear();
        associatedBugs.addAll(
                allBugs.stream()
                        .filter(bug -> bug.projectName.equals(currentProject.projectName))
                        .collect(Collectors.toCollection(ArrayList::new))
        );

        if (associatedBugs.isEmpty()) {
            noBugsTextView.setVisibility(View.VISIBLE);
            bugsRecyclerView.setVisibility(View.GONE);
        } else {
            noBugsTextView.setVisibility(View.GONE);
            bugsRecyclerView.setVisibility(View.VISIBLE);
        }

        // Always notify the adapter after changing the data source
        if (bugAdapter != null) {
            bugAdapter.notifyDataSetChanged();
        }
    }

    private void loadComments() {
        if (commentList.isEmpty()) {
            commentList.add(new Comment("System", "This is the beginning of the comment thread.", "1d ago", R.drawable.ic_launcher_foreground));
        }
        if (commentAdapter != null) {
            commentAdapter.notifyDataSetChanged();
        }
    }

    private void setTagBackgroundColor(TextView textView, String text) {
        int colorRes;
        switch (text.toLowerCase()) {
            case "high":
            case "critical":
                colorRes = R.color.red;
                break;
            case "medium":
                colorRes = R.color.orange;
                break;
            case "low":
                colorRes = R.color.yellow;
                break;
            case "in progress":
            case "open":
                colorRes = R.color.blue;
                break;
            case "completed":
                colorRes = R.color.green;
                break;
            default:
                colorRes = R.color.grey;
                break;
        }

        Drawable background = textView.getBackground().mutate();
        if (background instanceof GradientDrawable) {
            ((GradientDrawable) background).setColor(ContextCompat.getColor(this, colorRes));
        }
    }
}
