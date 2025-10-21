package com.example.help;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * A repository class that handles all database operations for the 'projects' collection.
 * This class does NOT store any data itself. It only interacts with Firestore.
 * This replaces the need for the old ProjectManager singleton.
 */
public class ProjectRepository {

    private final CollectionReference projectsCollection;

    public ProjectRepository() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        this.projectsCollection = db.collection("projects");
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

    // NEW, UPDATED VERSION
    /**
     * Creates a new project in Firestore.
     * @param projectName The name of the project.
     * @param description The project's description.
     * @param ownerId The UID of the user who created the project.
     * @param status The current status (e.g., "Not Started").
     * @param priority The priority level (e.g., "Medium").
     * @return A Task that resolves with the DocumentReference of the new project.
     */
    public Task<DocumentReference> createProject(String projectName, String description, String ownerId, String status, String priority) {
        Map<String, Object> project = new HashMap<>();
        project.put("projectName", projectName);
        project.put("description", description);
        project.put("ownerId", ownerId);
        project.put("status", status); // Use the provided status
        project.put("priority", priority); // Use the provided priority
        project.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        return projectsCollection.add(project);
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
     * This assumes a 'teamId' field exists in your project documents.
     * @param teamId The ID of the team.
     * @return A Task containing the result of the query.
     */
    public Task<QuerySnapshot> getProjectsForTeam(String teamId) {
        return projectsCollection.whereEqualTo("teamId", teamId).get();
    }
}
