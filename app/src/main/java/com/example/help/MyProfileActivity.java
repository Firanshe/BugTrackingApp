package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MyProfileActivity extends AppCompatActivity {

    private static final String TAG = "MyProfileActivity";

    // --- Views from your XML layout ---
    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private TextView userNameText, userEmailText;
    private TextView bugsReportedStat, bugsCompletedStat;
    private Button logoutButton, loginButton;
    private NavigationView navigationView;

    // --- Firebase ---
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        // --- Initialize Firebase ---
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // --- Find views using the IDs from your XML ---
        drawerLayout = findViewById(R.id.drawer_layout_profile);
        menuButton = findViewById(R.id.menu_button_profile);
        navigationView = findViewById(R.id.navigation_view_profile);

        userNameText = findViewById(R.id.profile_name);
        userEmailText = findViewById(R.id.profile_email);

        bugsReportedStat = findViewById(R.id.bugs_reported_stat);
        bugsCompletedStat = findViewById(R.id.bugs_completed_stat);

        logoutButton = findViewById(R.id.logout_button);
        loginButton = findViewById(R.id.login_button);

        // --- Setup Listeners ---
        setupListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // --- Load Data and Update UI ---
        updateUI();
    }

    private void updateUI() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is logged in
            loadUserProfile(currentUser);
            fetchBugStatistics(currentUser);
            logoutButton.setVisibility(View.VISIBLE);
            loginButton.setVisibility(View.GONE);
        } else {
            // User is logged out
            Log.w(TAG, "No user is currently signed in.");
            userNameText.setText("Guest User");
            userEmailText.setText("Please log in to see your profile");
            bugsReportedStat.setText("0");
            bugsCompletedStat.setText("0");
            logoutButton.setVisibility(View.GONE);
            loginButton.setVisibility(View.VISIBLE);
        }
    }

    private void setupListeners() {
        // Handle Menu Button to open the drawer
        menuButton.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END);
            } else {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        // Handle Logout Button
        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(MyProfileActivity.this, "Logged Out", Toast.LENGTH_SHORT).show();
            updateUI(); // Refresh the UI to show the logged-out state
        });

        // Handle Login Button
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MyProfileActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Handle Navigation Drawer item clicks (optional, but good practice)
        navigationView.setNavigationItemSelectedListener(item -> {
            // Handle navigation view item clicks here.
            // For example:
            // if (item.getItemId() == R.id.nav_home) { ... }
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        });
    }

    private void loadUserProfile(FirebaseUser currentUser) {
        String name = currentUser.getDisplayName();
        String email = currentUser.getEmail();

        userNameText.setText(name != null && !name.isEmpty() ? name : "No Name Provided");
        userEmailText.setText(email != null ? email : "No Email Provided");
    }

    private void fetchBugStatistics(FirebaseUser currentUser) {
        String userId = currentUser.getUid();

        // Query for bugs reported by the current user
        db.collection("bugs")
                .whereEqualTo("reporterId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalBugs = queryDocumentSnapshots.size();
                    bugsReportedStat.setText(String.valueOf(totalBugs));

                    long completedBugs = queryDocumentSnapshots.getDocuments().stream()
                            .filter(doc -> "Completed".equalsIgnoreCase(doc.getString("status")))
                            .count();

                    bugsCompletedStat.setText(String.valueOf(completedBugs));
                    Log.d(TAG, "Successfully fetched bug stats for user.");
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error getting bug statistics.", e);
                    bugsReportedStat.setText("0");
                    bugsCompletedStat.setText("0");
                });
    }

    @Override
    public void onBackPressed() {
        // If the drawer is open, close it first
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }
}
