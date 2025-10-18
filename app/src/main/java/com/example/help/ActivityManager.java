package com.example.help;

import java.io.Serializable;
import java.util.ArrayList;

// ActivityItem class (already correctly Serializable)
class ActivityItem implements Serializable {
    int imageResId;
    String description;
    String timestamp;

    public ActivityItem(int imageResId, String description, String timestamp) {
        this.imageResId = imageResId;
        this.description = description;
        this.timestamp = timestamp;
    }

    // GETTER METHODS:
    public int getImageResId() {
        return imageResId;
    }

    public String getDescription() {
        return description;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // SETTER METHODS (optional, but useful):
    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}

// --- THIS IS THE FIX: Make the manager class Serializable ---
public class ActivityManager implements Serializable {
    private static ActivityManager instance;
    private final ArrayList<ActivityItem> activityList;

    private ActivityManager() {
        activityList = new ArrayList<>();
    }

    public static synchronized ActivityManager getInstance() {
        if (instance == null) {
            instance = new ActivityManager();
        }
        return instance;
    }

    public ArrayList<ActivityItem> getActivityList() {
        return activityList;
    }

    public void addActivity(ActivityItem activity) {
        activityList.add(0, activity);
    }
}