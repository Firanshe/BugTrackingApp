package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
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

import java.util.Calendar;
import java.util.Date;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // --- Firebase ---
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // --- UI Views from your XML ---
    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private NavigationView navigationView; // Side navigation
    private BottomNavigationView bottomNavigationView; // Bottom navigation
    private TextView welcomeText, bugsReportedCount, openBugsCount, bugsSquashedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // --- Initialize Firebase ---
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // --- Find all the views from your layout ---
        findViews();

        // --- Setup the navigation listeners ---
        setupSideNavigation();
        setupBottomNavigation();

        // --- Load data from Firestore ---
        loadUserData();
        loadDashboardCounts();
    }

    private void findViews() {
        // --- Drawer and Header Views ---
        drawerLayout = findViewById(R.id.drawer_layout);
        menuButton = findViewById(R.id.menu_button);
        navigationView = findViewById(R.id.navigation_view);
        welcomeText = findViewById(R.id.welcome_text);

        // --- Bottom Navigation ---
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // --- Dashboard Count TextViews ---
        bugsReportedCount = findViewById(R.id.bugs_reported_count);
        openBugsCount = findViewById(R.id.open_bugs_count);
        bugsSquashedCount = findViewById(R.id.bugs_squashed_count);
    }

    private void setupSideNavigation() {
        // Listener for the side menu items (Profile, Settings, Logout, etc.)
        navigationView.setNavigationItemSelectedListener(this);

        // Listener for the top-right hamburger icon to open the side menu
        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });
    }

    private void setupBottomNavigation() {
        // Set the current screen's icon as selected
        bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);

        // Listener for the bottom navigation bar items
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                return true; // Already on this screen
            } else if (itemId == R.id.nav_projects) {
                startActivity(new Intent(getApplicationContext(), ProjectsActivity.class));
                finish(); // Finish current activity to prevent a stack of activities
                return true;
            } else if (itemId == R.id.nav_bugs_reported) {
                startActivity(new Intent(getApplicationContext(), BugsReportedActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // This might be a separate profile screen or handled by the side menu
                startActivity(new Intent(getApplicationContext(), MyProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String name = currentUser.getDisplayName();
            if (name != null && !name.isEmpty()) {
                welcomeText.setText("Welcome, " + name);
            } else {
                // Fallback to email if display name is not set
                welcomeText.setText("Welcome, " + currentUser.getEmail());
            }
        }
    }

    private void loadDashboardCounts() {
        // --- Calculate start of the week ---
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        Date startOfWeek = cal.getTime();

        // 1. Get Bugs Reported This Week
        db.collection("bugs")
                .whereGreaterThanOrEqualTo("createdAt", startOfWeek)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bugsReportedCount.setText(String.valueOf(queryDocumentSnapshots.size()));
                });

        // 2. Get Total Open Bugs
        db.collection("bugs")
                .whereEqualTo("status", "Open") // Assuming you have a status field
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    openBugsCount.setText(String.valueOf(queryDocumentSnapshots.size()));
                });

        // 3. Get Total Bugs Squashed (Closed/Resolved)
        db.collection("bugs")
                .whereEqualTo("status", "Closed") // Or "Resolved", "Squashed", etc.
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bugsSquashedCount.setText(String.valueOf(queryDocumentSnapshots.size()));
                });
    }

    // This method handles clicks for the SIDE navigation drawer
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_profile) { // Example: side menu has profile too
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_join_create_team) {
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, MySettingsActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
        }

        if (intent != null) {
            startActivity(intent);
        }

        drawerLayout.closeDrawer(GravityCompat.END); // Close the drawer after selection
        return true;
    }

    // Handle the back press to close the drawer first if it's open
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }
}
