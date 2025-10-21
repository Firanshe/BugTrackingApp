package com.example.help;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;// This is the data model for a single Project document in Firestore.
public class Project {

    // These field names MUST match the keys in your Firestore documents.
    private String id; // This will store the Firestore document ID. It is not part of the database document itself.
    private String projectName;
    private String description;
    private String status;
    private String priority;
    private String ownerId;

    @ServerTimestamp // This annotation tells Firestore to automatically handle the timestamp.
    private Date createdAt;

    // A public no-argument constructor is REQUIRED for Firestore's automatic data mapping.
    public Project() {
    }

    // --- Getters and Setters for every field ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
