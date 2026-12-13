package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class AuthPanel extends JPanel {
    public AuthPanel(final AppFrame app) {
        setLayout(new BorderLayout());
        JLabel title = new JLabel("BACKYARD CRICKET");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(28, 36, 12, 36));
        add(title, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Login", createLoginPanel(app));
        tabs.addTab("Register", createRegisterPanel(app));
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createLoginPanel(final AppFrame app) {
        final JTextField username = new JTextField();
        final JPasswordField password = new JPasswordField();
        JButton login = new JButton("Login");
        login.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent event) {
                try {
                    String name = username.getText().trim();
                    String pass = new String(password.getPassword());
                    if (app.getUserService().login(name, pass)) {
                        app.login(name);
                    } else {
                        JOptionPane.showMessageDialog(app,
                                "Invalid username or password.");
                    }
                } catch (IOException exception) {
                    JOptionPane.showMessageDialog(app,
                            "Could not verify login: " + exception.getMessage());
                }
            }
        });
        return formPanel(username, password, login);
    }

    private JPanel createRegisterPanel(final AppFrame app) {
        final JTextField username = new JTextField();
        final JPasswordField password = new JPasswordField();
        password.setToolTipText("Use at least 4 characters.");
        JButton register = new JButton("Register");
        register.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent event) {
                try {
                    String name = username.getText().trim();
                    String pass = new String(password.getPassword());
                    if (app.getUserService().register(name, pass)) {
                        JOptionPane.showMessageDialog(app,
                                "Registration successful. You can now log in.");
                        password.setText("");
                    } else {
                        JOptionPane.showMessageDialog(app,
                                "Registration failed. Check the username and password.");
                    }
                } catch (IOException exception) {
                    JOptionPane.showMessageDialog(app,
                            "Could not save account: " + exception.getMessage());
                }
            }
        });
        return formPanel(username, password, register);
    }

    private JPanel formPanel(JTextField username, JPasswordField password,
            JButton action) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(22, 16, 22, 16));
        username.setPreferredSize(new Dimension(240, 32));
        password.setPreferredSize(new Dimension(240, 32));
        addRow(panel, new JLabel("Username"), username, 0);
        addRow(panel, new JLabel("Password"), password, 1);
        GridBagConstraints button = new GridBagConstraints();
        button.gridx = 1;
        button.gridy = 2;
        button.anchor = GridBagConstraints.WEST;
        button.insets = new Insets(8, 6, 4, 6);
        panel.add(action, button);
        return panel;
    }

    private void addRow(JPanel panel, JLabel label,
            java.awt.Component field, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = row;
        constraints.insets = new Insets(6, 6, 6, 10);
        constraints.anchor = GridBagConstraints.EAST;
        panel.add(label, constraints);
        constraints.gridx = 1;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(6, 6, 6, 6);
        panel.add(field, constraints);
    }
}
