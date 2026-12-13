package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;

import model.Match;
import model.Team;

public class ResultPanel extends JPanel {
    private JLabel firstTeam = new JLabel();
    private JLabel secondTeam = new JLabel();
    private JLabel winner = new JLabel();
    private AppFrame app;

    public ResultPanel(final AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel title = new JLabel("MATCH RESULT");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);
        JPanel results = new JPanel();
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        firstTeam.setHorizontalAlignment(JLabel.CENTER);
        secondTeam.setHorizontalAlignment(JLabel.CENTER);
        winner.setHorizontalAlignment(JLabel.CENTER);
        firstTeam.setAlignmentX(CENTER_ALIGNMENT);
        secondTeam.setAlignmentX(CENTER_ALIGNMENT);
        winner.setAlignmentX(CENTER_ALIGNMENT);
        results.add(Box.createVerticalGlue());
        results.add(firstTeam);
        results.add(Box.createVerticalStrut(18));
        results.add(secondTeam);
        results.add(Box.createVerticalStrut(18));
        results.add(winner);
        results.add(Box.createVerticalGlue());
        add(results, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        JButton details = new JButton("View Match Details");
        details.setPreferredSize(new Dimension(180, 36));
        details.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showDetails();
            }
        });
        JButton dashboard = new JButton("Back to Dashboard");
        dashboard.setPreferredSize(new Dimension(180, 36));
        dashboard.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.showCard(AppFrame.DASHBOARD);
            }
        });
        actions.add(details);
        actions.add(dashboard);
        add(actions, BorderLayout.SOUTH);
        firstTeam.setFont(new Font("SansSerif", Font.BOLD, 17));
        secondTeam.setFont(new Font("SansSerif", Font.BOLD, 17));
        winner.setFont(new Font("SansSerif", Font.BOLD, 16));
    }

    public void refresh(AppFrame frame) {
        Match match = frame.getCurrentMatch();
        if (match == null) {
            return;
        }
        firstTeam.setText(match.getFirstTeam().getName() + "  "
                + match.getFirstTeamRuns() + "/" + match.getFirstTeamWickets()
                + "  (" + formatOvers(match.getFirstTeamBalls()) + " overs)");
        secondTeam.setText(match.getSecondTeam().getName() + "  "
                + match.getSecondTeamRuns() + "/" + match.getSecondTeamWickets()
                + "  (" + formatOvers(match.getSecondTeamBalls()) + " overs)");
        winner.setText(getMargin(match));
    }

    private String getMargin(Match match) {
        if (match.getFirstTeamRuns() == match.getSecondTeamRuns()) {
            return "The match is tied.";
        }
        if (match.getFirstTeamRuns() > match.getSecondTeamRuns()) {
            return match.getFirstTeam().getName() + " won by "
                    + (match.getFirstTeamRuns() - match.getSecondTeamRuns())
                    + " runs.";
        }
        int wicketsInHand = Math.max(0,
                Math.min(10, match.getSecondTeam().getPlayerCount() - 1)
                        - match.getSecondTeamWickets());
        return match.getSecondTeam().getName()
                + " won by " + wicketsInHand + " wickets.";
    }

    private void showDetails() {
        Match match = app.getCurrentMatch();
        if (match == null) {
            return;
        }
        String details = teamDetails(match.getFirstTeam()) + "\n\n"
                + teamDetails(match.getSecondTeam()) + "\n\n" + match.getResult();
        JOptionPane.showMessageDialog(app, details, "Match Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String teamDetails(Team team) {
        return team.getName() + " players: "
                + String.join(", ", team.getPlayers());
    }

    private String formatOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }
}
