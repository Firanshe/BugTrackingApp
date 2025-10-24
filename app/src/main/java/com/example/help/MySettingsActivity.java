package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MySettingsActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_settings);

        // This correctly loads your settings fragment into the container
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_container, new SettingsFragment())
                    .commit();
        }

        // --- Standard Header & Navigation Setup ---
        drawerLayout = findViewById(R.id.drawer_layout_settings);
        ImageButton menuButton = findViewById(R.id.menu_button_settings);
        NavigationView navigationView = findViewById(R.id.navigation_view_settings);

        menuButton.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END);
            } else {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_settings); // Correctly highlights 'Settings' in the menu
    }

    /**
     * This inner class is the settings screen itself.
     * It now includes the logic to handle the "Sign Out" button click.
     */
    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.root_preferences, rootKey);

            // --- FIX: Added Logout Logic for the Preference Button ---
            Preference logoutButton = findPreference("logout");
            if (logoutButton != null) {
                logoutButton.setOnPreferenceClickListener(preference -> {
                    if (getActivity() == null) return false;

                    // 1. Sign the user out from Firebase
                    FirebaseAuth.getInstance().signOut();

                    // 2. Create an Intent to go back to the MainActivity (Login Screen)
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    // 3. Clear the activity stack so the user can't press "back" to get into the app
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    getActivity().finish(); // Close the settings activity

                    return true;
                });
            }
        }
    }

    /**
     * This method handles all clicks from the slide-out navigation menu.
     * It is now complete.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_projects) {
            // --- FIX: Added missing 'Projects' case ---
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_bugs_reported) {
            intent = new Intent(this, BugsReportedActivity.class);
        } else if (id == R.id.nav_join_team) {
            // --- FIX: Added missing 'Join/Create Team' case ---
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_settings) {
            // Already here, so just close the drawer
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        } else if (id == R.id.nav_logout) {
            // --- FIX: Implemented full logout logic ---
            FirebaseAuth.getInstance().signOut();
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish(); // Finish this activity
            return true; // Stop further execution
        }

        if (intent != null) {
            startActivity(intent);
            finish(); // Finish current activity to prevent stack buildup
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
