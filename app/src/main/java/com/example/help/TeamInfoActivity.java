package com.example.help;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;

public class TeamInfoActivity extends AppCompatActivity {

    private static final String TAG = "TeamInfoActivity";

    // UI elements
    private TextView teamNameTextView;
    private TextView teamCodeTextView;
    private TextView toolbarTitleTextView;
    private LinearLayout membersContainer;
    private LinearLayout projectsContainer;
    private ImageButton backButton;

    // Firebase
    private FirebaseFirestore db;
    private String teamId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_info);

        db = FirebaseFirestore.getInstance();
        teamId = getIntent().getStringExtra("TEAM_ID");

        if (teamId == null || teamId.isEmpty()) {
            Toast.makeText(this, "Error: Team ID not provided.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        findViews();
        backButton.setOnClickListener(v -> finish());
        loadTeamDataFromFirestore();
    }

    private void findViews() {
        teamNameTextView = findViewById(R.id.team_info_name);
        teamCodeTextView = findViewById(R.id.team_info_code);
        toolbarTitleTextView = findViewById(R.id.toolbar_title_team_info);
        membersContainer = findViewById(R.id.team_info_members_container);
        projectsContainer = findViewById(R.id.team_info_projects_container);
        backButton = findViewById(R.id.back_button_team_info);
    }

    private void loadTeamDataFromFirestore() {
        db.collection("teams").document(teamId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this, "Error: Team not found.", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    // Use the unified Team model class
                    Team team = documentSnapshot.toObject(Team.class);
                    if (team == null) {
                        Toast.makeText(this, "Error reading team data.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // --- Populate Team Info ---
                    teamNameTextView.setText(team.getTeamName());
                    teamCodeTextView.setText("Join Code: " + documentSnapshot.getId().substring(0, 8).toUpperCase());
                    toolbarTitleTextView.setText(team.getTeamName());

                    // --- OPTIMIZATION ---
                    // Instead of fetching one by one, fetch all members at once.
                    populateMembersOptimized(team.getMemberUids());

                    populateProject(documentSnapshot.getString("projectAssociated"));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load team data", e);
                    Toast.makeText(this, "Failed to load team data.", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    /**
     * OPTIMIZED: Fetches all user details in a single query instead of multiple individual reads.
     * This is much more efficient and scalable.
     */
    private void populateMembersOptimized(List<String> memberUids) {
        membersContainer.removeAllViews();
        if (memberUids == null || memberUids.isEmpty()) {
            addInfoRow(membersContainer, "No members in this team yet.");
            return;
        }

        // Use a "whereIn" query to get all documents where the UID is in our list.
        // Firestore limits "whereIn" queries to 30 items per query.
        db.collection("users").whereIn("uid", memberUids)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        addInfoRow(membersContainer, "Could not find member details.");
                        return;
                    }
                    // Iterate through the results and add each member's name.
                    for (DocumentSnapshot userDoc : querySnapshot.getDocuments()) {
                        String userName = userDoc.getString("name");
                        if (userName == null || userName.trim().isEmpty()) {
                            userName = userDoc.getString("email"); // Fallback to email
                        }
                        addInfoRow(membersContainer, userName != null ? userName : "Unknown User");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching member details with whereIn query", e);
                    addInfoRow(membersContainer, "Error loading member details.");
                });
    }

    /**
     * Creates a styled TextView and adds it to the given container.
     */
    private void addInfoRow(LinearLayout container, String text) {
        if (text == null || container == null) return;
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(16f);
        textView.setTextAppearance(androidx.appcompat.R.style.TextAppearance_AppCompat_Body1);
        int padding = (int) (8 * getResources().getDisplayMetrics().density); // 8dp
        textView.setPadding(0, padding, 0, padding);
        container.addView(textView);
    }

    /**
     * Clears and populates the projects container with the given project name.
     */
    private void populateProject(String projectName) {
        if (projectsContainer == null) return;
        projectsContainer.removeAllViews();
        if (projectName != null && !projectName.isEmpty()) {
            addInfoRow(projectsContainer, projectName);
        } else {
            addInfoRow(projectsContainer, "No project assigned.");
        }
    }
}
