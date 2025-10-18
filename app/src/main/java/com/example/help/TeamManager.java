package com.example.help;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Singleton manager to hold and manage all teams.
 */
public class TeamManager implements Serializable {

    private static TeamManager instance;
    private final ArrayList<TeamItem> teamList;
    private TeamItem currentUserTeam; // Tracks the team the user is part of

    private TeamManager() {
        teamList = new ArrayList<>();
        currentUserTeam = null;
    }

    public static synchronized TeamManager getInstance() {
        if (instance == null) {
            instance = new TeamManager();
        }
        return instance;
    }

    public ArrayList<TeamItem> getTeamList() {
        return teamList;
    }

    public void addTeam(TeamItem team) {
        teamList.add(team);
    }

    // Getter for the user's current team
    public TeamItem getCurrentUserTeam() {
        return currentUserTeam;
    }

    // Setter for the user's current team
    public void setCurrentUserTeam(TeamItem team) {
        this.currentUserTeam = team;
    }

    /**
     * Finds a team by its join code.
     * @param teamCode The code to search for.
     * @return An Optional containing the TeamItem if found, otherwise an empty Optional.
     */
    public Optional<TeamItem> findTeamByCode(String teamCode) {
        return teamList.stream()
                .filter(team -> team.teamCode.equalsIgnoreCase(teamCode))
                .findFirst();
    }

    /**
     * Clears all data for a clean logout.
     */
    public void clearData() {
        teamList.clear();
        currentUserTeam = null;
    }
}
