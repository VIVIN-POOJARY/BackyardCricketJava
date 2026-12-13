package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.Match;
import model.Team;

public class MatchSetupPanel extends JPanel {
    private JTextArea firstPlayers = new JTextArea(4, 20);
    private JTextArea secondPlayers = new JTextArea(4, 20);
    private JTextField firstName = new JTextField();
    private JTextField secondName = new JTextField();
    private JTextField overs = new JTextField();

    public MatchSetupPanel(final AppFrame app) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("MATCH SETUP");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        JPanel teams = new JPanel(new GridLayout(1, 2, 12, 0));
        teams.setPreferredSize(new Dimension(620, 270));
        teams.add(createTeamPanel("FIRST TEAM", firstName, firstPlayers));
        teams.add(createTeamPanel("SECOND TEAM", secondName, secondPlayers));
        JPanel teamCenter = new JPanel(new GridBagLayout());
        teamCenter.add(teams);
        add(teamCenter, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(8, 6));
        JPanel oversRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        oversRow.add(new JLabel("Overs per team"));
        overs.setPreferredSize(new Dimension(80, 30));
        oversRow.add(overs);
        footer.add(oversRow, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        JButton start = new JButton("Start Match");
        JButton back = new JButton("Back");
        start.setPreferredSize(new Dimension(140, 36));
        back.setPreferredSize(new Dimension(100, 36));
        actions.add(start);
        actions.add(back);
        footer.add(actions, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        back.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.showCard(AppFrame.DASHBOARD);
            }
        });
        start.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                startMatch(app);
            }
        });
    }

    private JPanel createTeamPanel(String title, JTextField name,
            JTextArea players) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(304, 270));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        JPanel nameRow = new JPanel(new BorderLayout(6, 0));
        nameRow.add(new JLabel("Team name"), BorderLayout.WEST);
        name.setPreferredSize(new Dimension(180, 30));
        nameRow.add(name, BorderLayout.CENTER);
        panel.add(nameRow, BorderLayout.NORTH);
        players.setLineWrap(true);
        players.setWrapStyleWord(true);
        panel.add(new JScrollPane(players), BorderLayout.CENTER);
        panel.add(new JLabel("Enter at least two players, one per line"),
                BorderLayout.SOUTH);
        return panel;
    }

    private void startMatch(AppFrame app) {
        try {
            Team first = app.getMatchService().createTeam(
                    firstName.getText(), splitPlayers(firstPlayers.getText()));
            Team second = app.getMatchService().createTeam(
                    secondName.getText(), splitPlayers(secondPlayers.getText()));
            int oversValue = Integer.parseInt(overs.getText().trim());
            if (oversValue <= 0) {
                throw new NumberFormatException();
            }
            app.startMatch(new Match(first, second, oversValue));
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(app,
                    "Overs must be a whole number greater than zero.");
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(app, exception.getMessage());
        }
    }

    private List<String> splitPlayers(String text) {
        List<String> players = new ArrayList<String>();
        String[] parts = text.split("[,\\n]");
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                players.add(part.trim());
            }
        }
        return players;
    }
}
