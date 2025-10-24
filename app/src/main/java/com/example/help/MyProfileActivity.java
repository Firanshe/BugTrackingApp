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

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class MyProfileActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "MyProfileActivity";

    // --- Views ---
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView userNameText, userEmailText;
    private TextView bugsReportedStat, bugsCompletedStat;
    private Button logoutButton;
    private Button loginButton; // The login button from your XML

    // --- Firebase ---
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        // --- Initialize Firebase (Standard way, no need to specify DB name) ---
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // --- Find views from your XML ---
        drawerLayout = findViewById(R.id.drawer_layout_profile);
        ImageButton menuButton = findViewById(R.id.menu_button_profile);
        navigationView = findViewById(R.id.navigation_view_profile);

        userNameText = findViewById(R.id.profile_name);
        userEmailText = findViewById(R.id.profile_email);
        bugsReportedStat = findViewById(R.id.bugs_reported_stat);
        bugsCompletedStat = findViewById(R.id.bugs_completed_stat);
        logoutButton = findViewById(R.id.logout_button);
        loginButton = findViewById(R.id.login_button); // Find the login button

        // --- Setup Listeners ---
        setupSideNavigation(menuButton);
        setupClickListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Update the entire UI when the activity becomes visible
        updateUI();
    }

    private void setupSideNavigation(ImageButton menuButton) {
        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_profile);
        menuButton.setOnClickListener(v -> {
            if (drawerLayout != null && !drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });
    }

    private void setupClickListeners() {
        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            // Show a confirmation toast
            Toast.makeText(MyProfileActivity.this, "Logged out successfully.", Toast.LENGTH_SHORT).show();
            // After logging out, update the screen to show the "Guest" state
            updateUI();
        });

        loginButton.setOnClickListener(v -> {
            // If the user is a guest, this button sends them to the login screen
            Intent intent = new Intent(MyProfileActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void updateUI() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // --- User is LOGGED IN ---
            // Set email from authentication
            userEmailText.setText(currentUser.getEmail());

            // Make the correct buttons visible
            logoutButton.setVisibility(View.VISIBLE);
            loginButton.setVisibility(View.GONE);

            // Fetch name and stats from Firestore database
            fetchUserDataFromFirestore(currentUser.getUid());
            fetchBugStatistics(currentUser.getUid());
        } else {
            // --- User is LOGGED OUT (Guest) ---
            userNameText.setText("Guest User");
            userEmailText.setText("Please log in to see your profile");
            bugsReportedStat.setText("0");
            bugsCompletedStat.setText("0");

            // Make the correct buttons visible
            logoutButton.setVisibility(View.GONE);
            loginButton.setVisibility(View.VISIBLE);
        }
    }

    /**
     * FIX: Fetches the user's name from the 'users' collection in Firestore.
     * This is the reliable way to get user profile data.
     */
    private void fetchUserDataFromFirestore(String userId) {
        DocumentReference userDocRef = db.collection("users").document(userId);
        userDocRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot != null && documentSnapshot.exists()) {
                // Get the 'name' field from the document
                String name = documentSnapshot.getString("name");
                if (name != null && !name.isEmpty()) {
                    userNameText.setText(name);
                } else {
                    // If the name field doesn't exist, use a placeholder
                    userNameText.setText("No name set");
                }
            } else {
                Log.w(TAG, "User document does not exist for ID: " + userId);
                userNameText.setText("User Not Found");
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error fetching user name", e);
            userNameText.setText("Error");
        });
    }

    private void fetchBugStatistics(String userId) {
        // Fetch total bugs reported by user
        db.collection("bugs").whereEqualTo("reporterId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bugsReportedStat.setText(String.valueOf(queryDocumentSnapshots.size()));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error getting total bugs count.", e);
                    bugsReportedStat.setText("-");
                });

        // Fetch bugs squashed (status "Closed") by user
        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .whereEqualTo("status", "Closed")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bugsCompletedStat.setText(String.valueOf(queryDocumentSnapshots.size()));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error getting completed bugs count.", e);
                    bugsCompletedStat.setText("-");
                });
    }

    // Your onNavigationItemSelected and onBackPressed methods are well-written and need no changes.
    // They are included here for completeness.
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }

        Intent intent = null;
        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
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
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
            return true;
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
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }
}
