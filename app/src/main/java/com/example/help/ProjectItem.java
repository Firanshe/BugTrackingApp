package com.example.help;

import java.io.Serializable;

// Make the class PUBLIC so it can be seen by other classes like ProjectAdapter and ProjectsActivity
public class ProjectItem implements Serializable {
    String projectName;
    String projectDescription;
    int creatorImageResId;
    String status;
    String priority;

    public ProjectItem(String projectName, String projectDescription, int creatorImageResId, String status, String priority) {
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.creatorImageResId = creatorImageResId;
        this.status = status;
        this.priority = priority;
    }
}
