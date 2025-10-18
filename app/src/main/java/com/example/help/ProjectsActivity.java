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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectsActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private Button createProjectButton;
    private RecyclerView projectsRecyclerView;
    private LinearLayout noProjectsView;
    private NavigationView navigationView;
    private Spinner projectsSpinner, statusSpinner, prioritySpinner;

    private ArrayList<ProjectItem> fullProjectList = ProjectManager.getInstance().getProjectList();
    private ProjectAdapter projectAdapter;
    private ArrayList<ProjectItem> filteredProjectList = new ArrayList<>();


    private static final int CREATE_PROJECT_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projects);

        // --- Find all views ---
        drawerLayout = findViewById(R.id.drawer_layout_projects);
        menuButton = findViewById(R.id.menu_button_projects);
        navigationView = findViewById(R.id.navigation_view_projects);
        createProjectButton = findViewById(R.id.create_project_button);
        projectsRecyclerView = findViewById(R.id.projects_recycler_view);
        noProjectsView = findViewById(R.id.no_projects_view);
        projectsSpinner = findViewById(R.id.spinner_projects);
        statusSpinner = findViewById(R.id.spinner_status);
        prioritySpinner = findViewById(R.id.spinner_priority);

        // --- Setup Listeners ---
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

        setupRecyclerView();
        setupSpinners();
        applyFilters();
    }

    private void setupSpinners() {
        // --- Status Spinner ---
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        // --- Priority Spinner ---
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        // --- Projects Spinner (Dynamic) ---
        updateProjectsSpinner();


        // --- Add Listeners to react to filter changes ---
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        projectsSpinner.setOnItemSelectedListener(filterListener);
        statusSpinner.setOnItemSelectedListener(filterListener);
        prioritySpinner.setOnItemSelectedListener(filterListener);
    }

    private void updateProjectsSpinner() {
        List<String> projectNames = new ArrayList<>();
        projectNames.add("All Projects"); // Add the default option first
        for (ProjectItem item : fullProjectList) {
            projectNames.add(item.projectName);
        }
        ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        projectsSpinner.setAdapter(projectsAdapter);
    }

    private void applyFilters() {
        // A null check is good practice here in case the view isn't fully ready
        if (projectsSpinner == null || statusSpinner == null || prioritySpinner == null) {
            return;
        }
        // Get current filter selections
        String selectedProject = projectsSpinner.getSelectedItem().toString();
        String selectedStatus = statusSpinner.getSelectedItem().toString();
        String selectedPriority = prioritySpinner.getSelectedItem().toString();

        // Start with the full list
        ArrayList<ProjectItem> tempList = new ArrayList<>(fullProjectList);

        // Filter by Project Name
        if (!selectedProject.equals("All Projects")) {
            tempList = tempList.stream()
                    .filter(p -> p.projectName.equals(selectedProject))
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        // Filter by Status
        if (!selectedStatus.equals("All Statuses")) {
            tempList = tempList.stream()
                    .filter(p -> p.status.equals(selectedStatus))
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        // Filter by Priority
        if (!selectedPriority.equals("All Priorities")) {
            tempList = tempList.stream()
                    .filter(p -> p.priority.equals(selectedPriority))
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        // Update the adapter's list
        filteredProjectList.clear();
        filteredProjectList.addAll(tempList);
        updateProjectsView();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_PROJECT_REQUEST && resultCode == RESULT_OK) {
            if (data != null) {
                String projectName = data.getStringExtra("NEW_PROJECT_NAME");
                String projectDesc = data.getStringExtra("NEW_PROJECT_DESC");
                String projectStatus = data.getStringExtra("NEW_PROJECT_STATUS");
                String projectPriority = data.getStringExtra("NEW_PROJECT_PRIORITY");


                ProjectManager.getInstance().addProject(
                        new ProjectItem(projectName, projectDesc, R.drawable.ic_launcher_foreground, projectStatus, projectPriority)
                );
                ActivityManager.getInstance().addActivity(
                        new ActivityItem(R.drawable.ic_launcher_foreground, "You created a new project: '" + projectName + "'", "Just now")
                );

                // Refresh the screen
                applyFilters();
                updateProjectsSpinner();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        applyFilters();
        updateProjectsSpinner();
    }

    private void setupRecyclerView() {
        // The ProjectAdapter now needs a context to find the activity to call updateProjectsView()
        projectAdapter = new ProjectAdapter(filteredProjectList);
        projectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        projectsRecyclerView.setAdapter(projectAdapter);
    }

    public void updateProjectsView() {
        if (projectsRecyclerView != null && noProjectsView != null) {
            if (filteredProjectList.isEmpty()) {
                noProjectsView.setVisibility(View.VISIBLE);
                projectsRecyclerView.setVisibility(View.GONE);
            } else {
                noProjectsView.setVisibility(View.GONE);
                projectsRecyclerView.setVisibility(View.VISIBLE);
                projectAdapter.notifyDataSetChanged();
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // --- THIS IS THE FIX ---
        if (id == R.id.nav_dashboard) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        } else if (id == R.id.nav_projects) {
            // Already here, do nothing.
        } else if (id == R.id.nav_bugs_reported) {
            startActivity(new Intent(this, BugsReportedActivity.class));
            finish();
        } else if (id == R.id.nav_join_create_team) { // <-- THIS BLOCK WAS MISSING
            startActivity(new Intent(this, TeamActivity.class));
            finish();
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, MyProfileActivity.class));
            finish();
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, MySettingsActivity.class));
            finish();
        } else if (id == R.id.nav_logout) {
            // Clear all data on logout
            ProjectManager.getInstance().getProjectList().clear();
            ActivityManager.getInstance().getActivityList().clear();
            BugManager.getInstance().getBugList().clear();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
        // --- END OF FIX ---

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



