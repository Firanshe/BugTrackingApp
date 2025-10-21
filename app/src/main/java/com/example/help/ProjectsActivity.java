package com.example.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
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
import java.util.List;

// This activity now uses ProjectRepository for all database operations.
public class ProjectsActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private Button createProjectButton;
    private RecyclerView projectsRecyclerView;
    private LinearLayout noProjectsView;
    private NavigationView navigationView;
    private Spinner projectsSpinner, statusSpinner, prioritySpinner;

    private ProjectAdapter projectAdapter;
    private ArrayList<Project> filteredProjectList = new ArrayList<>();

    // --- FIX 1: Use ProjectRepository instead of direct Firestore instance ---
    private ProjectRepository projectRepository;
    private FirebaseAuth mAuth;

    private static final int CREATE_PROJECT_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projects);

        // --- Initialize Repository and Auth ---
        projectRepository = new ProjectRepository(); // Initialize the new repository
        mAuth = FirebaseAuth.getInstance();

        // --- Find all views ---
        findViews();
        setupListeners();
        setupRecyclerView();
        setupSpinners();
    }

    private void findViews() {
        drawerLayout = findViewById(R.id.drawer_layout_projects);
        menuButton = findViewById(R.id.menu_button_projects);
        navigationView = findViewById(R.id.navigation_view_projects);
        createProjectButton = findViewById(R.id.create_project_button);
        projectsRecyclerView = findViewById(R.id.projects_recycler_view);
        noProjectsView = findViewById(R.id.no_projects_view);
        projectsSpinner = findViewById(R.id.spinner_projects);
        statusSpinner = findViewById(R.id.spinner_status);
        prioritySpinner = findViewById(R.id.spinner_priority);
    }

    private void setupListeners() {
        navigationView.setNavigationItemSelectedListener(this);
        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        createProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProjectsActivity.this, CreateProjectActivity.class);
            startActivityForResult(intent, CREATE_PROJECT_REQUEST);
        });

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // When a filter is selected, re-query the database using the repository.
                loadProjects();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        projectsSpinner.setOnItemSelectedListener(filterListener);
        statusSpinner.setOnItemSelectedListener(filterListener);
        prioritySpinner.setOnItemSelectedListener(filterListener);
    }

    private void setupRecyclerView() {
        projectAdapter = new ProjectAdapter(filteredProjectList);
        projectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        projectsRecyclerView.setAdapter(projectAdapter);
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        // --- FIX 2: Use the repository to get project names for the spinner ---
        projectRepository.getAllProjects().addOnSuccessListener(queryDocumentSnapshots -> {
            List<String> projectNames = new ArrayList<>();
            projectNames.add("All Projects");
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                projectNames.add(document.getString("projectName"));
            }
            ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
            projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            projectsSpinner.setAdapter(projectsAdapter);

            // After setting up spinners, perform the initial data load
            loadProjects();
        });
    }

    // --- FIX 3: Renamed to loadProjects() and simplified by using the repository ---
    private void loadProjects() {
        if (projectsSpinner == null || statusSpinner == null || prioritySpinner == null || projectsSpinner.getSelectedItem() == null) {
            return;
        }

        // The repository doesn't support complex filtering yet, so we will do it here for now.
        // In the future, this logic can be moved into the ProjectRepository.
        Query query = FirebaseFirestore.getInstance().collection("projects");

        String selectedProject = projectsSpinner.getSelectedItem().toString();
        String selectedStatus = statusSpinner.getSelectedItem().toString();
        String selectedPriority = prioritySpinner.getSelectedItem().toString();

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
            filteredProjectList.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Project project = document.toObject(Project.class);
                project.setId(document.getId());
                filteredProjectList.add(project);
            }
            updateProjectsView();
        }).addOnFailureListener(e -> {
            Toast.makeText(ProjectsActivity.this, "Failed to load projects.", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_PROJECT_REQUEST && resultCode == RESULT_OK) {
            // After creating a project, refresh the spinners and the project list
            setupSpinners();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the data when coming back to the activity
        setupSpinners();
    }

    public void updateProjectsView() {
        if (projectsRecyclerView != null && noProjectsView != null && projectAdapter != null) {
            projectAdapter.notifyDataSetChanged();
            if (filteredProjectList.isEmpty()) {
                noProjectsView.setVisibility(View.VISIBLE);
                projectsRecyclerView.setVisibility(View.GONE);
            } else {
                noProjectsView.setVisibility(View.GONE);
                projectsRecyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_projects) {
            // Already here
        } else if (id == R.id.nav_bugs_reported) {
            intent = new Intent(this, BugsReportedActivity.class);
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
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
