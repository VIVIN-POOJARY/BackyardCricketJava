package model;

public class Match {
    private Team firstTeam;
    private Team secondTeam;
    private int overs;
    private int firstTeamRuns;
    private int firstTeamWickets;
    private int firstTeamBalls;
    private int secondTeamRuns;
    private int secondTeamWickets;
    private int secondTeamBalls;
    private int currentInnings;
    private boolean complete;

    public Match(Team firstTeam, Team secondTeam, int overs) {
        this.firstTeam = firstTeam;
        this.secondTeam = secondTeam;
        this.overs = overs;
        this.currentInnings = 1;
        this.complete = false;
    }

    public Team getFirstTeam() {
        return firstTeam;
    }

    public Team getSecondTeam() {
        return secondTeam;
    }

    public int getOvers() {
        return overs;
    }

    public int getTarget() {
        return firstTeamRuns + 1;
    }

    public Team getCurrentBattingTeam() {
        return currentInnings == 1 ? firstTeam : secondTeam;
    }

    public int getCurrentInnings() {
        return currentInnings;
    }

    public synchronized boolean isComplete() {
        return complete;
    }

    public String getResult() {
        if (!complete) {
            return "The match is still in progress.";
        }
        if (firstTeamRuns > secondTeamRuns) {
            return "Winner: " + firstTeam.getName();
        }
        if (secondTeamRuns > firstTeamRuns) {
            return "Winner: " + secondTeam.getName();
        }
        return "The match is tied.";
    }

    public int getFirstTeamRuns() {
        return firstTeamRuns;
    }

    public int getFirstTeamWickets() {
        return firstTeamWickets;
    }

    public int getFirstTeamBalls() {
        return firstTeamBalls;
    }

    public int getSecondTeamRuns() {
        return secondTeamRuns;
    }

    public int getSecondTeamWickets() {
        return secondTeamWickets;
    }

    public int getSecondTeamBalls() {
        return secondTeamBalls;
    }

    public synchronized void recordBall(int runs, boolean wicket) {
        if (complete) {
            throw new IllegalStateException("The match is already complete.");
        }
        if (runs != 0 && runs != 1 && runs != 2 && runs != 3 && runs != 4 && runs != 6) {
            throw new IllegalArgumentException("Runs must be 0, 1, 2, 3, 4, or 6.");
        }

        if (currentInnings == 1) {
            firstTeamRuns += runs;
            firstTeamBalls++;
            if (wicket) {
                firstTeamWickets++;
            }
            if (firstTeamBalls >= overs * 6
                    || firstTeamWickets >= maxWickets(firstTeam)) {
                currentInnings = 2;
            }
        } else {
            secondTeamRuns += runs;
            secondTeamBalls++;
            if (wicket) {
                secondTeamWickets++;
            }
            if (secondTeamRuns > firstTeamRuns
                    || secondTeamBalls >= overs * 6
                    || secondTeamWickets >= maxWickets(secondTeam)) {
                complete = true;
            }
        }
    }

    private int maxWickets(Team team) {
        return Math.max(1, Math.min(10, team.getPlayerCount() - 1));
    }

    public void displayDetails() {
        System.out.println("\nMatch started!");
        System.out.println(firstTeam.getName() + " vs " + secondTeam.getName());
        System.out.println("Overs per team: " + overs);
        System.out.println(firstTeam.getName() + " players: " + firstTeam.getPlayerCount());
        System.out.println(secondTeam.getName() + " players: " + secondTeam.getPlayerCount());
        System.out.println(firstTeam.getName() + " will bat first.");
    }

    public synchronized String getProgressRecord(String username) {
        return username + "|"
                + firstTeam.getName() + "|" + firstTeamRuns + "|" + firstTeamWickets + "|"
                + firstTeamBalls + "|" + secondTeam.getName() + "|" + secondTeamRuns + "|"
                + secondTeamWickets + "|" + secondTeamBalls + "|" + overs + "|"
                + currentInnings + "|" + (complete ? "COMPLETED" : "IN_PROGRESS");
    }
}
