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

public class BugsReportedActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, BugAdapter.OnBugDeletedListener {

    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private Button reportBugButton;
    private RecyclerView bugsRecyclerView;
    private LinearLayout noBugsView;
    private NavigationView navigationView;
    private Spinner projectsSpinner, statusSpinner, prioritySpinner;

    private ArrayList<BugItem> fullBugList = BugManager.getInstance().getBugList();
    private BugAdapter bugAdapter;
    private ArrayList<BugItem> filteredBugList = new ArrayList<>();

    // Request codes
    private static final int CREATE_BUG_REQUEST = 2;
    private static final int VIEW_BUG_DETAILS_REQUEST = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bugs_reported);

        // --- Find all views ---
        drawerLayout = findViewById(R.id.drawer_layout_bugs);
        menuButton = findViewById(R.id.menu_button_bugs);
        navigationView = findViewById(R.id.navigation_view_bugs);
        reportBugButton = findViewById(R.id.report_bug_button);
        bugsRecyclerView = findViewById(R.id.bugs_recycler_view);
        noBugsView = findViewById(R.id.no_bugs_view);
        projectsSpinner = findViewById(R.id.spinner_bugs_projects);
        statusSpinner = findViewById(R.id.spinner_bugs_status);
        prioritySpinner = findViewById(R.id.spinner_bugs_priority);

        // --- Setup Listeners ---
        navigationView.setNavigationItemSelectedListener(this);
        menuButton.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            }
        });

        reportBugButton.setOnClickListener(v -> {
            Intent intent = new Intent(BugsReportedActivity.this, CreateBugActivity.class);
            startActivityForResult(intent, CREATE_BUG_REQUEST);
        });

        setupRecyclerView();
        setupSpinners();
        applyFilters();
    }

    @Override
    public void onBugDeleted() {
        // When a bug is deleted in the adapter, it calls this method.
        // We just need to re-apply the filters to refresh the view.
        applyFilters();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CREATE_BUG_REQUEST && resultCode == RESULT_OK && data != null) {
            int bugIndex = data.getIntExtra("BUG_INDEX", -1);
            String bugTitle = data.getStringExtra("NEW_BUG_TITLE");
            String bugProject = data.getStringExtra("NEW_BUG_PROJECT");
            String bugPriority = data.getStringExtra("NEW_BUG_PRIORITY");
            String bugSeverity = data.getStringExtra("NEW_BUG_SEVERITY");
            String bugDesc = data.getStringExtra("NEW_BUG_DESC");
            ArrayList<String> bugSteps = data.getStringArrayListExtra("NEW_BUG_STEPS");
            String bugExpected = data.getStringExtra("NEW_BUG_EXPECTED");
            String bugActual = data.getStringExtra("NEW_BUG_ACTUAL");
            String bugDevice = data.getStringExtra("NEW_BUG_DEVICE");
            String bugLogs = data.getStringExtra("NEW_BUG_LOGS");
            ArrayList<String> bugScreenshots = data.getStringArrayListExtra("NEW_BUG_SCREENSHOTS");

            if (bugIndex != -1) {
                BugItem bugToUpdate = BugManager.getInstance().getBugList().get(bugIndex);
                bugToUpdate.bugName = bugTitle;
                bugToUpdate.bugDescription = bugDesc;
                bugToUpdate.projectName = bugProject;
                bugToUpdate.priority = bugPriority;
                bugToUpdate.severity = bugSeverity;
                bugToUpdate.stepsToReproduce = bugSteps;
                bugToUpdate.expectedBehaviour = bugExpected;
                bugToUpdate.actualBehaviour = bugActual;
                bugToUpdate.deviceInfo = bugDevice;
                bugToUpdate.crashLogs = bugLogs;
                bugToUpdate.screenshotUris = bugScreenshots;
            } else {
                BugManager.getInstance().addBug(
                        new BugItem(bugTitle, bugDesc, R.drawable.ic_launcher_foreground,
                                /* "In Progress", */ bugPriority, bugProject, bugSeverity, bugSteps,
                                bugExpected, bugActual, bugDevice, bugLogs, bugScreenshots)
                );

                ActivityManager.getInstance().addActivity(
                        new ActivityItem(R.drawable.ic_launcher_foreground, "You reported a new bug: '" + bugTitle + "'", "Just now")
                );
            }
            applyFilters();
            updateProjectsSpinner();
        } else if (requestCode == VIEW_BUG_DETAILS_REQUEST && resultCode == BugDetailsActivity.RESULT_DATA_CHANGED) {
            applyFilters();
        }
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

        updateProjectsSpinner();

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
        projectNames.add("All Projects");
        for (ProjectItem item : ProjectManager.getInstance().getProjectList()) {
            projectNames.add(item.projectName);
        }
        ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        projectsSpinner.setAdapter(projectsAdapter);
    }

    public void applyFilters() {
        if (projectsSpinner == null || statusSpinner == null || prioritySpinner == null) return;

        String selectedProject = projectsSpinner.getSelectedItem().toString();
        String selectedStatus = statusSpinner.getSelectedItem().toString();
        String selectedPriority = prioritySpinner.getSelectedItem().toString();

        ArrayList<BugItem> tempList = new ArrayList<>(fullBugList);

        if (!selectedProject.equals("All Projects")) {
            tempList = tempList.stream()
                    .filter(b -> b.projectName.equals(selectedProject))
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        if (!selectedStatus.equals("All Statuses")) {
            tempList = tempList.stream()
                    .filter(b -> b.status.equals(selectedStatus))
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        if (!selectedPriority.equals("All Priorities")) {
            tempList = tempList.stream()
                    .filter(b -> b.priority.equals(selectedPriority))
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        filteredBugList.clear();
        filteredBugList.addAll(tempList);

        updateBugsView();
    }

    @Override
    public void onResume() {
        super.onResume();
        applyFilters();
        updateProjectsSpinner();
    }

    private void setupRecyclerView() {
        bugAdapter = new BugAdapter(filteredBugList, this);
        bugsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bugsRecyclerView.setAdapter(bugAdapter);
    }

    private void updateBugsView() {
        if (bugsRecyclerView != null && noBugsView != null) {
            if (filteredBugList.isEmpty()) {
                noBugsView.setVisibility(View.VISIBLE);
                bugsRecyclerView.setVisibility(View.GONE);
            } else {
                noBugsView.setVisibility(View.GONE);
                bugsRecyclerView.setVisibility(View.VISIBLE);
                bugAdapter.notifyDataSetChanged();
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
            startActivity(new Intent(this, ProjectsActivity.class));
            finish();
        } else if (id == R.id.nav_bugs_reported) {
            // Already here, do nothing.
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
