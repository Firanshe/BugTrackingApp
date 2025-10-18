package com.example.help;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

// BugItem class (already correctly Serializable)
class BugItem implements Serializable {
    String bugName;
    String bugDescription;
    int creatorImageResId;
    String status; // This is the field we need to access
    String priority;
    String projectName;
    String severity;
    ArrayList<String> stepsToReproduce;
    String expectedBehaviour;
    String actualBehaviour;
    String deviceInfo;
    String crashLogs;
    ArrayList<String> screenshotUris;
    ArrayList<Comment> comments;

    // --- FIX 1: The constructor now takes one less 'status' argument and defaults it to "Open" ---
    public BugItem(String bugName, String bugDescription, int creatorImageResId, /* String status, */ String priority,
                   String projectName, String severity, ArrayList<String> stepsToReproduce, String expectedBehaviour, String actualBehaviour,
                   String deviceInfo, String crashLogs, ArrayList<String> screenshotUris) {
        this.bugName = bugName;
        this.bugDescription = bugDescription;
        this.creatorImageResId = creatorImageResId;
        this.status = "Open"; // Default status for any new bug
        this.priority = priority;
        this.projectName = projectName;
        this.severity = severity;
        this.stepsToReproduce = stepsToReproduce;
        this.expectedBehaviour = expectedBehaviour;
        this.actualBehaviour = actualBehaviour;
        this.deviceInfo = deviceInfo;
        this.crashLogs = crashLogs;
        this.screenshotUris = screenshotUris;
        this.comments = new ArrayList<>(); // Initialize comments list
    }

    // --- FIX 2: Added the missing getter and setter methods for the 'status' field ---
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // You can also add other getters if needed, for example:
    public String getBugName() {
        return bugName;
    }
}


// --- THIS IS THE FIX: Make the manager class Serializable ---
public class BugManager implements Serializable {
    private static BugManager instance;
    private final ArrayList<BugItem> bugList;

    private BugManager() {
        bugList = new ArrayList<>();
    }

    public static synchronized BugManager getInstance() {
        if (instance == null) {
            instance = new BugManager();
        }
        return instance;
    }

    public ArrayList<BugItem> getBugList() {
        return bugList;
    }

    public void addBug(BugItem bug) {
        bugList.add(bug);
    }
}

