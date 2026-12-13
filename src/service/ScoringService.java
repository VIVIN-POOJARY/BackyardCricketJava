package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import model.Match;
import model.Team;

public class ScoringService {
    public void enterBall(Scanner scanner, Match match) {
        if (match.isComplete()) {
            System.out.println("The match is complete. No more runs can be entered.");
            return;
        }

        List<Integer> overRuns = new ArrayList<Integer>();
        while (!match.isComplete()) {
            int innings = match.getCurrentInnings();
            Team battingTeam = match.getCurrentBattingTeam();
            int ballsBefore = getBalls(match, innings);
            int overNumber = ballsBefore / 6 + 1;
            int ballNumber = ballsBefore % 6 + 1;

            if (innings == 2 && ballNumber == 1) {
                System.out.println("\nTarget for " + battingTeam.getName() + ": " + match.getTarget());
            }
            System.out.println("\nOver " + overNumber + " - Ball " + ballNumber);
            int runs = readRuns(scanner);
            boolean wicket = readWicket(scanner);
            match.recordBall(runs, wicket);
            overRuns.add(runs);

            int totalRuns = getRuns(match, innings);
            int totalWickets = getWickets(match, innings);
            int balls = getBalls(match, innings);
            displayLiveScore(battingTeam, innings, totalRuns, totalWickets, balls, match);

            if (balls % 6 == 0) {
                displayOverSummary(battingTeam, overNumber, overRuns,
                        totalRuns, totalWickets, balls);
                overRuns.clear();
            }

            if (innings != match.getCurrentInnings()) {
                overRuns.clear();
                System.out.println("First innings complete. "
                        + match.getCurrentBattingTeam().getName() + " will bat next.");
            }
            if (match.isComplete()) {
                System.out.println("\n" + match.getResult());
            }
        }
    }

    public void displayScore(Match match) {
        System.out.println("\nCurrent score:");
        displayTeamScore(match.getFirstTeam(), match.getFirstTeamRuns(),
                match.getFirstTeamWickets(), match.getFirstTeamBalls());
        displayTeamScore(match.getSecondTeam(), match.getSecondTeamRuns(),
                match.getSecondTeamWickets(), match.getSecondTeamBalls());
        if (!match.isComplete()) {
            System.out.println("Now batting: " + match.getCurrentBattingTeam().getName());
            if (match.getCurrentInnings() == 2) {
                System.out.println("Target: " + match.getTarget());
            }
        } else {
            System.out.println(match.getResult());
        }
    }

    private int readRuns(Scanner scanner) {
        while (true) {
            System.out.print("Enter runs (0, 1, 2, 3, 4, or 6): ");
            String input = scanner.nextLine().trim();
            if ("0".equals(input) || "1".equals(input) || "2".equals(input)
                    || "3".equals(input) || "4".equals(input)
                    || "6".equals(input)) {
                return Integer.parseInt(input);
            }
            System.out.println("That is not a valid run value.");
        }
    }

    private boolean readWicket(Scanner scanner) {
        while (true) {
            System.out.print("Did a wicket fall? (Y/N): ");
            String input = scanner.nextLine().trim();
            if ("Y".equalsIgnoreCase(input)) {
                return true;
            }
            if ("N".equalsIgnoreCase(input)) {
                return false;
            }
            System.out.println("Enter Y or N.");
        }
    }

    private void displayLiveScore(Team team, int innings, int runs,
            int wickets, int balls, Match match) {
        System.out.println("\nLive Scoreboard");
        System.out.println("Batting team: " + team.getName());
        System.out.println("Score: " + runs + "/" + wickets);
        System.out.println("Overs: " + formatOvers(balls));
        System.out.println("Run Rate: " + formatRunRate(runs, balls));
        if (innings == 2 && !match.isComplete()) {
            System.out.println("Target: " + match.getTarget());
            System.out.println("Runs required: " + (match.getTarget() - runs));
        }
    }

    private void displayOverSummary(Team team, int overNumber, List<Integer> overRuns,
            int totalRuns, int wickets, int balls) {
        int runsInOver = 0;
        System.out.println("\n========== OVER SUMMARY ==========");
        System.out.println("Team: " + team.getName());
        System.out.println("Over: " + overNumber);
        for (int index = 0; index < overRuns.size(); index++) {
            int ballRuns = overRuns.get(index);
            System.out.println("Ball " + (index + 1) + ": " + ballRuns);
            runsInOver += ballRuns;
        }
        System.out.println("Runs in this over: " + runsInOver);
        System.out.println("Total Score: " + totalRuns + "/" + wickets);
        System.out.println("Overs: " + formatOvers(balls));
        System.out.println("Run Rate: " + formatRunRate(totalRuns, balls));
        System.out.println("==================================");
    }

    private void displayTeamScore(Team team, int runs, int wickets, int balls) {
        System.out.println(team.getName() + ": " + runs + "/" + wickets
                + " (" + formatOvers(balls) + " overs), run rate: "
                + formatRunRate(runs, balls));
    }

    private int getRuns(Match match, int innings) {
        return innings == 1 ? match.getFirstTeamRuns() : match.getSecondTeamRuns();
    }

    private int getWickets(Match match, int innings) {
        return innings == 1 ? match.getFirstTeamWickets() : match.getSecondTeamWickets();
    }

    private int getBalls(Match match, int innings) {
        return innings == 1 ? match.getFirstTeamBalls() : match.getSecondTeamBalls();
    }

    private String formatOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }

    private String formatRunRate(int runs, int balls) {
        double runRate = balls == 0 ? 0 : runs * 6.0 / balls;
        return String.format("%.2f", runRate);
    }
}
