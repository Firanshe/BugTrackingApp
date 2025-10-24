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
import com.google.firebase.Timestamp;

import java.util.Calendar;
import java.util.Date;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "DashboardActivity";

    // --- UI Views ---
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private TextView welcomeText; // This is the TextView you want to update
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
        // This is where we link the Java variable to your XML TextView
        welcomeText = findViewById(R.id.welcome_text);
        bugsReportedCount = findViewById(R.id.bugs_reported_count);
        openBugsCount = findViewById(R.id.open_bugs_count);
        bugsSquashedCount = findViewById(R.id.bugs_squashed_count);

        // Action Buttons
        newBugButton = findViewById(R.id.new_bug_button);
        viewTeamButton = findViewById(R.id.view_team_button);
    }

    private void setupListeners() {
        // Your existing listeners...
        newBugButton.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, CreateBugActivity.class));
        });

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                return true;
            } else if (itemId == R.id.nav_projects) {
                startActivity(new Intent(this, ProjectsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_teams) {
                startActivity(new Intent(this, TeamActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(this, MySettingsActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void updateUI() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is logged in, fetch their data
            fetchUserData(currentUser);
            fetchBugStatistics(currentUser.getUid());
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

    /**
     * FIX: This method fetches user data and updates the UI elements.
     */
    private void fetchUserData(FirebaseUser currentUser) {
        String userId = currentUser.getUid();
        String userEmail = currentUser.getEmail();

        // Fetch user document from Firestore
        db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot != null && documentSnapshot.exists()) {
                String name = documentSnapshot.getString("name");
                if (name != null && !name.isEmpty()) {
                    // *** THIS IS THE KEY FIX ***
                    // Set the text on the 'welcome_text' TextView
                    welcomeText.setText("Welcome, " + name.split(" ")[0] + "!"); // Shows first name

                    // Also update the side navigation drawer header
                    updateNavHeader(name, userEmail);
                } else {
                    // Fallback if name is not in the database
                    welcomeText.setText("Welcome!");
                    updateNavHeader("User", userEmail);
                }
            }
        }).addOnFailureListener(e -> {
            // Fallback on any failure
            welcomeText.setText("Welcome!");
            updateNavHeader("User", userEmail);
            Log.e(TAG, "Error fetching user data", e);
        });
    }

    /**
     * This helper method updates the name and email in the NavigationView header.
     */
    private void updateNavHeader(String name, String email) {
        View headerView = navigationView.getHeaderView(0);
        TextView navHeaderUsername = headerView.findViewById(R.id.header_username);
        TextView navHeaderEmail = headerView.findViewById(R.id.header_email);

        if (navHeaderUsername != null) {
            navHeaderUsername.setText(name);
        }
        if (navHeaderEmail != null) {
            navHeaderEmail.setText(email);
        }
    }


    private void fetchBugStatistics(String userId) {
        // Your existing code to fetch bug statistics...
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -7);
        Date oneWeekAgo = cal.getTime();
        Timestamp oneWeekAgoTimestamp = new Timestamp(oneWeekAgo);

        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereGreaterThanOrEqualTo("createdAt", oneWeekAgoTimestamp)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> bugsReportedCount.setText(String.valueOf(queryDocumentSnapshots.size())));

        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereEqualTo("status", "Open")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> openBugsCount.setText(String.valueOf(queryDocumentSnapshots.size())));

        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereEqualTo("status", "Closed")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> bugsSquashedCount.setText(String.valueOf(queryDocumentSnapshots.size())));
    }

    // --- Side Navigation Menu Logic ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_dashboard) {
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }

        if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_projects) {
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_bugs_reported) {
            intent = new Intent(this, BugsReportedActivity.class);
        } else if (id == R.id.nav_join_team) {
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, MySettingsActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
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
