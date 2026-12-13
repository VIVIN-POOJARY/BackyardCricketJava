package model;

public class PlayerStats {
    private int runs;
    private int ballsFaced;
    private int runsConceded;
    private int wickets;
    private int ballsBowled;

    public void recordBatting(int scoredRuns) {
        runs += scoredRuns;
        ballsFaced++;
    }

    public void recordBowling(int concededRuns, boolean wicket) {
        runsConceded += concededRuns;
        ballsBowled++;
        if (wicket) {
            wickets++;
        }
    }

    public int getRuns() {
        return runs;
    }

    public int getBallsFaced() {
        return ballsFaced;
    }

    public int getRunsConceded() {
        return runsConceded;
    }

    public int getWickets() {
        return wickets;
    }

    public int getBallsBowled() {
        return ballsBowled;
    }
}
