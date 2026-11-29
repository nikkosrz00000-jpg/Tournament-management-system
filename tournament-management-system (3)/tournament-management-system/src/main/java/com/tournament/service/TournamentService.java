package com.tournament.service;

import com.tournament.exception.TournamentException;
import com.tournament.model.Match;
import com.tournament.model.Team;
import com.tournament.model.Tournament;
import com.tournament.strategy.SeedingStrategy;
import java.util.ArrayList;
import java.util.List;

/** Creates the bracket, records results and moves winners to the next round. */
public class TournamentService {

    private final TeamService teamService;
    private Tournament tournament; // null until a tournament is created

    public TournamentService(TeamService teamService) {
        this.teamService = teamService;
    }

    public boolean hasTournament() {
        return tournament != null;
    }

    public Tournament getTournament() {
        return tournament;
    }

    /** Used by the file loader to put a saved tournament back. */
    public void restoreTournament(Tournament loaded) {
        this.tournament = loaded;
        teamService.setLocked(true);
    }

    /** Removes the tournament so that teams can be edited and a new one created. */
    public void reset() {
        tournament = null;
        teamService.setLocked(false);
    }

    public Tournament createTournament(String name, SeedingStrategy strategy) throws TournamentException {
        if (tournament != null) {
            throw new TournamentException("A tournament already exists. Reset it first.");
        }
        List<Team> teams = teamService.getTeams();
        if (teams.size() < 2) {
            throw new TournamentException("At least 2 teams are needed to start a tournament.");
        }

        List<Team> seeded = strategy.seed(teams); // Strategy pattern in action

        // The bracket size is the next power of two (2, 4, 8, 16, ...)
        int bracketSize = 2;
        int totalRounds = 1;
        while (bracketSize < seeded.size()) {
            bracketSize *= 2;
            totalRounds++;
        }

        // Empty slots (null) become byes
        Team[] slots = new Team[bracketSize];
        for (int i = 0; i < seeded.size(); i++) {
            slots[i] = seeded.get(i);
        }

        List<Match> matches = new ArrayList<>();
        // Round 1: first seed plays last seed, second plays second-to-last, ...
        for (int i = 0; i < bracketSize / 2; i++) {
            matches.add(new Match(1, i, slots[i], slots[bracketSize - 1 - i]));
        }
        // Later rounds start empty and get filled when winners advance
        int matchesInRound = bracketSize / 2;
        for (int round = 2; round <= totalRounds; round++) {
            matchesInRound = matchesInRound / 2;
            for (int i = 0; i < matchesInRound; i++) {
                matches.add(new Match(round, i, null, null));
            }
        }

        Tournament created = new Tournament(name, strategy.getName(), totalRounds, matches);
        handleByes(created);
        this.tournament = created;
        teamService.setLocked(true);
        return created;
    }

    /** Matches with only one team are finished automatically and the team advances. */
    private void handleByes(Tournament t) {
        for (Match match : t.getMatchesInRound(1)) {
            if (match.getTeamA() == null || match.getTeamB() == null) {
                match.markAsBye();
                advanceWinner(t, match);
            }
        }
    }

    private void advanceWinner(Tournament t, Match match) {
        if (match.getRoundNumber() >= t.getTotalRounds()) {
            return; // the final has no next match
        }
        Match next = t.findMatch(match.getRoundNumber() + 1, match.getMatchIndex() / 2);
        if (match.getMatchIndex() % 2 == 0) {
            next.setTeamA(match.getWinner());
        } else {
            next.setTeamB(match.getWinner());
        }
    }

    public List<Match> getReadyMatches() {
        List<Match> ready = new ArrayList<>();
        if (tournament != null) {
            for (Match match : tournament.getMatches()) {
                if (match.isReady()) {
                    ready.add(match);
                }
            }
        }
        return ready;
    }

    public void recordResult(Match match, Team winner, int scoreA, int scoreB) throws TournamentException {
        if (tournament == null) {
            throw new TournamentException("There is no tournament yet.");
        }
        match.recordResult(winner, scoreA, scoreB); // may throw InvalidMatchResultException
        advanceWinner(tournament, match);
    }

    public boolean isFinished() {
        return tournament != null && tournament.isFinished();
    }

    public Team getChampion() {
        return (tournament == null) ? null : tournament.getChampion();
    }
}
