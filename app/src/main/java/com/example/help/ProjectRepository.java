package com.example.help;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.HashMap;
import java.util.Map;

/**
 * A repository class that handles all database operations for the 'projects' collection.
 * This class abstracts the data source from the rest of the app.
 */
public class ProjectRepository {

    // This variable holds the reference to your "projects" collection in Firestore.
    private final CollectionReference projectsCollection;

    public ProjectRepository() {
        // --- FIX 1: Connect to your custom-named database ---
        // Your old code was connecting to the default database. This line connects to the correct one.
        FirebaseFirestore db = FirebaseFirestore.getInstance("bugtracking-db");
        this.projectsCollection = db.collection("projects");
    }

    /**
     * Creates a new project in Firestore. This method is called by CreateProjectActivity.
     *
     * @param projectName  The name of the project.
     * @param description  The project's description.
     * @param createdByUid The UID of the user who created the project.
     * @param status       The current status (e.g., "Active").
     * @param priority     The priority level (e.g., "Medium").
     * @return A Task that resolves with the DocumentReference of the new project.
     */
    public Task<DocumentReference> createProject(String projectName, String description, String createdByUid, String status, String priority) {
        Map<String, Object> projectData = new HashMap<>();

        // --- FIX 2: Using consistent field names from our database plan ---
        projectData.put("projectName", projectName);
        projectData.put("projectDescription", description); // Aligned field name
        projectData.put("status", status);
        projectData.put("priority", priority);
        projectData.put("createdBy", createdByUid); // Changed from 'ownerId' for consistency
        projectData.put("createdAt", FieldValue.serverTimestamp());
        projectData.put("bugCount", 0); // Initialize bug count to zero for new projects

        return projectsCollection.add(projectData);
    }

    /**
     * Fetches a single project by its unique ID.
     * @param projectId The ID of the project document in Firestore.
     * @return A Task that will complete with the DocumentSnapshot.
     */
    public Task<com.google.firebase.firestore.DocumentSnapshot> getProjectById(String projectId) {
        return projectsCollection.document(projectId).get();
    }

    /**
     * Fetches all projects, ordered by creation date.
     * @return A Task containing the result of the query.
     */
    public Task<QuerySnapshot> getAllProjects() {
        return projectsCollection.orderBy("createdAt", Query.Direction.DESCENDING).get();
    }

    /**
     * Deletes a project from Firestore.
     * @param projectId The ID of the project to delete.
     * @return A Task that completes when the deletion is finished.
     */
    public Task<Void> deleteProject(String projectId) {
        return projectsCollection.document(projectId).delete();
    }

    /**
     * Updates specific fields of a project document.
     * @param projectId The ID of the project to update.
     * @param updates A Map containing the fields and new values to update.
     * @return A Task that completes when the update is finished.
     */
    public Task<Void> updateProject(String projectId, Map<String, Object> updates) {
        return projectsCollection.document(projectId).update(updates);
    }

    /**
     * Fetches projects assigned to a specific team.
     * This assumes a 'teamAccessIds' array field exists in your project documents.
     * @param teamId The ID of the team.
     * @return A Task containing the result of the query.
     */
    public Task<QuerySnapshot> getProjectsForTeam(String teamId) {
        // This query looks for a teamId within an array field named "teamAccessIds".
        return projectsCollection.whereArrayContains("teamAccessIds", teamId).get();
    }
}
