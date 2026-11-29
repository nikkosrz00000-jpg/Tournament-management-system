package com.tournament.model;

import java.util.ArrayList;
import java.util.List;

/** A single elimination tournament made of rounds of matches. */
public class Tournament {

    private final String name;
    private final String seedingStrategyName;
    private final int totalRounds;
    private final List<Match> matches;

    public Tournament(String name, String seedingStrategyName, int totalRounds, List<Match> matches) {
        this.name = InputRules.requireText(name, "Tournament name");
        this.seedingStrategyName = seedingStrategyName;
        this.totalRounds = totalRounds;
        this.matches = new ArrayList<>(matches);
    }

    public String getName() {
        return name;
    }

    public String getSeedingStrategyName() {
        return seedingStrategyName;
    }

    public int getTotalRounds() {
        return totalRounds;
    }

    public List<Match> getMatches() {
        return new ArrayList<>(matches);
    }

    public List<Match> getMatchesInRound(int round) {
        List<Match> result = new ArrayList<>();
        for (Match match : matches) {
            if (match.getRoundNumber() == round) {
                result.add(match);
            }
        }
        return result;
    }

    public Match findMatch(int round, int index) {
        for (Match match : matches) {
            if (match.getRoundNumber() == round && match.getMatchIndex() == index) {
                return match;
            }
        }
        return null;
    }

    public Match getFinalMatch() {
        return findMatch(totalRounds, 0);
    }

    public boolean isFinished() {
        Match finalMatch = getFinalMatch();
        return finalMatch != null && finalMatch.isCompleted();
    }

    /** Returns the champion, or null if the final has not been played. */
    public Team getChampion() {
        return isFinished() ? getFinalMatch().getWinner() : null;
    }

    public String getRoundName(int round) {
        int roundsLeft = totalRounds - round;
        if (roundsLeft == 0) {
            return "Final";
        } else if (roundsLeft == 1) {
            return "Semi-final";
        } else if (roundsLeft == 2) {
            return "Quarter-final";
        }
        return "Round " + round;
    }
}
