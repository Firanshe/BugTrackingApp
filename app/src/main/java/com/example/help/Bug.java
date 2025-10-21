package com.example.help;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;// This is the data model for a single Bug document in Firestore.
public class Bug {

    // These field names MUST match the keys you use when creating a bug in Firestore.
    private String id; // This will store the Firestore document ID
    private String title;
    private String description;
    private String projectName;
    private String projectId; // Important for querying
    private String priority;
    private String severity;
    private String status;
    private String reporterId;
    private String reporterName;
    @ServerTimestamp // This annotation tells Firestore to handle the timestamp automatically
    private Date createdAt;

    // A public no-argument constructor is REQUIRED for Firestore's automatic data mapping.
    public Bug() {
    }

    // --- Getters and Setters for every field ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReporterId() {
        return reporterId;
    }

    public void setReporterId(String reporterId) {
        this.reporterId = reporterId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
