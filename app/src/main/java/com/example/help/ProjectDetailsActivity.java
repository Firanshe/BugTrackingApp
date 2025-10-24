package com.example.help;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List; // Use List to match the adapter

// FIX: Implement the nested interface BugAdapter.OnBugClickListener
public class ProjectDetailsActivity extends AppCompatActivity implements BugAdapter.OnBugClickListener {

    private static final String TAG = "ProjectDetailsActivity";

    // Member variables for the views and adapter
    private RecyclerView bugsRecyclerView;
    private BugAdapter bugAdapter;
    private List<Bug> associatedBugs = new ArrayList<>(); // Use List<Bug> to match adapter's constructor

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_details);

        // Initialize the RecyclerView from your layout
        // This ID must match the one in your activity_project_details.xml
        bugsRecyclerView = findViewById(R.id.associated_bugs_recycler_view);

        // Load data and set up the RecyclerView
        loadBugsData(); // Placeholder for loading your bug data
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        // The 'this' keyword is now a valid OnBugClickListener
        bugAdapter = new BugAdapter(associatedBugs, this);
        bugsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bugsRecyclerView.setAdapter(bugAdapter);
    }

    // This is where you would fetch your bug data, e.g., from Firestore
    private void loadBugsData() {
        // Placeholder: Add some sample data to see the list work
        // In a real app, you would fetch this from a database or API
        associatedBugs.add(new Bug("UI Glitch on Login", "The login button is misaligned on small screens.", "High", "Mobile App Refactor", "Open"));
        associatedBugs.add(new Bug("Crash on Profile Save", "App crashes when user tries to save profile.", "Critical", "Mobile App Refactor", "In Progress"));
    }

    // FIX: This method is required by the OnBugClickListener interface
    @Override
    public void onBugClick(Bug bug) {
        // This method will be called when a user clicks on a bug in the list
        Log.d(TAG, "Clicked on bug: " + bug.getTitle());
        Toast.makeText(this, "Clicked on: " + bug.getTitle(), Toast.LENGTH_SHORT).show();

        // You can add navigation to a BugDetailsActivity here
        // Intent intent = new Intent(this, BugDetailsActivity.class);
        // intent.putExtra("BUG_ID", bug.getId());
        // startActivity(intent);
    }

    // You will need a basic Bug class for this to compile
    // If you don't have one, create a Bug.java file and add the class definition.
}
