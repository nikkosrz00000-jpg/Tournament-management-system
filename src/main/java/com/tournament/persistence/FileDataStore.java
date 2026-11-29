package com.tournament.persistence;

import com.tournament.exception.TournamentException;
import com.tournament.model.Match;
import com.tournament.model.Player;
import com.tournament.model.StarterPlayer;
import com.tournament.model.SubstitutePlayer;
import com.tournament.model.Team;
import com.tournament.model.Tournament;
import com.tournament.service.TeamService;
import com.tournament.service.TournamentService;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads all data in a simple text file. One record per line:
 *   TEAM|name|country
 *   PLAYER|role|name|nickname            (belongs to the TEAM above it)
 *   TOURNAMENT|name|strategy|totalRounds
 *   MATCH|round|index|teamA|teamB|winner|scoreA|scoreB|completed   (empty = no team)
 */
public class FileDataStore {

    private final Path path;

    public FileDataStore(String filePath) {
        this.path = Paths.get(filePath);
    }

    public String getFilePath() {
        return path.toString();
    }

    public void save(TeamService teamService, TournamentService tournamentService) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (Team team : teamService.getTeams()) {
                writeLine(writer, "TEAM|" + team.getName() + "|" + team.getCountry());
                for (Player player : team.getPlayers()) {
                    writeLine(writer, "PLAYER|" + player.getRole() + "|"
                            + player.getName() + "|" + player.getNickname());
                }
            }
            if (tournamentService.hasTournament()) {
                Tournament t = tournamentService.getTournament();
                writeLine(writer, "TOURNAMENT|" + t.getName() + "|"
                        + t.getSeedingStrategyName() + "|" + t.getTotalRounds());
                for (Match m : t.getMatches()) {
                    writeLine(writer, "MATCH|" + m.getRoundNumber() + "|" + m.getMatchIndex() + "|"
                            + nameOrEmpty(m.getTeamA()) + "|" + nameOrEmpty(m.getTeamB()) + "|"
                            + nameOrEmpty(m.getWinner()) + "|" + m.getScoreA() + "|" + m.getScoreB()
                            + "|" + m.isCompleted());
                }
            }
        }
    }

    /**
     * Loads the file into the given services.
     * @return false if there is no file yet, true if data was loaded
     */
    public boolean load(TeamService teamService, TournamentService tournamentService) throws IOException {
        if (!Files.exists(path)) {
            return false;
        }
        Team currentTeam = null;
        String tournamentName = null;
        String strategyName = null;
        int totalRounds = 0;
        List<Match> matches = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                switch (p[0]) {
                    case "TEAM":
                        currentTeam = new Team(p[1], p[2]);
                        teamService.addTeam(currentTeam);
                        break;
                    case "PLAYER":
                        if (currentTeam == null) {
                            throw new IOException("PLAYER line found before any TEAM line.");
                        }
                        currentTeam.addPlayer(createPlayer(p[1], p[2], p[3]));
                        break;
                    case "TOURNAMENT":
                        tournamentName = p[1];
                        strategyName = p[2];
                        totalRounds = Integer.parseInt(p[3]);
                        break;
                    case "MATCH":
                        matches.add(readMatch(p, teamService));
                        break;
                    default:
                        throw new IOException("Unknown record type: " + p[0]);
                }
            }
        } catch (TournamentException | IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            // IllegalArgumentException also covers NumberFormatException
            throw new IOException("The save file is damaged: " + e.getMessage(), e);
        }

        if (tournamentName != null) {
            tournamentService.restoreTournament(
                    new Tournament(tournamentName, strategyName, totalRounds, matches));
        }
        return true;
    }

    private Player createPlayer(String role, String name, String nickname) {
        if (role.equals("SUBSTITUTE")) {
            return new SubstitutePlayer(name, nickname);
        }
        return new StarterPlayer(name, nickname);
    }

    private Match readMatch(String[] p, TeamService teamService) throws IOException {
        Team teamA = findOptionalTeam(p[3], teamService);
        Team teamB = findOptionalTeam(p[4], teamService);
        Team winner = findOptionalTeam(p[5], teamService);
        return new Match(Integer.parseInt(p[1]), Integer.parseInt(p[2]), teamA, teamB, winner,
                Integer.parseInt(p[6]), Integer.parseInt(p[7]), Boolean.parseBoolean(p[8]));
    }

    private Team findOptionalTeam(String name, TeamService teamService) throws IOException {
        if (name.isEmpty()) {
            return null;
        }
        Team team = teamService.findTeam(name);
        if (team == null) {
            throw new IOException("Unknown team in match: " + name);
        }
        return team;
    }

    private String nameOrEmpty(Team team) {
        return (team == null) ? "" : team.getName();
    }

    private void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }
}
