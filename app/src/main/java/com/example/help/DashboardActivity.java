package com.example.help;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private TextView welcomeText;
    private BottomNavigationView bottomNavigationView;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton menuButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        welcomeText = findViewById(R.id.welcome_text);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        menuButton = findViewById(R.id.menu_button);

        // Set up Firebase user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            welcomeText.setText("Welcome, " + user.getEmail());
        } else {
            welcomeText.setText("Welcome, Guest");
        }

        // Set up sidebar navigation
        navigationView.setNavigationItemSelectedListener(this);
        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        // Set up bottom navigation
        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_projects) {
                    // Handle projects click
                    Intent projectsIntent = new Intent(DashboardActivity.this, ProjectsActivity.class);
                    startActivity(projectsIntent);
                    return true;
                } else if (itemId == R.id.nav_dashboard) {
                    // Already on dashboard, do nothing
                    return true;
                } else if (itemId == R.id.nav_add) {
                    // Handle add click - you can create an AddActivity or show a dialog
                    // Intent addIntent = new Intent(DashboardActivity.this, AddActivity.class);
                    // startActivity(addIntent);
                    return true;
                } else if (itemId == R.id.nav_reports) {
                    // Handle reports click
                    // Intent reportsIntent = new Intent(DashboardActivity.this, ReportsActivity.class);
                    // startActivity(reportsIntent);
                    return true;
                } else if (itemId == R.id.nav_settings) {
                    // Handle settings click
                    Intent settingsIntent = new Intent(DashboardActivity.this, MySettingsActivity.class);
                    startActivity(settingsIntent);
                    return true;
                }
                return false;
            }
        });

        // Set the dashboard item as selected
        bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        Intent intent = null;
        if (id == R.id.nav_dashboard) {
            // Already on dashboard, just close drawer
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        } else if (id == R.id.nav_projects) {
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_bugs_reported) {
            intent = new Intent(this, BugsReportedActivity.class);
        } else if (id == R.id.nav_join_create_team) {
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, MySettingsActivity.class);
        } else if (id == R.id.nav_logout) {
            // Perform logout
            performLogout();
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }

        if (intent != null) {
            startActivity(intent);
            // Optional: finish this activity if you don't want to come back to dashboard
            // finish();
        }

        drawerLayout.closeDrawer(GravityCompat.END);
        return true;
    }

    private void performLogout() {
        // Clear all manager data
        ProjectManager.getInstance().getProjectList().clear();
        ActivityManager.getInstance().getActivityList().clear();
        BugManager.getInstance().getBugList().clear();
        TeamManager.getInstance().clearData();
        UserManager.getInstance().clearData();

        // Firebase logout
        FirebaseAuth.getInstance().signOut();

        Intent logoutIntent = new Intent(this, MainActivity.class);
        logoutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(logoutIntent);
        finish();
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