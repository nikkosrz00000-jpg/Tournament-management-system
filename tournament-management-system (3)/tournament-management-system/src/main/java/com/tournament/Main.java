package com.tournament;

import com.tournament.persistence.FileDataStore;
import com.tournament.service.TeamService;
import com.tournament.service.TournamentService;
import com.tournament.ui.ConsoleMenu;
import java.util.Scanner;

/** Entry point: creates the objects and starts the console menu. */
public class Main {

    public static void main(String[] args) {
        TeamService teamService = new TeamService();
        TournamentService tournamentService = new TournamentService(teamService);
        FileDataStore dataStore = new FileDataStore("tournament-data.txt");

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(scanner, teamService, tournamentService, dataStore).run();
        }
    }
}
