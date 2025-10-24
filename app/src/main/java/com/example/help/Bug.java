package com.example.help;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Bug {

    @Exclude
    private String id;

    private String title;
    private String description;
    private String projectName;
    private String status;
    private String reporter; // This field is not used in your constructor, which is fine
    private Date createdAt;
    // You are missing the 'priority' field which you are trying to use. Let's add it.
    private String priority;


    // --- CONSTRUCTORS ---

    // FIX 1: A true, empty constructor for Firebase. This is essential.
    public Bug() {
        // Public no-argument constructor is required by Firestore.
    }

    // FIX 2: A full constructor that INITIALIZES the class fields.
    // The arguments here now match what you use in ProjectDetailsActivity.
    public Bug(String title, String description, String priority, String projectName, String status) {
        this.title = title;
        this.description = description;
        this.priority = priority; // Don't forget to assign priority
        this.projectName = projectName;
        this.status = status;
    }


    // --- GETTERS AND SETTERS ---
    // (Your existing getters and setters are mostly fine, just adding one for priority)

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReporter() {
        return reporter;
    }

    public void setReporter(String reporter) {
        this.reporter = reporter;
    }

    @ServerTimestamp
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // Add getter and setter for the priority field
    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
