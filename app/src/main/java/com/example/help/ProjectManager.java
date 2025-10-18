package com.example.help;

import java.io.Serializable;
import java.util.ArrayList;

// The ProjectItem class definition is NO LONGER HERE.
// It has been moved to its own ProjectItem.java file.

public class ProjectManager implements Serializable {
    private static ProjectManager instance;
    private final ArrayList<ProjectItem> projectList;

    private ProjectManager() {
        projectList = new ArrayList<>();
    }

    public static synchronized ProjectManager getInstance() {
        if (instance == null) {
            instance = new ProjectManager();
        }
        return instance;
    }

    public ArrayList<ProjectItem> getProjectList() {
        return projectList;
    }

    public void addProject(ProjectItem project) {
        projectList.add(project);
    }
}
