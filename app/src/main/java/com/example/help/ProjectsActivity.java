package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// This is the single, correct activity for your projects screen, now using Bottom Navigation.
public class ProjectsActivity extends AppCompatActivity {

    private static final int CREATE_PROJECT_REQUEST = 1;

    // --- Views From Your XML (DrawerLayout views have been removed) ---
    private Button createProjectButton;
    private RecyclerView projectsRecyclerView;
    private LinearLayout noProjectsView;
    private Spinner projectsSpinner, statusSpinner, prioritySpinner;
    private BottomNavigationView bottomNavigationView;

    // --- Data & Adapters ---
    private ProjectAdapter projectAdapter;
    private final ArrayList<Project> projectList = new ArrayList<>();

    // --- Firebase & Repository ---
    private ProjectRepository projectRepository;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db; // Needed for complex queries

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // This activity controls the activity_projects.xml layout, which now uses Bottom Navigation
        setContentView(R.layout.activity_projects);

        // --- Initialization ---
        projectRepository = new ProjectRepository();
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // --- Setup ---
        findViews();
        setupRecyclerView();
        setupListeners();
        setupBottomNavigation(); // Added this
        setupSpinners(); // This will trigger the initial data load
    }

    private void findViews() {
        // FIX 1: Removed findViewById for drawer, menu button, and side navigation view
        createProjectButton = findViewById(R.id.create_project_button);
        projectsRecyclerView = findViewById(R.id.projects_recycler_view);
        noProjectsView = findViewById(R.id.no_projects_view);
        projectsSpinner = findViewById(R.id.spinner_projects);
        statusSpinner = findViewById(R.id.spinner_status);
        prioritySpinner = findViewById(R.id.spinner_priority);
        bottomNavigationView = findViewById(R.id.bottom_navigation); // Added this
    }

    private void setupRecyclerView() {
        projectAdapter = new ProjectAdapter(projectList);
        projectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        projectsRecyclerView.setAdapter(projectAdapter);
    }

    private void setupListeners() {
        // FIX 2: Removed listeners for the side menu and menu button
        // Listener for the create project button
        createProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProjectsActivity.this, CreateProjectActivity.class);
            startActivityForResult(intent, CREATE_PROJECT_REQUEST);
        });

        // A single listener for all three filter spinners
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // When any filter is changed, reload the data from Firestore
                loadProjectsFromFirestore();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        projectsSpinner.setOnItemSelectedListener(filterListener);
        statusSpinner.setOnItemSelectedListener(filterListener);
        prioritySpinner.setOnItemSelectedListener(filterListener);
    }

    // --- NEW: Method to handle Bottom Navigation ---
    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_projects); // Highlight the current tab

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_projects) {
                return true; // Already here
            } else if (itemId == R.id.nav_dashboard) {
                startActivity(new Intent(getApplicationContext(), DashboardActivity.class));
                finish(); // Close current activity
                return true;
            } else if (itemId == R.id.nav_bugs_reported) {
                startActivity(new Intent(getApplicationContext(), BugsReportedActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(getApplicationContext(), MyProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }


    private void setupSpinners() {
        // --- Setup static spinners for status and priority ---
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        // --- Fetch project names from Firestore for the project spinner ---
        projectRepository.getAllProjects().addOnSuccessListener(queryDocumentSnapshots -> {
            List<String> projectNames = new ArrayList<>();
            projectNames.add("All Projects"); // Add the "All" option first
            // FIX 3: Corrected the typo from QueryDocumentSnapshots to QueryDocumentSnapshot
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                // FIX 4: Correctly call getString on the document itself
                String projectName = document.getString("projectName");
                if (projectName != null && !projectName.isEmpty()) {
                    projectNames.add(projectName);
                }
            }
            ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
            projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            projectsSpinner.setAdapter(projectsAdapter);

            // Trigger the first data load after spinners are ready
            loadProjectsFromFirestore();
        });
    }

    private void loadProjectsFromFirestore() {
        if (projectsSpinner == null || statusSpinner == null || prioritySpinner == null) {
            return;
        }

        Query query = db.collection("projects");

        String selectedProject = projectsSpinner.getSelectedItem() != null ? projectsSpinner.getSelectedItem().toString() : "All Projects";
        String selectedStatus = statusSpinner.getSelectedItem() != null ? statusSpinner.getSelectedItem().toString() : "All Statuses";
        String selectedPriority = prioritySpinner.getSelectedItem() != null ? prioritySpinner.getSelectedItem().toString() : "All Priorities";

        if (!selectedProject.equals("All Projects")) {
            query = query.whereEqualTo("projectName", selectedProject);
        }
        if (!selectedStatus.equals("All Statuses")) {
            query = query.whereEqualTo("status", selectedStatus);
        }
        if (!selectedPriority.equals("All Priorities")) {
            query = query.whereEqualTo("priority", selectedPriority);
        }

        query.orderBy("createdAt", Query.Direction.DESCENDING).get().addOnSuccessListener(queryDocumentSnapshots -> {
            projectList.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Project project = document.toObject(Project.class);
                project.setId(document.getId());
                projectList.add(project);
            }
            updateProjectsView();
        }).addOnFailureListener(e -> {
            Toast.makeText(ProjectsActivity.this, "Failed to load projects: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_PROJECT_REQUEST && resultCode == RESULT_OK) {
            Toast.makeText(this, "Refreshing project list...", Toast.LENGTH_SHORT).show();
            setupSpinners();
        }
    }

    private void updateProjectsView() {
        if (projectsRecyclerView != null && noProjectsView != null && projectAdapter != null) {
            projectAdapter.notifyDataSetChanged();
            if (projectList.isEmpty()) {
                noProjectsView.setVisibility(View.VISIBLE);
                projectsRecyclerView.setVisibility(View.GONE);
            } else {
                noProjectsView.setVisibility(View.GONE);
                projectsRecyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    // FIX 5: DELETED the onNavigationItemSelected and onBackPressed methods, as they were for the DrawerLayout.
}
