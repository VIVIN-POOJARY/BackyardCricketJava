package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.Match;
import model.PlayerStats;
import service.LiveScoringService;

public class ScoringPanel extends JPanel {
    private JLabel firstScore = new JLabel();
    private JLabel secondScore = new JLabel();
    private JLabel gameState = new JLabel();
    private JLabel matchInfo = new JLabel();
    private JLabel strikerInfo = new JLabel();
    private JLabel nonStrikerInfo = new JLabel();
    private JLabel bowlerInfo = new JLabel();

    public ScoringPanel(final AppFrame app) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel header = new JPanel(new GridLayout(4, 1, 3, 3));
        header.add(firstScore);
        header.add(secondScore);
        header.add(gameState);
        header.add(matchInfo);
        add(header, BorderLayout.NORTH);

        JPanel players = new JPanel(new GridLayout(1, 2, 16, 0));
        JPanel batting = new JPanel(new GridLayout(3, 1, 8, 8));
        batting.setBorder(BorderFactory.createTitledBorder("Batting Players"));
        batting.add(new JLabel("STRIKER"));
        batting.add(strikerInfo);
        batting.add(nonStrikerInfo);
        JPanel bowling = new JPanel(new GridLayout(2, 1, 8, 8));
        bowling.setBorder(BorderFactory.createTitledBorder("Bowling Player"));
        bowling.add(new JLabel("CURRENT BOWLER"));
        bowling.add(bowlerInfo);
        players.add(batting);
        players.add(bowling);
        add(players, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 4, 8, 8));
        buttons.setPreferredSize(new Dimension(520, 88));
        int[] values = {0, 1, 2, 3, 4, 6};
        for (int value : values) {
            addScoreButton(buttons, app, value, false);
        }
        addScoreButton(buttons, app, 0, true);
        JButton dashboard = new JButton("Dashboard");
        dashboard.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.saveProgressSnapshot();
                app.showCard(AppFrame.DASHBOARD);
            }
        });
        buttons.add(dashboard);
        JPanel buttonArea = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        buttonArea.add(buttons);
        add(buttonArea, BorderLayout.SOUTH);
        firstScore.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        secondScore.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
    }

    private void addScoreButton(JPanel buttons, final AppFrame app,
            final int runs, final boolean wicket) {
        JButton button = new JButton(wicket ? "Wicket" : String.valueOf(runs));
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                recordBall(app, runs, wicket);
            }
        });
        buttons.add(button);
    }

    private void recordBall(AppFrame app, int runs, boolean wicket) {
        LiveScoringService scoring = app.getLiveScoringService();
        if (scoring.getStriker() == null) {
            boolean ready = scoring.getNonStriker() == null
                    ? PlayerSelection.chooseOpenersAndBowler(app, scoring)
                    : PlayerSelection.chooseNextBatter(app, scoring);
            if (!ready) {
                return;
            }
        }
        int oldInnings = app.getCurrentMatch().getCurrentInnings();
        try {
            app.recordBall(runs, wicket);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            JOptionPane.showMessageDialog(app, exception.getMessage());
            return;
        }
        Match match = app.getCurrentMatch();
        if (!match.isComplete() && match.getCurrentInnings() != oldInnings) {
            PlayerSelection.chooseOpenersAndBowler(app, scoring);
        } else if (!match.isComplete() && wicket
                && scoring.getStriker() == null) {
            PlayerSelection.chooseNextBatter(app, scoring);
        }
        refresh(app);
    }

    public void refresh(AppFrame app) {
        Match match = app.getCurrentMatch();
        if (match == null) {
            return;
        }
        int innings = match.getCurrentInnings();
        int runs = innings == 1
                ? match.getFirstTeamRuns() : match.getSecondTeamRuns();
        int wickets = innings == 1
                ? match.getFirstTeamWickets() : match.getSecondTeamWickets();
        int balls = innings == 1
                ? match.getFirstTeamBalls() : match.getSecondTeamBalls();
        int ballsLeft = Math.max(0, match.getOvers() * 6 - balls);
        firstScore.setText(match.getFirstTeam().getName() + "  "
                + match.getFirstTeamRuns() + "/" + match.getFirstTeamWickets());
        secondScore.setText(match.getSecondTeam().getName() + "  "
                + match.getSecondTeamRuns() + "/" + match.getSecondTeamWickets());
        double rate = balls == 0 ? 0 : runs * 6.0 / balls;
        String bowlingName = innings == 1 ? match.getSecondTeam().getName()
                : match.getFirstTeam().getName();
        gameState.setText("Innings " + innings + "  |  Batting: "
                + match.getCurrentBattingTeam().getName() + "  |  Bowling: "
                + bowlingName);
        matchInfo.setText("Current: " + runs + "/" + wickets
                + "  |  Overs: " + formatOvers(balls)
                + "  |  Remaining: " + formatOvers(ballsLeft)
                + "  |  Run rate: " + String.format("%.2f", rate));
        LiveScoringService scoring = app.getLiveScoringService();
        strikerInfo.setText(playerText(scoring.getStriker(),
                scoring.getStrikerStats()));
        nonStrikerInfo.setText("Non-striker: " + playerText(
                scoring.getNonStriker(), scoring.getNonStrikerStats()));
        bowlerInfo.setText(bowlerText(scoring));
    }

    private String playerText(String name, PlayerStats stats) {
        if (name == null || stats == null) {
            return "Select next batter";
        }
        return name + "  |  " + stats.getRuns() + " runs  |  "
                + stats.getBallsFaced() + " balls";
    }

    private String bowlerText(LiveScoringService scoring) {
        PlayerStats stats = scoring.getBowlerStats();
        if (scoring.getBowler() == null || stats == null) {
            return "Select opening bowler";
        }
        return scoring.getBowler() + "  |  " + stats.getRunsConceded()
                + " runs  |  " + stats.getWickets() + " wickets  |  "
                + formatOvers(stats.getBallsBowled()) + " overs";
    }

    private String formatOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }
}
