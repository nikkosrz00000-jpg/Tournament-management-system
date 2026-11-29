package com.tournament.ui;

import com.tournament.model.Match;
import com.tournament.model.Team;
import com.tournament.model.Tournament;

/** Prints the tournament bracket round by round. */
public class BracketPrinter {

    public void print(Tournament tournament) {
        System.out.println();
        System.out.println("=== " + tournament.getName() + " (Seeding: "
                + tournament.getSeedingStrategyName() + ") ===");
        for (int round = 1; round <= tournament.getTotalRounds(); round++) {
            System.out.println();
            System.out.println("--- " + tournament.getRoundName(round) + " ---");
            for (Match match : tournament.getMatchesInRound(round)) {
                System.out.println("  Match " + (match.getMatchIndex() + 1) + ": " + match.getSummary());
            }
        }
        Team champion = tournament.getChampion();
        System.out.println();
        if (champion != null) {
            System.out.println("CHAMPION: " + champion.getName());
        } else {
            System.out.println("Champion: not decided yet");
        }
    }
}
