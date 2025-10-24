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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeamActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "TeamActivity";

    // --- UI Elements ---
    private TextInputEditText teamNameInput;
    private TextInputEditText teamCodeInput;
    private Button createTeamButton;
    private Button joinTeamButton;
    private ImageButton menuButton;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ProgressBar progressBar;

    // --- Firebase ---
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance(); // No need to specify DB name unless you have multiple
        currentUser = mAuth.getCurrentUser();

        // If no user is logged in, they can't be on this screen. Go back to login.
        if (currentUser == null) {
            Toast.makeText(this, "Authentication required.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class)); // Make sure MainActivity is your login screen
            finish();
            return;
        }

        findViews();
        setupListeners();
    }

    private void findViews() {
        teamNameInput = findViewById(R.id.team_name_input);
        teamCodeInput = findViewById(R.id.team_code_input);
        createTeamButton = findViewById(R.id.create_team_button);
        joinTeamButton = findViewById(R.id.join_team_button);
        drawerLayout = findViewById(R.id.drawer_layout);
        menuButton = findViewById(R.id.menu_button);
        navigationView = findViewById(R.id.navigation_view);
        // Ensure you have a ProgressBar with this ID in your activity_team.xml
        progressBar = findViewById(R.id.team_progress_bar);
    }

    private void setupListeners() {
        navigationView.setNavigationItemSelectedListener(this);

        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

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

        // Generate a random 6-character code
        String joinCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        // Prepare the data for the new team document
        Map<String, Object> teamData = new HashMap<>();
        teamData.put("teamName", teamName);
        teamData.put("createdBy", currentUser.getUid());
        teamData.put("createdAt", FieldValue.serverTimestamp());
        teamData.put("joinCode", joinCode);
        teamData.put("memberUids", Arrays.asList(currentUser.getUid())); // Creator is the first member

        // Use a batch write to perform both operations atomically (all or nothing)
        WriteBatch batch = db.batch();

        // 1. Create the new team document
        DocumentReference newTeamRef = db.collection("teams").document();
        batch.set(newTeamRef, teamData);

        // 2. Update the user's document to add the new team ID
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        batch.update(userRef, "teamIds", FieldValue.arrayUnion(newTeamRef.getId()));

        // Commit the batch
        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(TeamActivity.this, "Team '" + teamName + "' created! Share code: " + joinCode, Toast.LENGTH_LONG).show();
                    teamNameInput.setText("");
                    // TODO: Refresh a list of teams if you are displaying one
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Log.e(TAG, "Error creating team", e);
                    Toast.makeText(TeamActivity.this, "Error creating team. Please try again.", Toast.LENGTH_SHORT).show();
                });
    }

    private void joinTeam() {
        String teamCode = teamCodeInput.getText().toString().trim();
        if (TextUtils.isEmpty(teamCode)) {
            teamCodeInput.setError("Team code cannot be empty");
            return;
        }

        setLoading(true);

        // Find the team with the matching join code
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

                    // Use a batch write for atomic operation
                    WriteBatch batch = db.batch();

                    // 1. Add the current user's UID to the team's "memberUids" array
                    DocumentReference teamRef = db.collection("teams").document(teamId);
                    batch.update(teamRef, "memberUids", FieldValue.arrayUnion(currentUser.getUid()));

                    // 2. Add the team's ID to the user's "teamIds" array
                    DocumentReference userRef = db.collection("users").document(currentUser.getUid());
                    batch.update(userRef, "teamIds", FieldValue.arrayUnion(teamId));

                    // Commit the batch
                    batch.commit()
                            .addOnSuccessListener(aVoid -> {
                                setLoading(false);
                                Toast.makeText(TeamActivity.this, "Successfully joined '" + teamName + "'!", Toast.LENGTH_SHORT).show();
                                teamCodeInput.setText("");
                                // TODO: Refresh list of teams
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
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        createTeamButton.setEnabled(!isLoading);
        joinTeamButton.setEnabled(!isLoading);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // Your navigation logic is good. Just ensure the class names exist.
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        } else if (id == R.id.nav_projects) {
            startActivity(new Intent(this, ProjectsActivity.class));
            finish();
        } else if (id == R.id.nav_join_team) {
            // Already on this screen
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, MyProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            FirebaseAuth.getInstance().signOut();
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
