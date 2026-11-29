package com.tournament.service;

import com.tournament.exception.TournamentException;
import com.tournament.model.Team;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Manages the list of registered teams. */
public class TeamService {

    private final List<Team> teams = new ArrayList<>();
    private boolean locked = false; // true while a tournament exists

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean isLocked() {
        return locked;
    }

    public void addTeam(Team team) throws TournamentException {
        if (locked) {
            throw new TournamentException("Teams cannot be registered while a tournament exists. Reset it first.");
        }
        if (findTeam(team.getName()) != null) {
            throw new TournamentException("A team named '" + team.getName() + "' is already registered.");
        }
        teams.add(team);
    }

    public void removeTeam(String name) throws TournamentException {
        if (locked) {
            throw new TournamentException("Teams cannot be removed while a tournament exists. Reset it first.");
        }
        Team team = findTeam(name);
        if (team == null) {
            throw new TournamentException("No team named '" + name + "' was found.");
        }
        teams.remove(team);
    }

    /** Finds a team by name (ignoring case). Returns null if not found. */
    public Team findTeam(String name) {
        for (Team team : teams) {
            if (team.getName().equalsIgnoreCase(name.trim())) {
                return team;
            }
        }
        return null;
    }

    public List<Team> getTeams() {
        return new ArrayList<>(teams);
    }

    /** Sorted with Comparable (Team.compareTo). */
    public List<Team> getTeamsSortedByName() {
        List<Team> sorted = getTeams();
        sorted.sort(null); // null = natural order
        return sorted;
    }

    /** Sorted with a Comparator: country first, then team name. */
    public List<Team> getTeamsSortedByCountry() {
        List<Team> sorted = getTeams();
        sorted.sort(Comparator.comparing(Team::getCountry, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Team::getName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }
}
