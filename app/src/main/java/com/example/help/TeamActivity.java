package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Optional;

public class TeamActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private TextInputEditText createTeamNameInput;
    private TextInputEditText joinTeamCodeInput;
    private Button createTeamButton;
    private Button joinTeamButton;
    private ImageButton menuButton;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team);

        findViews();
        setupListeners();
    }

    private void findViews() {
        createTeamNameInput = findViewById(R.id.create_team_name_input);
        joinTeamCodeInput = findViewById(R.id.join_team_code_input);
        createTeamButton = findViewById(R.id.create_team_button);
        joinTeamButton = findViewById(R.id.join_team_button);
        drawerLayout = findViewById(R.id.drawer_layout_team);
        menuButton = findViewById(R.id.menu_button_team);
        navigationView = findViewById(R.id.navigation_view_team);
    }

    private void setupListeners() {
        navigationView.setNavigationItemSelectedListener(this);

        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        createTeamButton.setOnClickListener(v -> {
            String teamName = createTeamNameInput.getText().toString().trim();
            if (teamName.isEmpty()) {
                createTeamNameInput.setError("Team name cannot be empty");
            } else {
                TeamItem newTeam = new TeamItem(teamName);
                TeamManager.getInstance().addTeam(newTeam);

                // Set this new team as the user's current team
                TeamManager.getInstance().setCurrentUserTeam(newTeam);

                String activityDescription = "You created a new team: '" + teamName + "'. The join code is " + newTeam.teamCode;
                ActivityManager.getInstance().addActivity(
                        new ActivityItem(R.drawable.ic_launcher_foreground, activityDescription, "Just now")
                );

                Toast.makeText(TeamActivity.this, "Team '" + teamName + "' created!", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(TeamActivity.this, TeamInfoActivity.class);
                intent.putExtra("TEAM_CODE", newTeam.teamCode);
                startActivity(intent);
            }
        });

        joinTeamButton.setOnClickListener(v -> {
            String teamCode = joinTeamCodeInput.getText().toString().trim();
            if (teamCode.isEmpty()) {
                joinTeamCodeInput.setError("Team code cannot be empty");
            } else {
                Optional<TeamItem> teamToJoin = TeamManager.getInstance().findTeamByCode(teamCode);

                if (teamToJoin.isPresent()) {
                    TeamItem team = teamToJoin.get();
                    if (team.members.contains("Current User")) {
                        Toast.makeText(this, "You are already a member of '" + team.teamName + "'", Toast.LENGTH_SHORT).show();
                    } else {
                        team.members.add("Current User");

                        // Set this as the user's current team
                        TeamManager.getInstance().setCurrentUserTeam(team);

                        String activityDescription = "You joined the team: '" + team.teamName + "'";
                        ActivityManager.getInstance().addActivity(
                                new ActivityItem(R.drawable.ic_launcher_foreground, activityDescription, "Just now")
                        );

                        Toast.makeText(TeamActivity.this, "Successfully joined '" + team.teamName + "'!", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(TeamActivity.this, TeamInfoActivity.class);
                        intent.putExtra("TEAM_CODE", team.teamCode);
                        startActivity(intent);
                    }
                } else {
                    joinTeamCodeInput.setError("Invalid team code");
                    Toast.makeText(this, "No team found with that code.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        } else if (id == R.id.nav_projects) {
            startActivity(new Intent(this, ProjectsActivity.class));
            finish();
        } else if (id == R.id.nav_bugs_reported) {
            startActivity(new Intent(this, BugsReportedActivity.class));
            finish();
        } else if (id == R.id.nav_join_create_team) {
            // Already here
        } else if (id == R.id.nav_profile) {
            // --- THIS IS THE FIX ---
            startActivity(new Intent(this, MyProfileActivity.class));
            // Don't finish() so the user can return to this screen with the back button.
            // --- END OF FIX ---
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, MySettingsActivity.class));
            finish();
        } else if (id == R.id.nav_logout) {
            ProjectManager.getInstance().getProjectList().clear();
            ActivityManager.getInstance().getActivityList().clear();
            BugManager.getInstance().getBugList().clear();
            TeamManager.getInstance().clearData(); // Use the new clearData method

            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.END);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }
}

