package service;

import java.io.IOException;
import java.util.HashSet;
import java.util.Scanner;
import java.util.List;
import java.util.Set;

import model.Match;
import model.Team;
import storage.MatchStorage;

public class MatchService {
    private ScoringService scoringService = new ScoringService();

    public Team createTeam(String teamName, List<String> playerNames) {
        if (teamName == null || teamName.trim().isEmpty()
                || teamName.contains("|")) {
            throw new IllegalArgumentException(
                    "Team name cannot be empty or contain |.");
        }
        if (playerNames == null || playerNames.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two players are required for a match.");
        }
        Team team = new Team(teamName.trim());
        Set<String> existing = new HashSet<String>();
        for (String playerName : playerNames) {
            if (playerName != null && !playerName.trim().isEmpty()) {
                String cleanedName = playerName.trim();
                if (cleanedName.contains("|")) {
                    throw new IllegalArgumentException(
                            "Player names cannot contain |.");
                }
                String normalizedName = cleanedName.toLowerCase(
                        java.util.Locale.ROOT);
                if (!existing.add(normalizedName)) {
                    throw new IllegalArgumentException(
                            "Player names must be unique within a team.");
                }
                team.addPlayer(cleanedName);
            }
        }
        if (team.getPlayerCount() < 2) {
            throw new IllegalArgumentException(
                    "At least two valid players are required.");
        }
        team.finishAddingPlayers();
        return team;
    }

    public Team createTeam(Scanner scanner, String teamPosition) {
        System.out.print("Enter the " + teamPosition + " team name: ");
        String teamName = scanner.nextLine().trim();
        while (teamName.isEmpty() || teamName.contains("|")) {
            System.out.print("Team name cannot be empty or contain |. Enter the team name: ");
            teamName = scanner.nextLine().trim();
        }

        Team team = new Team(teamName);
        System.out.println("Enter player names for " + teamName + ". Type done when finished.");
        while (team.getPlayerCount() == 0 || !team.isFinished()) {
            System.out.print("Player name (or done): ");
            String playerName = scanner.nextLine().trim();
            if ("done".equalsIgnoreCase(playerName) && team.getPlayerCount() > 0) {
                team.finishAddingPlayers();
            } else if (!playerName.isEmpty() && !"done".equalsIgnoreCase(playerName)) {
                team.addPlayer(playerName);
            } else if ("done".equalsIgnoreCase(playerName)) {
                System.out.println("Add at least one player before typing done.");
            } else {
                System.out.println("Player name cannot be empty.");
            }
        }
        return team;
    }

    public int readOvers(Scanner scanner) {
        while (true) {
            System.out.print("Enter the number of overs: ");
            String input = scanner.nextLine().trim();
            try {
                int overs = Integer.parseInt(input);
                if (overs > 0) {
                    return overs;
                }
                System.out.println("Overs must be greater than zero.");
            } catch (NumberFormatException exception) {
                System.out.println("Enter a whole number for overs.");
            }
        }
    }

    public boolean saveCompletedMatch(MatchStorage storage, String username, Match match) {
        try {
            storage.saveMatch(username, match);
            System.out.println("Match result saved to match_history.txt.");
            return true;
        } catch (IOException exception) {
            System.out.println("Could not save match result: " + exception.getMessage());
            return false;
        }
    }

    public void displayHistory(MatchStorage storage, String username) {
        try {
            List<String> history = storage.getHistory(username);
            if (history.isEmpty()) {
                System.out.println("You have no completed matches in your history.");
            } else {
                System.out.println("\nYour match history:");
                for (String match : history) {
                    System.out.println(match);
                }
            }
        } catch (IOException exception) {
            System.out.println("Could not read match history: " + exception.getMessage());
        }
    }

    public void enterBall(Scanner scanner, Match match) {
        scoringService.enterBall(scanner, match);
    }

    public void displayScore(Match match) {
        scoringService.displayScore(match);
    }
}
