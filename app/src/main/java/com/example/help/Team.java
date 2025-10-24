// Team.java - CORRECTED
package com.example.help;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Map; // Use Map instead of List
import java.util.Date;

public class Team {

    private String teamId;private String teamName;
    private String managerId; // Clearer than 'createdBy'
    private String joinCode;

    // --- FIX: Change from List<String> to a Map<String, String> ---
    // This allows storing roles, like "Manager" or "Member".
    // Key: User UID, Value: Role (e.g., "Manager")
    private Map<String, String> members;

    private @ServerTimestamp Date createdAt;

    public Team() {}

    // --- Getters and Setters for all fields ---

    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public String getManagerId() { return managerId; }
    public void setManagerId(String managerId) { this.managerId = managerId; }

    public String getJoinCode() { return joinCode; }
    public void setJoinCode(String joinCode) { this.joinCode = joinCode; }

    // --- FIX: Update getter and setter for the members map ---
    public Map<String, String> getMembers() { return members; }
    public void setMembers(Map<String, String> members) { this.members = members; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
