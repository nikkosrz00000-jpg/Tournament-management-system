package com.tournament.model;

import java.util.ArrayList;
import java.util.List;

/** An esports team with a name, a country and a list of players. */
public class Team implements Comparable<Team> {

    private String name;
    private String country;
    private final List<Player> players = new ArrayList<>();

    public Team(String name, String country) {
        this.name = InputRules.requireText(name, "Team name");
        this.country = InputRules.requireText(country, "Country");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputRules.requireText(name, "Team name");
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = InputRules.requireText(country, "Country");
    }

    /** Returns a copy so outside code cannot change the internal list. */
    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public void addPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }
        players.add(player);
    }

    /** Natural order of teams: alphabetical by name, ignoring case. */
    @Override
    public int compareTo(Team other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return name + " (" + country + ")";
    }
}
