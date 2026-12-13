package storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import model.Match;

public class MatchStorage {
    private static final String FILE_NAME = "match_history.txt";
    private static final String PROGRESS_FILE_NAME = "match_progress.txt";

    public void saveMatch(String username, Match match) throws IOException {
        if (!match.isComplete()) {
            throw new IllegalArgumentException("Only completed matches can be saved.");
        }

        String record = username + "|"
                + match.getFirstTeam().getName() + "|"
                + match.getFirstTeamRuns() + "|"
                + match.getFirstTeamWickets() + "|"
                + match.getFirstTeamBalls() + "|"
                + match.getSecondTeam().getName() + "|"
                + match.getSecondTeamRuns() + "|"
                + match.getSecondTeamWickets() + "|"
                + match.getSecondTeamBalls() + "|"
                + match.getOvers() + "|"
                + match.getResult();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(record);
            writer.newLine();
        }
    }

    public List<String> getHistory(String username) throws IOException {
        List<String> history = new ArrayList<String>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return history;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String record;
            int lineNumber = 0;
            while ((record = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = record.split("\\|", -1);
                if (fields.length != 11) {
                    throw new IOException("Invalid match history record on line " + lineNumber + ".");
                }
                if (fields[0].equalsIgnoreCase(username)) {
                    history.add(formatHistoryEntry(fields));
                }
            }
        }
        return history;
    }

    public List<String[]> getHistoryRows(String username) throws IOException {
        List<String[]> rows = new ArrayList<String[]>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return rows;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String record;
            int lineNumber = 0;
            while ((record = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = record.split("\\|", -1);
                if (fields.length != 11) {
                    throw new IOException(
                            "Invalid match history record on line " + lineNumber + ".");
                }
                if (fields[0].equalsIgnoreCase(username)) {
                    String[] row = new String[6];
                    row[0] = fields[1];
                    row[1] = fields[2] + "/" + fields[3];
                    row[2] = fields[5];
                    row[3] = fields[6] + "/" + fields[7];
                    row[4] = formatOvers(parseNumber(fields[4])) + " / "
                            + formatOvers(parseNumber(fields[8]));
                    row[5] = fields[10];
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public synchronized void saveProgress(String username, Match match)
            throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PROGRESS_FILE_NAME))) {
            writer.write(match.getProgressRecord(username));
            writer.newLine();
        }
    }

    private String formatHistoryEntry(String[] fields) throws IOException {
        int firstBalls = parseNumber(fields[4]);
        int secondBalls = parseNumber(fields[8]);
        return fields[1] + " " + fields[2] + "/" + fields[3] + " ("
                + formatOvers(firstBalls) + " overs) vs "
                + fields[5] + " " + fields[6] + "/" + fields[7] + " ("
                + formatOvers(secondBalls) + " overs)"
                + " - " + fields[10];
    }

    private int parseNumber(String value) throws IOException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid number in match history file.", exception);
        }
    }

    private String formatOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }
}
