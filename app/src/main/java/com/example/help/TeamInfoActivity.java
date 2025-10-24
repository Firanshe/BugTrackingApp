// TeamInfoActivity.java - CORRECTED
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TeamInfoActivity extends AppCompatActivity {

    private static final String TAG = "TeamInfoActivity";

    // ... (UI elements are fine) ...
    private TextView teamNameTextView, teamCodeTextView, toolbarTitleTextView;
    private LinearLayout membersContainer, projectsContainer;
    private ImageButton backButton;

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

    // No changes needed in findViews, it's fine.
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
                    Team team = documentSnapshot.toObject(Team.class);
                    if (team == null) {
                        Toast.makeText(this, "Error reading team data.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    teamNameTextView.setText(team.getTeamName());
                    // Use the real join code from the document now
                    teamCodeTextView.setText("Join Code: " + team.getJoinCode());
                    toolbarTitleTextView.setText(team.getTeamName());

                    // --- FIX: Read the 'members' map ---
                    if (team.getMembers() != null && !team.getMembers().isEmpty()) {
                        // Get the User IDs (the keys) from the map
                        List<String> memberUids = new ArrayList<>(team.getMembers().keySet());
                        populateMembersOptimized(memberUids, team.getMembers());
                    }

                    // This logic needs to be revisited, as there is no projectAssociated field.
                    // For now, it will show "No project assigned."
                    populateProject(null);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load team data", e);
                    Toast.makeText(this, "Failed to load team data.", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    // --- FIX: Method now accepts the members map to display roles ---
    private void populateMembersOptimized(List<String> memberUids, Map<String, String> membersMap) {
        membersContainer.removeAllViews();
        if (memberUids.isEmpty()) {
            addInfoRow(membersContainer, "No members in this team yet.");
            return;
        }

        db.collection("users").whereIn("uid", memberUids)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        addInfoRow(membersContainer, "Could not find member details.");
                        return;
                    }
                    for (DocumentSnapshot userDoc : querySnapshot.getDocuments()) {
                        String uid = userDoc.getString("uid");
                        String userName = userDoc.getString("name");
                        String userRole = membersMap.get(uid); // Get the role from the map

                        if (userName == null || userName.trim().isEmpty()) {
                            userName = userDoc.getString("email"); // Fallback to email
                        }
                        // Display the role next to the name
                        addInfoRow(membersContainer, userName + " (" + userRole + ")");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching member details with whereIn query", e);
                    addInfoRow(membersContainer, "Error loading member details.");
                });
    }

    // No changes needed to addInfoRow or populateProject, they are fine.
    private void addInfoRow(LinearLayout container, String text) {
        if (text == null || container == null) return;
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(16f);
        textView.setPadding(0, 8, 0, 8);
        container.addView(textView);
    }

    private void populateProject(String projectName) {
        projectsContainer.removeAllViews();
        if (projectName != null && !projectName.isEmpty()) {
            addInfoRow(projectsContainer, projectName);
        } else {
            addInfoRow(projectsContainer, "No project assigned.");
        }
    }
}
