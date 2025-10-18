package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class MyProfileActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton menuButton;

    // --- FIX: Add TextView for the profile name/email ---
    private TextView profileNameTextView, profileEmailTextView, bugsReportedStat, bugsCompletedStat;
    private RecyclerView activityRecyclerView;
    private Button loginButton, logoutButton;

    // Firebase Auth
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        findViews();
        setupNavigationDrawer();
        setupLoginLogoutButtons();
        loadUserData();
        updateUI();
    }

    private void findViews() {
        drawerLayout = findViewById(R.id.drawer_layout_profile);
        navigationView = findViewById(R.id.navigation_view_profile);
        menuButton = findViewById(R.id.menu_button_profile);

        // --- FIX: Find the TextView for the profile name by its ID ---
        profileNameTextView = findViewById(R.id.profile_name);
        profileEmailTextView = findViewById(R.id.profile_email);
        bugsReportedStat = findViewById(R.id.bugs_reported_stat);
        bugsCompletedStat = findViewById(R.id.bugs_completed_stat);
        activityRecyclerView = findViewById(R.id.profile_activity_recycler_view);

        // Login/Logout buttons
        loginButton = findViewById(R.id.login_button);
        logoutButton = findViewById(R.id.logout_button);
    }

    private void setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener(this);
        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });
    }

    private void setupLoginLogoutButtons() {
        loginButton.setOnClickListener(v -> {
            // Navigate to login screen
            Intent loginIntent = new Intent(MyProfileActivity.this, MainActivity.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(loginIntent);
            finish();
        });

        logoutButton.setOnClickListener(v -> {
            performLogout();
        });
    }

    private void loadUserData() {
        // Check if user is logged in with Firebase
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            // User is logged in with Firebase
            profileNameTextView.setText(currentUser.getDisplayName() != null ?
                    currentUser.getDisplayName() : "User");
            profileEmailTextView.setText(currentUser.getEmail());
        } else {
            // Fallback to UserManager
            String username = UserManager.getInstance().getLoggedInUsername();
            if (username != null && !username.isEmpty()) {
                profileNameTextView.setText(username);
                profileEmailTextView.setText(""); // No email from UserManager
            } else {
                profileNameTextView.setText("Guest User");
                profileEmailTextView.setText("Please login to continue");
            }
        }

        // Load stats
        int totalBugs = BugManager.getInstance().getBugList().size();
        long completedBugs = BugManager.getInstance().getBugList().stream()
                .filter(b -> "Completed".equalsIgnoreCase(b.getStatus()))
                .count();

        bugsReportedStat.setText(String.valueOf(totalBugs));
        bugsCompletedStat.setText(String.valueOf(completedBugs));

        // Setup RecyclerView for recent activity
        ArrayList<ActivityItem> activityList = ActivityManager.getInstance().getActivityList();
        activityRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        ActivityAdapter adapter = new ActivityAdapter(activityList);
        activityRecyclerView.setAdapter(adapter);
    }

    private void updateUI() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            // User is logged in
            loginButton.setVisibility(View.GONE);
            logoutButton.setVisibility(View.VISIBLE);
        } else {
            // User is not logged in
            loginButton.setVisibility(View.VISIBLE);
            logoutButton.setVisibility(View.GONE);
        }
    }

    private void performLogout() {
        // Firebase logout
        mAuth.signOut();

        // Clear all manager data
        ProjectManager.getInstance().getProjectList().clear();
        ActivityManager.getInstance().getActivityList().clear();
        BugManager.getInstance().getBugList().clear();
        TeamManager.getInstance().clearData();
        UserManager.getInstance().clearData();

        Intent logoutIntent = new Intent(this, MainActivity.class);
        logoutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(logoutIntent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // --- FIX: Corrected the navigation logic to avoid finishing the activity unnecessarily ---
        Intent intent = null;
        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_projects) {
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_bugs_reported) {
            intent = new Intent(this, BugsReportedActivity.class);
        } else if (id == R.id.nav_join_create_team) {
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_profile) {
            // Already on this screen, do nothing.
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, MySettingsActivity.class);
        } else if (id == R.id.nav_logout) {
            performLogout();
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }

        if (intent != null) {
            startActivity(intent);
            // Only finish if you don't want to return to this screen with the back button
            // finish();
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

    // Add the ActivityAdapter class here
    private class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {
        private ArrayList<ActivityItem> activityList;

        public ActivityAdapter(ArrayList<ActivityItem> activityList) {
            this.activityList = activityList;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_activity, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ActivityItem activity = activityList.get(position);

            // Set the activity description and timestamp
            holder.activityText.setText(activity.getDescription());
            holder.activityDate.setText(activity.getTimestamp());

            // Set the profile image
            if (activity.getImageResId() != 0) {
                holder.personImage.setImageResource(activity.getImageResId());
            } else {
                // Set a default profile image - make sure this drawable exists
                holder.personImage.setImageResource(R.drawable.ic_default_profile);
            }
        }

        @Override
        public int getItemCount() {
            return activityList != null ? activityList.size() : 0;
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView activityText, activityDate;
            ImageView personImage;
            MaterialCardView personImageCard;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                activityText = itemView.findViewById(R.id.activity_text);
                activityDate = itemView.findViewById(R.id.activity_date);
                personImage = itemView.findViewById(R.id.person_image);
                personImageCard = itemView.findViewById(R.id.person_image_card);
            }
        }
    }
}