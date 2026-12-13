package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Team {
    private String name;
    private List<String> players;
    private boolean finished;

    public Team(String name) {
        this.name = name;
        this.players = new ArrayList<String>();
        this.finished = false;
    }

    public void addPlayer(String playerName) {
        players.add(playerName);
    }

    public int getPlayerCount() {
        return players.size();
    }

    public List<String> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public String getName() {
        return name;
    }

    public boolean isFinished() {
        return finished;
    }

    public void finishAddingPlayers() {
        finished = true;
    }

    public void displayTeam() {
        System.out.println(name + " (" + players.size() + " players):");
        for (String player : players) {
            System.out.println("- " + player);
        }
    }
}
