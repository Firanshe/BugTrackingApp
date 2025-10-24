// TeamActivity.java - CORRECTED
package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeamActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "TeamActivity";

    private TextInputEditText teamNameInput, teamCodeInput;
    private Button createTeamButton, joinTeamButton;
    private ImageButton menuButton;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team);

        mAuth = FirebaseAuth.getInstance();

        // *** THE CRITICAL FIX IS HERE ***
        // You MUST specify the database name to connect to the correct one.
        db = FirebaseFirestore.getInstance("bugtracking-db");
        // *** END OF FIX ***

        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Authentication required.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        findViews();
        setupListeners();
    }

    // No changes needed in the rest of the file. Your logic is good.
    private void findViews() {
        teamNameInput = findViewById(R.id.team_name_input);
        teamCodeInput = findViewById(R.id.team_code_input);
        createTeamButton = findViewById(R.id.create_team_button);
        joinTeamButton = findViewById(R.id.join_team_button);
        drawerLayout = findViewById(R.id.drawer_layout);
        menuButton = findViewById(R.id.menu_button);
        navigationView = findViewById(R.id.navigation_view);
        progressBar = findViewById(R.id.team_progress_bar);
    }

    private void setupListeners() {
        navigationView.setNavigationItemSelectedListener(this);
        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));
        createTeamButton.setOnClickListener(v -> createTeam());
        joinTeamButton.setOnClickListener(v -> joinTeam());
    }

    private void createTeam() {
        String teamName = teamNameInput.getText().toString().trim();
        if (TextUtils.isEmpty(teamName)) {
            teamNameInput.setError("Team name cannot be empty");
            return;
        }
        setLoading(true);

        String joinCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Map<String, Object> teamData = new HashMap<>();
        teamData.put("teamName", teamName);
        teamData.put("managerId", currentUser.getUid());
        teamData.put("createdAt", FieldValue.serverTimestamp());
        teamData.put("joinCode", joinCode);

        Map<String, String> members = new HashMap<>();
        members.put(currentUser.getUid(), "Manager");
        teamData.put("members", members);

        WriteBatch batch = db.batch();
        DocumentReference newTeamRef = db.collection("teams").document();
        batch.set(newTeamRef, teamData);
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        batch.update(userRef, "teamIds", FieldValue.arrayUnion(newTeamRef.getId()));

        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(TeamActivity.this, "Team '" + teamName + "' created! Share code: " + joinCode, Toast.LENGTH_LONG).show();
                    teamNameInput.setText("");
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Log.e(TAG, "FATAL ERROR creating team", e);
                    Toast.makeText(TeamActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void joinTeam() {
        String teamCode = teamCodeInput.getText().toString().trim();
        if (TextUtils.isEmpty(teamCode)) {
            teamCodeInput.setError("Team code cannot be empty");
            return;
        }
        setLoading(true);

        db.collection("teams").whereEqualTo("joinCode", teamCode.toUpperCase()).limit(1).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        setLoading(false);
                        teamCodeInput.setError("Invalid team code");
                        return;
                    }
                    QueryDocumentSnapshot teamDoc = (QueryDocumentSnapshot) queryDocumentSnapshots.getDocuments().get(0);
                    String teamId = teamDoc.getId();
                    String teamName = teamDoc.getString("teamName");

                    WriteBatch batch = db.batch();
                    DocumentReference teamRef = db.collection("teams").document(teamId);
                    batch.update(teamRef, "members." + currentUser.getUid(), "Member");
                    DocumentReference userRef = db.collection("users").document(currentUser.getUid());
                    batch.update(userRef, "teamIds", FieldValue.arrayUnion(teamId));

                    batch.commit()
                            .addOnSuccessListener(aVoid -> {
                                setLoading(false);
                                Toast.makeText(TeamActivity.this, "Successfully joined '" + teamName + "'!", Toast.LENGTH_SHORT).show();
                                teamCodeInput.setText("");
                            })
                            .addOnFailureListener(e -> {
                                setLoading(false);
                                Log.e(TAG, "Error committing join team batch", e);
                                Toast.makeText(this, "Could not join team.", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Log.e(TAG, "Error finding team by code", e);
                    Toast.makeText(this, "Error finding team. Check your connection.", Toast.LENGTH_SHORT).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        createTeamButton.setEnabled(!isLoading);
        joinTeamButton.setEnabled(!isLoading);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_join_team) {
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }
        Intent intent = null;
        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_projects) {
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        }

        if (intent != null) {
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
