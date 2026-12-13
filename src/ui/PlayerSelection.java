package ui;

import java.awt.GridLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.Match;
import model.Team;
import service.LiveScoringService;

public final class PlayerSelection {
    private PlayerSelection() {
    }

    public static boolean chooseOpenersAndBowler(
            AppFrame app, LiveScoringService scoring) {
        Match match = app.getCurrentMatch();
        Team batting = match.getCurrentBattingTeam();
        Team bowling = match.getCurrentInnings() == 1
                ? match.getSecondTeam() : match.getFirstTeam();
        JComboBox<String> striker = new JComboBox<String>(
                batting.getPlayers().toArray(new String[0]));
        JComboBox<String> nonStriker = new JComboBox<String>(
                batting.getPlayers().toArray(new String[0]));
        if (batting.getPlayerCount() > 1) {
            nonStriker.setSelectedIndex(1);
        }
        JComboBox<String> bowler = new JComboBox<String>(
                bowling.getPlayers().toArray(new String[0]));
        JPanel choices = new JPanel(new GridLayout(3, 2, 8, 8));
        choices.add(new JLabel("Striker"));
        choices.add(striker);
        choices.add(new JLabel("Non-striker"));
        choices.add(nonStriker);
        choices.add(new JLabel("Opening bowler"));
        choices.add(bowler);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(app, choices,
                    "Select Innings Players", JOptionPane.OK_CANCEL_OPTION);
            if (answer != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                scoring.beginInnings((String) striker.getSelectedItem(),
                        (String) nonStriker.getSelectedItem(),
                        (String) bowler.getSelectedItem());
                return true;
            } catch (IllegalArgumentException exception) {
                JOptionPane.showMessageDialog(app, exception.getMessage());
            }
        }
    }

    public static boolean chooseNextBatter(
            AppFrame app, LiveScoringService scoring) {
        List<String> available = scoring.getAvailableBatters();
        if (available.isEmpty()) {
            JOptionPane.showMessageDialog(app,
                    "There are no eligible batters remaining.");
            return false;
        }
        Object selected = JOptionPane.showInputDialog(app,
                "Select the incoming batter:", "Wicket",
                JOptionPane.QUESTION_MESSAGE, null,
                available.toArray(), available.get(0));
        if (selected == null) {
            return false;
        }
        scoring.selectNextBatter(selected.toString());
        return true;
    }
}
