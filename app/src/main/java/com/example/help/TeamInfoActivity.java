package com.example.help;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// --- FIX 1: The class is now fully database-aware and no longer uses old managers. ---
public class TeamInfoActivity extends AppCompatActivity {

    private TextView teamName, teamCode;
    private LinearLayout membersContainer, projectsContainer;
    private ImageButton backButton;

    // --- Firebase ---
    private FirebaseFirestore db;
    private String teamId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_info);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // --- Get the Team ID passed from the previous activity ---
        teamId = getIntent().getStringExtra("TEAM_ID");
        if (teamId == null || teamId.isEmpty()) {
            Toast.makeText(this, "Error: No team specified.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        findViews();
        loadTeamDataFromFirestore();

        backButton.setOnClickListener(v -> finish());
    }

    private void findViews() {
        teamName = findViewById(R.id.team_info_name);
        teamCode = findViewById(R.id.team_info_code);
        membersContainer = findViewById(R.id.team_info_members_container);
        projectsContainer = findViewById(R.id.team_info_projects_container);
        backButton = findViewById(R.id.back_button_team_info);
    }

    // --- FIX 2: Load all data directly from Firestore using the Team ID. ---
    private void loadTeamDataFromFirestore() {
        db.collection("teams").document(teamId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this, "Error: Team not found.", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    // --- Populate Team Info ---
                    String currentTeamName = documentSnapshot.getString("teamName");
                    String currentTeamCode = documentSnapshot.getString("teamCode");
                    teamName.setText(currentTeamName);
                    teamCode.setText("Join Code: " + currentTeamCode);
                    ((TextView) findViewById(R.id.toolbar_title_team_info)).setText(currentTeamName);

                    // --- Populate Members ---
                    List<String> memberIds = (List<String>) documentSnapshot.get("members");
                    populateMembers(memberIds);

                    // --- Populate Projects ---
                    // Note: Your database needs a way to link projects to teams.
                    // This example assumes you have a 'teamId' field in your 'projects' documents.
                    loadProjectsForTeam();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load team data.", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void populateMembers(List<String> memberIds) {
        membersContainer.removeAllViews();
        if (memberIds == null || memberIds.isEmpty()) {
            addInfoRow(membersContainer, "No members yet.");
            return;
        }

        // For each member ID, fetch their user details (e.g., name or email)
        for (String userId : memberIds) {
            db.collection("users").document(userId).get().addOnSuccessListener(userDoc -> {
                if (userDoc.exists()) {
                    // Assuming you have a "fullName" or "email" field in your user documents
                    String userName = userDoc.getString("fullName");
                    if(userName == null) userName = userDoc.getString("email"); // Fallback to email
                    addInfoRow(membersContainer, userName != null ? userName : "Unknown User");
                }
            });
        }
    }

    private void loadProjectsForTeam() {
        // --- FIX 3: Fetch projects linked to this team. ---
        // This query looks for projects where the 'teamId' field matches the current team's ID.
        db.collection("projects").whereEqualTo("teamId", teamId).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    projectsContainer.removeAllViews();
                    if (queryDocumentSnapshots.isEmpty()) {
                        addInfoRow(projectsContainer, "No projects assigned to this team yet.");
                    } else {
                        for (QueryDocumentSnapshot projectDoc : queryDocumentSnapshots) {
                            String projectName = projectDoc.getString("projectName");
                            addInfoRow(projectsContainer, projectName);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    addInfoRow(projectsContainer, "Error loading projects.");
                });
    }

    // Helper method to add a simple text view to a container
    private void addInfoRow(LinearLayout container, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(16f);
        textView.setPadding(0, 8, 0, 8);
        container.addView(textView);
    }
}
