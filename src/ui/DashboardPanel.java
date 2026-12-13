package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardPanel extends JPanel {
    public DashboardPanel(final AppFrame app) {
        setLayout(new BorderLayout(8, 18));
        setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        JLabel title = new JLabel("Backyard Cricket", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel welcome = new JLabel("Welcome! Choose an option to continue.",
                JLabel.CENTER);
        JPanel headings = new JPanel(new BorderLayout(4, 6));
        headings.add(title, BorderLayout.NORTH);
        headings.add(welcome, BorderLayout.SOUTH);
        add(headings, BorderLayout.NORTH);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        JButton newMatch = createButton("New Match");
        JButton history = createButton("Match History");
        JButton logout = createButton("Logout");
        newMatch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.showCard(AppFrame.SETUP);
            }
        });
        history.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.showCard(AppFrame.HISTORY);
            }
        });
        logout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.logout();
            }
        });
        actions.add(Box.createVerticalGlue());
        actions.add(newMatch);
        actions.add(Box.createVerticalStrut(10));
        actions.add(history);
        actions.add(Box.createVerticalStrut(10));
        actions.add(logout);
        actions.add(Box.createVerticalGlue());
        add(actions, BorderLayout.CENTER);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(190, 38));
        button.setMaximumSize(new Dimension(190, 38));
        return button;
    }
}
