package com.example.help;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

public class TeamInfoActivity extends AppCompatActivity {

    private TeamItem currentTeam;
    private TextView teamName, teamCode;
    private LinearLayout membersContainer, projectsContainer;
    private ImageButton backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_info);

        // Find the team code passed from the previous activity
        String currentTeamCode = getIntent().getStringExtra("TEAM_CODE");
        if (currentTeamCode == null) {
            Toast.makeText(this, "Error: No team specified.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Find the team in the manager
        Optional<TeamItem> teamOptional = TeamManager.getInstance().findTeamByCode(currentTeamCode);
        if (!teamOptional.isPresent()) {
            Toast.makeText(this, "Error: Team not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        currentTeam = teamOptional.get();

        findViews();
        populateViews();

        backButton.setOnClickListener(v -> finish());
    }

    private void findViews() {
        teamName = findViewById(R.id.team_info_name);
        teamCode = findViewById(R.id.team_info_code);
        membersContainer = findViewById(R.id.team_info_members_container);
        projectsContainer = findViewById(R.id.team_info_projects_container);
        backButton = findViewById(R.id.back_button_team_info);
        ((TextView) findViewById(R.id.toolbar_title_team_info)).setText(currentTeam.teamName);
    }

    private void populateViews() {
        teamName.setText(currentTeam.teamName);
        teamCode.setText("Join Code: " + currentTeam.teamCode);

        // --- Populate Members ---
        membersContainer.removeAllViews();
        if (currentTeam.members.isEmpty()) {
            addInfoRow(membersContainer, "No members yet.");
        } else {
            for (String memberName : currentTeam.members) {
                addInfoRow(membersContainer, memberName);
            }
        }

        // --- Populate Projects ---
        // For this example, we'll assume a project belongs to a team if a bug from that project exists.
        // In a real app, projects would be directly linked to teams.
        ArrayList<ProjectItem> allProjects = ProjectManager.getInstance().getProjectList();
        // A simple (and inefficient) way to link projects: find projects that have bugs reported by team members.
        // This is a placeholder for a real database relationship.
        ArrayList<String> teamProjects = allProjects.stream()
                .map(p -> p.projectName)
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));

        projectsContainer.removeAllViews();
        if (teamProjects.isEmpty()) {
            addInfoRow(projectsContainer, "No projects assigned to this team yet.");
        } else {
            for (String projectName : teamProjects) {
                addInfoRow(projectsContainer, projectName);
            }
        }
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

