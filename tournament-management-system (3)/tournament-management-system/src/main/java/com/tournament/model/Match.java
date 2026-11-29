package com.tournament.model;

import com.tournament.exception.InvalidMatchResultException;

/** One match between two teams. A team can be null while it is still unknown. */
public class Match {

    private final int roundNumber;
    private final int matchIndex; // position inside the round, starting at 0
    private Team teamA;
    private Team teamB;
    private Team winner;
    private int scoreA;
    private int scoreB;
    private boolean completed;

    public Match(int roundNumber, int matchIndex, Team teamA, Team teamB) {
        this.roundNumber = roundNumber;
        this.matchIndex = matchIndex;
        this.teamA = teamA;
        this.teamB = teamB;
    }

    /** Full constructor used when loading a saved match. */
    public Match(int roundNumber, int matchIndex, Team teamA, Team teamB,
                 Team winner, int scoreA, int scoreB, boolean completed) {
        this(roundNumber, matchIndex, teamA, teamB);
        this.winner = winner;
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        this.completed = completed;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getMatchIndex() {
        return matchIndex;
    }

    public Team getTeamA() {
        return teamA;
    }

    public void setTeamA(Team teamA) {
        this.teamA = teamA;
    }

    public Team getTeamB() {
        return teamB;
    }

    public void setTeamB(Team teamB) {
        this.teamB = teamB;
    }

    public Team getWinner() {
        return winner;
    }

    public int getScoreA() {
        return scoreA;
    }

    public int getScoreB() {
        return scoreB;
    }

    public boolean isCompleted() {
        return completed;
    }

    /** A bye is a finished match where one team had no opponent. */
    public boolean isBye() {
        return completed && (teamA == null || teamB == null);
    }

    /** A match is ready when both teams are known and it has not been played yet. */
    public boolean isReady() {
        return !completed && teamA != null && teamB != null;
    }

    /** The only team present advances automatically. */
    public void markAsBye() {
        winner = (teamA != null) ? teamA : teamB;
        completed = true;
    }

    /** Validates and stores the result of the match. */
    public void recordResult(Team selectedWinner, int scoreForA, int scoreForB)
            throws InvalidMatchResultException {
        if (completed) {
            throw new InvalidMatchResultException("This match has already been played.");
        }
        if (teamA == null || teamB == null) {
            throw new InvalidMatchResultException("This match is not ready yet: both teams must be known.");
        }
        if (selectedWinner != teamA && selectedWinner != teamB) {
            throw new InvalidMatchResultException("The winner must be one of the two teams in the match.");
        }
        if (scoreForA < 0 || scoreForB < 0) {
            throw new InvalidMatchResultException("Scores cannot be negative.");
        }
        int winnerScore = (selectedWinner == teamA) ? scoreForA : scoreForB;
        int loserScore = (selectedWinner == teamA) ? scoreForB : scoreForA;
        if (winnerScore <= loserScore) {
            throw new InvalidMatchResultException("The winner's score must be higher than the loser's score.");
        }
        this.scoreA = scoreForA;
        this.scoreB = scoreForB;
        this.winner = selectedWinner;
        this.completed = true;
    }

    private String nameOf(Team team) {
        return (team == null) ? "TBD" : team.getName();
    }

    /** One-line text used by the bracket display. */
    public String getSummary() {
        if (isBye()) {
            return nameOf(winner) + " - BYE (advances automatically)";
        }
        if (completed) {
            return nameOf(teamA) + " " + scoreA + " - " + scoreB + " " + nameOf(teamB)
                    + "  | Winner: " + nameOf(winner);
        }
        return nameOf(teamA) + " vs " + nameOf(teamB);
    }

    @Override
    public String toString() {
        return "Round " + roundNumber + ", Match " + (matchIndex + 1) + ": " + getSummary();
    }
}
