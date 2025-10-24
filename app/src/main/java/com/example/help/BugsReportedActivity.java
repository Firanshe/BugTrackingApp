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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// FIX 1: Implement the OnBugClickListener interface
public class BugsReportedActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, BugAdapter.OnBugClickListener {

    private static final String TAG = "BugsReportedActivity";

    // --- UI Elements ---
    private DrawerLayout drawerLayout;
    private Spinner projectSpinner, statusSpinner, prioritySpinner;
    private RecyclerView bugsRecyclerView;
    private LinearLayout noBugsView;
    private Button reportBugButton;

    // --- Firebase & Adapters ---
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private BugAdapter bugAdapter;
    private ArrayList<Bug> bugList;
    private ArrayList<String> projectIds;
    private ArrayList<String> projectNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bugs_reported);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        findViews();
        setupNavigation();
        setupRecyclerView();
        setupSpinners();
        setupListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Initial load of bugs
        loadBugs();
    }

    private void findViews() {
        drawerLayout = findViewById(R.id.drawer_layout_bugs);
        projectSpinner = findViewById(R.id.spinner_bugs_projects);
        statusSpinner = findViewById(R.id.spinner_bugs_status);
        prioritySpinner = findViewById(R.id.spinner_bugs_priority);
        bugsRecyclerView = findViewById(R.id.bugs_recycler_view);
        noBugsView = findViewById(R.id.no_bugs_view);
        reportBugButton = findViewById(R.id.report_bug_button);
    }

    private void setupNavigation() {
        NavigationView navigationView = findViewById(R.id.navigation_view_bugs);
        navigationView.setNavigationItemSelectedListener(this);
        ImageButton menuButton = findViewById(R.id.menu_button_bugs);
        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));
    }

    private void setupRecyclerView() {
        bugList = new ArrayList<>();
        // The constructor now correctly receives 'this' as the OnBugClickListener
        bugAdapter = new BugAdapter(bugList, this);
        bugsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bugsRecyclerView.setAdapter(bugAdapter);
    }

    private void setupSpinners() {
        // --- Project Spinner ---
        projectIds = new ArrayList<>();
        projectNames = new ArrayList<>();
        projectNames.add("All Projects"); // Add default option
        ArrayAdapter<String> projectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projectNames);
        projectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        projectSpinner.setAdapter(projectAdapter);

        // Populate projects from Firestore
        db.collection("projects").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                projectNames.add(document.getString("name"));
                projectIds.add(document.getId());
            }
            projectAdapter.notifyDataSetChanged();
        });

        // --- Status Spinner ---
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this, R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);

        // --- Priority Spinner ---
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this, R.array.priority_levels, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(priorityAdapter);
    }

    private void setupListeners() {
        reportBugButton.setOnClickListener(v -> startActivity(new Intent(this, CreateBugActivity.class)));

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadBugs(); // Reload bugs whenever a filter changes
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        projectSpinner.setOnItemSelectedListener(filterListener);
        statusSpinner.setOnItemSelectedListener(filterListener);
        prioritySpinner.setOnItemSelectedListener(filterListener);
    }

    private void loadBugs() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in.", Toast.LENGTH_SHORT).show();
            return;
        }

        Query query = db.collection("bugs").whereEqualTo("reporterId", currentUser.getUid());

        // Apply Filters
        int projectPosition = projectSpinner.getSelectedItemPosition();
        if (projectPosition > 0) { // position 0 is "All Projects"
            String selectedProjectId = projectIds.get(projectPosition - 1);
            query = query.whereEqualTo("projectId", selectedProjectId);
        }

        String selectedStatus = statusSpinner.getSelectedItem().toString();
        if (!selectedStatus.equals("All Status")) {
            query = query.whereEqualTo("status", selectedStatus);
        }

        String selectedPriority = prioritySpinner.getSelectedItem().toString();
        if (!selectedPriority.equals("All Priorities")) {
            query = query.whereEqualTo("priority", selectedPriority);
        }

        query.orderBy("createdAt", Query.Direction.DESCENDING).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                bugList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Bug bug = document.toObject(Bug.class);
                    bug.setId(document.getId());
                    bugList.add(bug);
                }
                bugAdapter.notifyDataSetChanged();

                noBugsView.setVisibility(bugList.isEmpty() ? View.VISIBLE : View.GONE);
                bugsRecyclerView.setVisibility(bugList.isEmpty() ? View.GONE : View.VISIBLE);
            } else {
                Toast.makeText(BugsReportedActivity.this, "Failed to load bugs.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // FIX 2: Implement the method required by the OnBugClickListener interface
    @Override
    public void onBugClick(Bug bug) {
        // This method is called when a user clicks a bug in the list.
        // We will open a details screen and pass the bug's ID.
        // Intent intent = new Intent(this, BugDetailActivity.class);
        // intent.putExtra("BUG_ID", bug.getId());
        // startActivity(intent);
        Toast.makeText(this, "Clicked on: " + bug.getTitle(), Toast.LENGTH_SHORT).show();
    }


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_bugs_reported) {
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }

        if (id == R.id.nav_dashboard) {
            intent = new Intent(this, DashboardActivity.class);
        } else if (id == R.id.nav_profile) {
            intent = new Intent(this, MyProfileActivity.class);
        } else if (id == R.id.nav_projects) {
            intent = new Intent(this, ProjectsActivity.class);
        } else if (id == R.id.nav_join_team) {
            intent = new Intent(this, TeamActivity.class);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, MySettingsActivity.class);
        } else if (id == R.id.nav_logout) {
            mAuth.signOut();
            intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }

        if (intent != null) {
            startActivity(intent);
            finish();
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
