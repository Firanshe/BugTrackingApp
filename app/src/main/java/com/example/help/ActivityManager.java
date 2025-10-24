package com.example.help;

import java.util.Date;

class ActivityItem {

    private String description;
    private int imageResId;
    private Date timestamp;

    /**
     * FIX 1: Add a no-argument constructor.
     * This is REQUIRED for Firestore to automatically convert documents to objects.
     * It also allows you to create an empty item and set fields individually.
     */
    public ActivityItem() {
    }

    /**
     * FIX 2: Keep the constructor with arguments.
     * This is useful for creating a fully-formed object in one line.
     */
    public ActivityItem(String description, int imageResId, Date timestamp) {
        this.description = description;
        this.imageResId = imageResId;
        this.timestamp = timestamp;
    }

    // --- Getters ---

    public String getDescription() {
        return description;
    }

    public int getImageResId() {
        return imageResId;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    // --- Setters ---

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
