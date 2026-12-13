package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

public class HistoryPanel extends JPanel {
    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"First Team", "First Team Score", "Second Team",
                "Second Team Score", "Overs", "Match Result"}, 0) {
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(model);

    public HistoryPanel(final AppFrame app) {
        setLayout(new BorderLayout(10, 10));
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        TableColumnModel columns = table.getColumnModel();
        columns.getColumn(0).setPreferredWidth(120);
        columns.getColumn(1).setPreferredWidth(110);
        columns.getColumn(2).setPreferredWidth(120);
        columns.getColumn(3).setPreferredWidth(110);
        columns.getColumn(4).setPreferredWidth(90);
        columns.getColumn(5).setPreferredWidth(210);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JButton back = new JButton("Back to Dashboard");
        back.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                app.showCard(AppFrame.DASHBOARD);
            }
        });
        JPanel bottom = new JPanel();
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh(AppFrame app) {
        model.setRowCount(0);
        try {
            List<String[]> rows = app.getMatchStorage().getHistoryRows(
                    app.getLoggedInUsername());
            for (String[] row : rows) {
                model.addRow(row);
            }
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(app,
                    "Could not read match history: " + exception.getMessage());
        }
    }
}
