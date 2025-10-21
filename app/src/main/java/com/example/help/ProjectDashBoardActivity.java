package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

class ProjectDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "ProjectDashboard";
    private static final int CREATE_PROJECT_REQUEST = 1;

    // --- Firebase ---
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // --- UI and Adapter ---
    private RecyclerView projectsRecyclerView;
    private ProjectAdapter projectAdapter;
    private ArrayList<Project> projectList = new ArrayList<>();

    // --- Views from your XML layout ---
    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private Button createProjectButton;
    private LinearLayout noProjectsView;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // This now correctly points to your layout file
        setContentView(R.layout.activity_projects);

        // --- Initialize Firebase and Views ---
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // --- FIX 1: Find views using the correct IDs from your XML ---
        drawerLayout = findViewById(R.id.drawer_layout_projects);
        menuButton = findViewById(R.id.menu_button_projects);
        createProjectButton = findViewById(R.id.create_project_button); // Correct ID for the button
        projectsRecyclerView = findViewById(R.id.projects_recycler_view);
        noProjectsView = findViewById(R.id.no_projects_view);
        navigationView = findViewById(R.id.navigation_view_projects);

        // --- Setup the UI ---
        setupRecyclerView();
        setupListeners();

        // --- Load initial data from the database ---
        loadProjectsFromFirestore();
    }

    private void setupRecyclerView() {
        // --- FIX 2: ProjectAdapter needs to be updated. For now, assume it takes one argument. ---
        projectAdapter = new ProjectAdapter(projectList);
        projectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        projectsRecyclerView.setAdapter(projectAdapter);
    }

    private void setupListeners() {
        // Listener for your "+ Create Project" button
        createProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateProjectActivity.class);
            startActivityForResult(intent, CREATE_PROJECT_REQUEST);
        });

        // Listener for your side menu button
        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        // Listener for the navigation drawer items
        navigationView.setNavigationItemSelectedListener(this);
    }

    private void loadProjectsFromFirestore() {
        db.collection("projects")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    projectList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Project project = document.toObject(Project.class);
                        project.setId(document.getId());
                        projectList.add(project);
                    }
                    projectAdapter.notifyDataSetChanged();
                    updateNoProjectsView(); // Check if the "No Projects" view should be shown
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load projects.", Toast.LENGTH_SHORT).show();
                    updateNoProjectsView();
                });
    }

    // This method shows or hides the "No projects found" message
    private void updateNoProjectsView() {
        if (projectList.isEmpty()) {
            noProjectsView.setVisibility(View.VISIBLE);
            projectsRecyclerView.setVisibility(View.GONE);
        } else {
            noProjectsView.setVisibility(View.GONE);
            projectsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_PROJECT_REQUEST && resultCode == RESULT_OK) {
            Toast.makeText(this, "Refreshing project list...", Toast.LENGTH_SHORT).show();
            loadProjectsFromFirestore();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // --- This is your navigation logic ---
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_projects) {
            // Already here, do nothing.
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
        } else {
            Toast.makeText(this, "Functionality not implemented.", Toast.LENGTH_SHORT).show();
        }

        if (intent != null) {
            startActivity(intent);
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
