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

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

// --- FIX 1: The 'OnBugDeletedListener' is no longer needed and is removed. ---
public class BugsReportedActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ImageButton menuButton;
    private Button reportBugButton;
    private RecyclerView bugsRecyclerView;
    private LinearLayout noBugsView;
    private NavigationView navigationView;
    private Spinner projectsSpinner, statusSpinner, prioritySpinner;

    // --- FIX 2: Use the new 'Bug' model class and get data from Firestore. ---
    private ArrayList<Bug> bugList = new ArrayList<>();
    private BugAdapter bugAdapter;

    // --- Firebase ---
    private FirebaseFirestore db;

    // Request codes
    private static final int CREATE_BUG_REQUEST = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bugs_reported);

        db = FirebaseFirestore.getInstance();

        findViews();
        setupListeners();
        setupRecyclerView();
        setupSpinners();
    }

    private void findViews() {
        drawerLayout = findViewById(R.id.drawer_layout_bugs);
        menuButton = findViewById(R.id.menu_button_bugs);
        navigationView = findViewById(R.id.navigation_view_bugs);
        reportBugButton = findViewById(R.id.report_bug_button);
        bugsRecyclerView = findViewById(R.id.bugs_recycler_view);
        noBugsView = findViewById(R.id.no_bugs_view);
        projectsSpinner = findViewById(R.id.spinner_bugs_projects);
        statusSpinner = findViewById(R.id.spinner_bugs_status);
        prioritySpinner = findViewById(R.id.spinner_bugs_priority);
    }

    private void setupListeners() {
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

        // Add a listener to re-fetch data when a filter is changed
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fetchBugsFromFirestore();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        projectsSpinner.setOnItemSelectedListener(filterListener);
        statusSpinner.setOnItemSelectedListener(filterListener);
        prioritySpinner.setOnItemSelectedListener(filterListener);
    }

    private void setupRecyclerView() {
        // --- FIX 3: Initialize the adapter with the correct 'Bug' list. ---
        bugAdapter = new BugAdapter(bugList, this);
        bugsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bugsRecyclerView.setAdapter(bugAdapter);
    }

    private void setupSpinners() {
        // Setup static spinners for status and priority
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.filter_priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);

        // Fetch project names from Firestore for the project spinner
        fetchProjectsForSpinner();
    }

    private void fetchProjectsForSpinner() {
        db.collection("projects").orderBy("projectName").get().addOnSuccessListener(queryDocumentSnapshots -> {
            List<String> projectNames = new ArrayList<>();
            projectNames.add("All Projects"); // Add the "All" option first
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                projectNames.add(document.getString("projectName"));
            }
            ArrayAdapter<String> projectsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
            projectsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            projectsSpinner.setAdapter(projectsAdapter);

            // After setting up the spinners, do the initial data fetch
            fetchBugsFromFirestore();
        });
    }

    private void fetchBugsFromFirestore() {
        // Start with a basic query
        Query query = db.collection("bugs");

        // Get filter values
        String selectedProject = projectsSpinner.getSelectedItem().toString();
        String selectedStatus = statusSpinner.getSelectedItem().toString();
        String selectedPriority = prioritySpinner.getSelectedItem().toString();

        // Apply filters to the query
        if (!selectedProject.equals("All Projects")) {
            query = query.whereEqualTo("projectName", selectedProject);
        }
        if (!selectedStatus.equals("All Statuses")) {
            query = query.whereEqualTo("status", selectedStatus);
        }
        if (!selectedPriority.equals("All Priorities")) {
            query = query.whereEqualTo("priority", selectedPriority);
        }

        // Execute the query
        query.orderBy("createdAt", Query.Direction.DESCENDING).get().addOnSuccessListener(queryDocumentSnapshots -> {
            bugList.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Bug bug = document.toObject(Bug.class);
                bug.setId(document.getId()); // IMPORTANT: Set the document ID
                bugList.add(bug);
            }
            updateBugsView();
        }).addOnFailureListener(e -> {
            Toast.makeText(BugsReportedActivity.this, "Failed to load bugs.", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateBugsView() {
        bugAdapter.notifyDataSetChanged();
        if (bugList.isEmpty()) {
            noBugsView.setVisibility(View.VISIBLE);
            bugsRecyclerView.setVisibility(View.GONE);
        } else {
            noBugsView.setVisibility(View.GONE);
            bugsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // If we come back from creating a bug, refresh the list
        if (requestCode == CREATE_BUG_REQUEST && resultCode == RESULT_OK) {
            fetchBugsFromFirestore();
        }
    }

    @Overridepublic
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_projects) {
            // --- THIS IS THE FIX ---
            // Changed to use ProjectsActivity, which exists in your project.
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_join_create_team) {
            Toast.makeText(this, "Team functionality not yet implemented.", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_settings) {
            Toast.makeText(this, "Settings functionality not yet implemented.", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent logoutIntent = new Intent(this, MainActivity.class);
            logoutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish();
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
