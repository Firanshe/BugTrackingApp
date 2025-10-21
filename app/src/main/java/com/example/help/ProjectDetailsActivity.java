package com.example.help;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProjectDetailsActivity extends AppCompatActivity {

    private static final String TAG = "ProjectDetailsActivity";

    // --- Data ---
    private String projectId;
    private ArrayList<Bug> associatedBugs = new ArrayList<>();
    private ArrayList<Comment> commentList = new ArrayList<>();

    // --- Views ---
    private ImageButton backButton, editButton;
    private TextView titleTextView, statusTextView, priorityTextView, descriptionTextView, noBugsTextView;
    private RecyclerView bugsRecyclerView, commentsRecyclerView;
    private EditText commentInput;
    private Button postCommentButton;

    // --- Adapters ---
    private BugAdapter bugAdapter;
    private CommentAdapter commentAdapter;

    // --- Firebase ---
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_details);

        // --- Get Project ID from Intent ---
        projectId = getIntent().getStringExtra("PROJECT_ID");
        if (projectId == null || projectId.isEmpty()) {
            Toast.makeText(this, "Error: Project ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- Initialize Firebase ---
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // --- Setup UI ---
        findViews();
        setupRecyclerViews();
        setupListeners();

        // --- Load Data from Firestore ---
        loadProjectDetails();
        loadAssociatedBugs();
        loadComments();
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
    }

    private void setupRecyclerViews() {
        // Setup Bug Adapter
        bugAdapter = new BugAdapter(associatedBugs, this); // Assuming BugAdapter accepts ArrayList<Bug>
        bugsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bugsRecyclerView.setAdapter(bugAdapter);

        // Setup Comment Adapter
        commentAdapter = new CommentAdapter(commentList);
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentsRecyclerView.setAdapter(commentAdapter);
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> finish());
        editButton.setOnClickListener(v -> Toast.makeText(this, "Edit not implemented.", Toast.LENGTH_SHORT).show());
        postCommentButton.setOnClickListener(v -> postComment());
    }

    private void loadProjectDetails() {
        db.collection("projects").document(projectId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("projectName");
                        String description = documentSnapshot.getString("description");
                        String status = documentSnapshot.getString("status");
                        String priority = documentSnapshot.getString("priority");

                        titleTextView.setText(name);
                        descriptionTextView.setText(description);
                        statusTextView.setText("Status: " + status);
                        priorityTextView.setText("Priority: " + priority);

                        // Update toolbar title as well
                        TextView toolbarTitle = findViewById(R.id.toolbar_title_project_details);
                        toolbarTitle.setText(name);
                    } else {
                        Toast.makeText(this, "Project data not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error loading project details", e));
    }

    private void loadAssociatedBugs() {
        // Query the 'bugs' collection for documents where 'projectId' matches our current project's ID
        db.collection("bugs")
                .whereEqualTo("projectId", projectId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    associatedBugs.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Bug bug = doc.toObject(Bug.class); // Assuming you have a Bug.java model class
                        bug.setId(doc.getId()); // Store the document ID
                        associatedBugs.add(bug);
                    }
                    bugAdapter.notifyDataSetChanged();
                    updateNoBugsTextView();
                    Log.d(TAG, "Loaded " + associatedBugs.size() + " bugs.");
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error loading associated bugs", e));
    }

    private void loadComments() {
        db.collection("projects").document(projectId).collection("comments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    commentList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Comment comment = doc.toObject(Comment.class); // Assuming you have a Comment.java model
                        commentList.add(comment);
                    }
                    commentAdapter.notifyDataSetChanged();
                    Log.d(TAG, "Loaded " + commentList.size() + " comments.");
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error loading comments", e));
    }

    private void postComment() {
        String commentText = commentInput.getText().toString().trim();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (commentText.isEmpty()) {
            Toast.makeText(this, "Cannot post an empty comment.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to comment.", Toast.LENGTH_SHORT).show();
            return;
        }

        postCommentButton.setEnabled(false);

        // Create a Map for the new comment
        Map<String, Object> commentData = new HashMap<>();
        commentData.put("text", commentText);
        commentData.put("authorName", currentUser.getDisplayName());
        commentData.put("authorId", currentUser.getUid());
        commentData.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        // Save the comment to a subcollection within the project document
        db.collection("projects").document(projectId).collection("comments")
                .add(commentData)
                .addOnSuccessListener(documentReference -> {
                    commentInput.setText("");
                    postCommentButton.setEnabled(true);
                    Toast.makeText(this, "Comment posted.", Toast.LENGTH_SHORT).show();
                    loadComments(); // Refresh the comments list
                })
                .addOnFailureListener(e -> {
                    postCommentButton.setEnabled(true);
                    Toast.makeText(this, "Failed to post comment.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error posting comment", e);
                });
    }

    private void updateNoBugsTextView() {
        if (associatedBugs.isEmpty()) {
            noBugsTextView.setVisibility(View.VISIBLE);
            bugsRecyclerView.setVisibility(View.GONE);
        } else {
            noBugsTextView.setVisibility(View.GONE);
            bugsRecyclerView.setVisibility(View.VISIBLE);
        }
    }
}
