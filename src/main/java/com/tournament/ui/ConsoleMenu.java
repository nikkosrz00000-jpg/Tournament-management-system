package com.tournament.ui;

import com.tournament.exception.TournamentException;
import com.tournament.model.Match;
import com.tournament.model.Player;
import com.tournament.model.StarterPlayer;
import com.tournament.model.SubstitutePlayer;
import com.tournament.model.Team;
import com.tournament.persistence.FileDataStore;
import com.tournament.service.TeamService;
import com.tournament.service.TournamentService;
import com.tournament.strategy.AlphabeticalSeedingStrategy;
import com.tournament.strategy.RandomSeedingStrategy;
import com.tournament.strategy.SeedingStrategy;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** The console user interface: shows the menu and calls the services. */
public class ConsoleMenu {

    private final Scanner scanner;
    private final TeamService teamService;
    private final TournamentService tournamentService;
    private final FileDataStore dataStore;
    private final BracketPrinter bracketPrinter = new BracketPrinter();

    public ConsoleMenu(Scanner scanner, TeamService teamService,
                       TournamentService tournamentService, FileDataStore dataStore) {
        this.scanner = scanner;
        this.teamService = teamService;
        this.tournamentService = tournamentService;
        this.dataStore = dataStore;
    }

    public void run() {
        System.out.println("=== Tournament Management System (Single Elimination) ===");
        loadData();
        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Choose an option: ");
                switch (choice) {
                    case 1: registerTeam(); break;
                    case 2: removeTeam(); break;
                    case 3: displayTeams(); break;
                    case 4: createTournament(); break;
                    case 5: displayBracket(); break;
                    case 6: enterMatchResult(); break;
                    case 7: showChampion(); break;
                    case 8: saveData(); break;
                    case 9: resetTournament(); break;
                    case 0: running = false; break;
                    default: System.out.println("Invalid option, please try again.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
        saveData();
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("----------- MENU -----------");
        System.out.println("1. Register a team");
        System.out.println("2. Remove a team");
        System.out.println("3. Display all teams");
        System.out.println("4. Create tournament");
        System.out.println("5. Display bracket");
        System.out.println("6. Enter match result");
        System.out.println("7. Show champion");
        System.out.println("8. Save data");
        System.out.println("9. Reset tournament");
        System.out.println("0. Save and exit");
    }

    // ---------- menu actions ----------

    private void registerTeam() {
        try {
            String name = readText("Team name: ");
            String country = readText("Country: ");
            Team team = new Team(name, country);

            System.out.println("Add players (leave the player name empty to finish).");
            while (true) {
                String playerName = readLine("  Player name: ");
                if (playerName.isEmpty()) {
                    break;
                }
                String nickname = readText("  Nickname: ");
                String type = readLine("  Role - (S)tarter or (B)ench substitute [S]: ");
                Player player = type.equalsIgnoreCase("B")
                        ? new SubstitutePlayer(playerName, nickname)
                        : new StarterPlayer(playerName, nickname);
                team.addPlayer(player);
            }
            teamService.addTeam(team);
            System.out.println("Team registered: " + team);
        } catch (TournamentException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void removeTeam() {
        String name = readLine("Name of the team to remove: ");
        try {
            teamService.removeTeam(name);
            System.out.println("Team removed.");
        } catch (TournamentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void displayTeams() {
        List<Team> teams;
        System.out.println("1. Sort by name   2. Sort by country");
        int sortChoice = readInt("Choose sorting: ");
        if (sortChoice == 2) {
            teams = teamService.getTeamsSortedByCountry();
        } else {
            teams = teamService.getTeamsSortedByName();
        }
        if (teams.isEmpty()) {
            System.out.println("No teams registered yet.");
            return;
        }
        System.out.println();
        for (Team team : teams) {
            System.out.println("* " + team);
            for (Player player : team.getPlayers()) {
                System.out.println("    - " + player.describe());
            }
        }
    }

    private void createTournament() {
        System.out.println("Seeding strategy:");
        System.out.println("1. Random");
        System.out.println("2. Alphabetical");
        int choice = readInt("Choose seeding: ");
        SeedingStrategy strategy;
        if (choice == 1) {
            strategy = new RandomSeedingStrategy();
        } else if (choice == 2) {
            strategy = new AlphabeticalSeedingStrategy();
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        try {
            String name = readText("Tournament name: ");
            tournamentService.createTournament(name, strategy);
            System.out.println("Tournament created!");
            bracketPrinter.print(tournamentService.getTournament());
        } catch (TournamentException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void displayBracket() {
        if (!tournamentService.hasTournament()) {
            System.out.println("No tournament has been created yet.");
            return;
        }
        bracketPrinter.print(tournamentService.getTournament());
    }

    private void enterMatchResult() {
        if (!tournamentService.hasTournament()) {
            System.out.println("No tournament has been created yet.");
            return;
        }
        List<Match> readyMatches = tournamentService.getReadyMatches();
        if (readyMatches.isEmpty()) {
            System.out.println("There are no matches waiting for a result.");
            return;
        }
        System.out.println("Matches ready to be played:");
        for (int i = 0; i < readyMatches.size(); i++) {
            Match m = readyMatches.get(i);
            System.out.println((i + 1) + ". " + tournamentService.getTournament().getRoundName(m.getRoundNumber())
                    + " - " + m.getSummary());
        }
        int number = readInt("Choose a match number: ");
        if (number < 1 || number > readyMatches.size()) {
            System.out.println("Invalid match number.");
            return;
        }
        Match match = readyMatches.get(number - 1);

        System.out.println("1. " + match.getTeamA().getName());
        System.out.println("2. " + match.getTeamB().getName());
        int winnerChoice = readInt("Who won? (1 or 2): ");
        if (winnerChoice != 1 && winnerChoice != 2) {
            System.out.println("Invalid choice.");
            return;
        }
        Team winner = (winnerChoice == 1) ? match.getTeamA() : match.getTeamB();
        int scoreA = readInt("Score of " + match.getTeamA().getName() + ": ");
        int scoreB = readInt("Score of " + match.getTeamB().getName() + ": ");

        try {
            tournamentService.recordResult(match, winner, scoreA, scoreB);
            System.out.println("Result saved. " + winner.getName() + " advances!");
            if (tournamentService.isFinished()) {
                System.out.println("The tournament is finished!");
            }
        } catch (TournamentException e) {
            System.out.println("Invalid result: " + e.getMessage());
        }
    }

    private void showChampion() {
        if (tournamentService.isFinished()) {
            System.out.println("The champion is: " + tournamentService.getChampion().getName());
        } else {
            System.out.println("There is no champion yet.");
        }
    }

    private void resetTournament() {
        if (!tournamentService.hasTournament()) {
            System.out.println("There is no tournament to reset.");
            return;
        }
        String answer = readLine("This deletes the bracket and results (teams are kept). Continue? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            tournamentService.reset();
            System.out.println("Tournament reset.");
        }
    }

    // ---------- file handling ----------

    private void loadData() {
        try {
            if (dataStore.load(teamService, tournamentService)) {
                System.out.println("Data loaded from " + dataStore.getFilePath());
            } else {
                System.out.println("No save file found. Starting with empty data.");
            }
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }
    }

    private void saveData() {
        try {
            dataStore.save(teamService, tournamentService);
            System.out.println("Data saved to " + dataStore.getFilePath());
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // ---------- input helpers ----------

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readText(String prompt) {
        return readLine(prompt); // validation happens inside the model classes
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
