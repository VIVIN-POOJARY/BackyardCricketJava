package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.Match;
import model.PlayerStats;
import model.Team;

public class LiveScoringService {
    private Match match;
    private Map<String, PlayerStats> statistics = new HashMap<String, PlayerStats>();
    private Set<String> dismissed = new HashSet<String>();
    private String striker;
    private String nonStriker;
    private String bowler;
    private boolean changeEndsAfterNextBatter;

    public LiveScoringService(Match match) {
        this.match = match;
        addTeamPlayers(match.getFirstTeam(), 1);
        addTeamPlayers(match.getSecondTeam(), 2);
    }

    private void addTeamPlayers(Team team, int teamNumber) {
        for (String player : team.getPlayers()) {
            statistics.put(key(teamNumber, player), new PlayerStats());
        }
    }

    public void beginInnings(String newStriker, String newNonStriker,
            String newBowler) {
        Team batting = match.getCurrentBattingTeam();
        Team bowling = getBowlingTeam();
        if (newStriker == null || newNonStriker == null
                || newStriker.equals(newNonStriker)
                || !batting.getPlayers().contains(newStriker)
                || !batting.getPlayers().contains(newNonStriker)
                || dismissed.contains(key(currentTeamNumber(), newStriker))
                || dismissed.contains(key(currentTeamNumber(), newNonStriker))
                || !bowling.getPlayers().contains(newBowler)) {
            throw new IllegalArgumentException("Select two available batters and one bowler.");
        }
        striker = newStriker;
        nonStriker = newNonStriker;
        bowler = newBowler;
        changeEndsAfterNextBatter = false;
    }

    public List<String> getAvailableBatters() {
        List<String> available = new ArrayList<String>();
        for (String player : match.getCurrentBattingTeam().getPlayers()) {
            String playerKey = key(currentTeamNumber(), player);
            if (!dismissed.contains(playerKey)
                    && !player.equals(striker) && !player.equals(nonStriker)) {
                available.add(player);
            }
        }
        return available;
    }

    public void recordBall(int runs, boolean wicket) {
        if (striker == null || nonStriker == null || bowler == null) {
            throw new IllegalStateException("Select the players before scoring.");
        }
        if (runs != 0 && runs != 1 && runs != 2 && runs != 3
                && runs != 4 && runs != 6) {
            throw new IllegalArgumentException("Invalid run value.");
        }
        int innings = match.getCurrentInnings();
        int ballsBefore = getCurrentBalls();
        int battingTeamNumber = currentTeamNumber();
        PlayerStats batterStats = statistics.get(key(battingTeamNumber, striker));
        PlayerStats bowlerStats = statistics.get(key(3 - battingTeamNumber, bowler));
        batterStats.recordBatting(runs);
        bowlerStats.recordBowling(runs, wicket);
        if (wicket) {
            dismissed.add(key(battingTeamNumber, striker));
            striker = null;
        }
        match.recordBall(runs, wicket);
        if (match.getCurrentInnings() != innings) {
            striker = null;
            nonStriker = null;
            bowler = null;
            changeEndsAfterNextBatter = false;
            return;
        }
        if (!wicket && runs % 2 == 1) {
            swapBatters();
        }
        if ((ballsBefore + 1) % 6 == 0) {
            if (wicket) {
                changeEndsAfterNextBatter = true;
            } else {
                swapBatters();
            }
        }
    }

    public void selectNextBatter(String player) {
        if (!getAvailableBatters().contains(player)) {
            throw new IllegalArgumentException("That player is not available to bat.");
        }
        striker = player;
        if (changeEndsAfterNextBatter) {
            swapBatters();
            changeEndsAfterNextBatter = false;
        }
    }

    public PlayerStats getStrikerStats() {
        return getBattingStats(striker);
    }

    public PlayerStats getNonStrikerStats() {
        return getBattingStats(nonStriker);
    }

    public PlayerStats getBowlerStats() {
        return bowler == null ? null
                : statistics.get(key(3 - currentTeamNumber(), bowler));
    }

    private PlayerStats getBattingStats(String player) {
        return player == null ? null
                : statistics.get(key(currentTeamNumber(), player));
    }

    private int getCurrentBalls() {
        return match.getCurrentInnings() == 1
                ? match.getFirstTeamBalls() : match.getSecondTeamBalls();
    }

    private int currentTeamNumber() {
        return match.getCurrentInnings();
    }

    private Team getBowlingTeam() {
        return match.getCurrentInnings() == 1
                ? match.getSecondTeam() : match.getFirstTeam();
    }

    private String key(int teamNumber, String player) {
        return teamNumber + ":" + player;
    }

    private void swapBatters() {
        String oldStriker = striker;
        striker = nonStriker;
        nonStriker = oldStriker;
    }

    public String getStriker() {
        return striker;
    }

    public String getNonStriker() {
        return nonStriker;
    }

    public String getBowler() {
        return bowler;
    }
}
