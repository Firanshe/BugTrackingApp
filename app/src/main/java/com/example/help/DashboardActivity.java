package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.Timestamp;

import java.util.Calendar;
import java.util.Date;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "DashboardActivity";

    // --- UI Views ---
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private TextView welcomeText;
    private TextView bugsReportedCount, openBugsCount, bugsSquashedCount;
    private Button newBugButton;
    private Button viewTeamButton;

    // --- Firebase ---
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Find all views from the XML layout
        findViews();

        // Set up all click listeners
        setupListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Refresh data every time the screen becomes visible
        updateUI();
    }

    private void findViews() {
        // Navigation components
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        ImageButton menuButton = findViewById(R.id.menu_button);
        navigationView.setNavigationItemSelectedListener(this);
        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));


        // Header and Statistic TextViews
        welcomeText = findViewById(R.id.welcome_text);
        bugsReportedCount = findViewById(R.id.bugs_reported_count);
        openBugsCount = findViewById(R.id.open_bugs_count);
        bugsSquashedCount = findViewById(R.id.bugs_squashed_count);

        // Action Buttons
        newBugButton = findViewById(R.id.new_bug_button);
        viewTeamButton = findViewById(R.id.view_team_button);
    }

    private void setupListeners() {
        // --- "+ New Bug" Button Functionality ---
        newBugButton.setOnClickListener(v -> {
            // This now correctly points to your detailed bug creation screen
            Intent intent = new Intent(DashboardActivity.this, CreateBugActivity.class);
            startActivity(intent);
        });

        // "View Team" Button
        viewTeamButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TeamActivity.class);
            startActivity(intent);
            finish(); // Also add finish here for consistency
        });

        // Bottom Navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                // Already here, do nothing
                return true;
            } else if (itemId == R.id.nav_projects) {
                startActivity(new Intent(this, ProjectsActivity.class));
                finish(); // Add finish()
                return true;
            } else if (itemId == R.id.nav_teams) {
                startActivity(new Intent(this, TeamActivity.class));
                finish(); // Add finish()
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, MySettingsActivity.class));
                finish(); // Add finish()
                return true;
            }
            return false;
        });
    }

    private void updateUI() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is logged in
            // FIX: Pass the entire currentUser object to fetch user data
            fetchUserData(currentUser);
            fetchBugStatistics(currentUser.getUid());
            // Make sure the bottom navigation shows the correct selected item
            bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);
        } else {
            // User is not logged in, redirect to login screen
            Toast.makeText(this, "Please log in to continue.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    // FIX: Changed method to accept FirebaseUser to also get the email
    private void fetchUserData(FirebaseUser currentUser) {
        String userId = currentUser.getUid();
        String userEmail = currentUser.getEmail();

        db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot != null && documentSnapshot.exists()) {
                String name = documentSnapshot.getString("name");
                if (name != null && !name.isEmpty()) {
                    welcomeText.setText("Welcome, " + name.split(" ")[0] + "!");
                    // Call the new method to update the nav header
                    updateNavHeader(name, userEmail);
                } else {
                    welcomeText.setText("Welcome!");
                    // Fallback if name is not in Firestore
                    updateNavHeader("User", userEmail);
                }
            }
        }).addOnFailureListener(e -> {
            // Fallback on any failure
            welcomeText.setText("Welcome!");
            updateNavHeader("User", userEmail);
        });
    }

    /**
     * FIX: New method to update the name and email in the NavigationView header.
     */
    private void updateNavHeader(String name, String email) {
        // Get the header view from the NavigationView
        View headerView = navigationView.getHeaderView(0);
        // Find the TextViews within that header view
        TextView navHeaderUsername = headerView.findViewById(R.id.header_username);
        TextView navHeaderEmail = headerView.findViewById(R.id.header_email);

        // Set the text
        if (navHeaderUsername != null) {
            navHeaderUsername.setText(name);
        }
        if (navHeaderEmail != null) {
            navHeaderEmail.setText(email);
        }
    }


    private void fetchBugStatistics(String userId) {
        // --- Get Bugs Reported This Week ---
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -7);
        Date oneWeekAgo = cal.getTime();
        Timestamp oneWeekAgoTimestamp = new Timestamp(oneWeekAgo);

        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereGreaterThanOrEqualTo("createdAt", oneWeekAgoTimestamp)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> bugsReportedCount.setText(String.valueOf(queryDocumentSnapshots.size())))
                .addOnFailureListener(e -> {
                    bugsReportedCount.setText("-");
                    Log.e(TAG, "Error fetching weekly bugs", e);
                });

        // --- Get Open Bugs ---
        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereEqualTo("status", "Open")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> openBugsCount.setText(String.valueOf(queryDocumentSnapshots.size())))
                .addOnFailureListener(e -> {
                    openBugsCount.setText("-");
                    Log.e(TAG, "Error fetching open bugs", e);
                });


        // --- Get Squashed (Closed) Bugs ---
        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereEqualTo("status", "Closed")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> bugsSquashedCount.setText(String.valueOf(queryDocumentSnapshots.size())))
                .addOnFailureListener(e -> {
                    bugsSquashedCount.setText("-");
                    Log.e(TAG, "Error fetching closed bugs", e);
                });
    }

    // --- Side Navigation Menu Logic ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_dashboard) {
            // Do nothing, we are already here.
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }

        // Prepare the intent based on the clicked item
        if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_projects) {
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_bugs_reported) { // Assuming you have this ID in nav_menu.xml
            intent = new Intent(this, BugsReportedActivity.class);
        } else if (id == R.id.nav_join_team) {
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, MySettingsActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
            return true; // Exit the method here
        }

        // If an intent was created, start the activity and finish the current one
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
