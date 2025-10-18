package com.example.help;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Represents a single team in the application.
 */
public class TeamItem implements Serializable {
    String teamName;
    String teamCode; // A simple, unique code to join the team
    ArrayList<String> members; // A list of member names

    public TeamItem(String teamName) {
        this.teamName = teamName;
        // In a real app, this code would be more robustly generated and checked for uniqueness.
        this.teamCode = "CODE-" + (int)(Math.random() * 9000 + 1000);
        this.members = new ArrayList<>();
        // The creator is the first member. We'll assume a placeholder name for now.
        this.members.add("Current User");
    }
}
