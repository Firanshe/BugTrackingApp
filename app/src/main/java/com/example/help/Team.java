package com.example.help;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.List;
import java.util.Date;

/**
 * Unified model class for a Team. This class is used for Firestore serialization.
 */
public class Team {

    // --- Fields that will be stored in Firestore ---
    private String teamId; // The document ID, which we will set manually after fetching
    private String teamName;
    private String createdBy; // UID of the user who created the team
    private String joinCode; // The sharable code to join the team
    private List<String> memberUids; // A list of UIDs for all members
    private @ServerTimestamp Date createdAt; // Firestore will automatically set this

    // --- Required no-argument constructor for Firestore ---
    public Team() {}

    // --- Getters and Setters for all fields ---

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public void setJoinCode(String joinCode) {
        this.joinCode = joinCode;
    }

    public List<String> getMemberUids() {
        return memberUids;
    }

    public void setMemberUids(List<String> memberUids) {
        this.memberUids = memberUids;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
