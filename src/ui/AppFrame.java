package ui;

import java.awt.CardLayout;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.Match;
import service.MatchService;
import service.LiveScoringService;
import service.UserService;
import storage.MatchStorage;
import thread.ProgressSaveThread;

public class AppFrame extends JFrame {
    public static final String AUTH = "auth";
    public static final String DASHBOARD = "dashboard";
    public static final String SETUP = "setup";
    public static final String SCORING = "scoring";
    public static final String RESULT = "result";
    public static final String HISTORY = "history";

    private CardLayout cards = new CardLayout();
    private JPanel cardPanel = new JPanel(cards);
    private ScoringPanel scoringPanel;
    private ResultPanel resultPanel;
    private HistoryPanel historyPanel;
    private UserService userService;
    private MatchService matchService = new MatchService();
    private MatchStorage matchStorage = new MatchStorage();
    private String loggedInUsername;
    private Match currentMatch;
    private LiveScoringService liveScoringService;
    private ProgressSaveThread progressThread;
    private boolean matchSaved;

    public AppFrame(UserService userService) {
        super("Backyard Cricket");
        this.userService = userService;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 620);
        setMinimumSize(new java.awt.Dimension(720, 520));
        setLocationRelativeTo(null);
        cardPanel.add(new AuthPanel(this), AUTH);
        cardPanel.add(new DashboardPanel(this), DASHBOARD);
        cardPanel.add(new MatchSetupPanel(this), SETUP);
        scoringPanel = new ScoringPanel(this);
        resultPanel = new ResultPanel(this);
        historyPanel = new HistoryPanel(this);
        cardPanel.add(scoringPanel, SCORING);
        cardPanel.add(resultPanel, RESULT);
        cardPanel.add(historyPanel, HISTORY);
        add(cardPanel);
        showCard(AUTH);
    }

    public void showCard(String cardName) {
        cards.show(cardPanel, cardName);
        if (SCORING.equals(cardName)) {
            scoringPanel.refresh(this);
        } else if (RESULT.equals(cardName)) {
            resultPanel.refresh(this);
        } else if (HISTORY.equals(cardName)) {
            historyPanel.refresh(this);
        }
    }

    public UserService getUserService() {
        return userService;
    }

    public void login(String username) {
        loggedInUsername = username;
        showCard(DASHBOARD);
    }

    public String getLoggedInUsername() {
        return loggedInUsername;
    }

    public void logout() {
        stopMatchThread();
        saveProgress();
        loggedInUsername = null;
        currentMatch = null;
        matchSaved = false;
        showCard(AUTH);
    }

    public void startMatch(Match match) {
        stopMatchThread();
        saveProgressSnapshot();
        currentMatch = match;
        liveScoringService = new LiveScoringService(match);
        if (!PlayerSelection.chooseOpenersAndBowler(this, liveScoringService)) {
            currentMatch = null;
            liveScoringService = null;
            showCard(SETUP);
            return;
        }
        matchSaved = false;
        progressThread = new ProgressSaveThread(
                loggedInUsername, currentMatch, matchStorage);
        progressThread.start();
        showCard(SCORING);
    }

    public Match getCurrentMatch() {
        return currentMatch;
    }

    public MatchService getMatchService() {
        return matchService;
    }

    public LiveScoringService getLiveScoringService() {
        return liveScoringService;
    }

    public MatchStorage getMatchStorage() {
        return matchStorage;
    }

    public void recordBall(int runs, boolean wicket) {
        if (currentMatch == null || currentMatch.isComplete()) {
            return;
        }
        liveScoringService.recordBall(runs, wicket);
        if (currentMatch.isComplete() && !matchSaved) {
            stopMatchThread();
            matchSaved = matchService.saveCompletedMatch(
                    matchStorage, loggedInUsername, currentMatch);
            showCard(RESULT);
        }
    }

    public void saveProgress() {
        if (progressThread != null) {
            progressThread.interrupt();
            progressThread = null;
        }
        saveProgressSnapshot();
    }

    public void saveProgressSnapshot() {
        if (currentMatch != null && loggedInUsername != null) {
            try {
                matchStorage.saveProgress(loggedInUsername, currentMatch);
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(this,
                        "Could not save match progress: " + exception.getMessage(),
                        "Storage Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void stopMatchThread() {
        if (progressThread != null) {
            progressThread.interrupt();
            progressThread = null;
        }
    }
}
