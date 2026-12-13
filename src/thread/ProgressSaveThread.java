package thread;

import java.io.IOException;

import model.Match;
import storage.MatchStorage;

public class ProgressSaveThread extends Thread {
    private static final long SAVE_INTERVAL_MILLISECONDS = 10000;

    private String username;
    private Match match;
    private MatchStorage storage;

    public ProgressSaveThread(String username, Match match, MatchStorage storage) {
        this.username = username;
        this.match = match;
        this.storage = storage;
    }

    public void run() {
        while (!isInterrupted() && !match.isComplete()) {
            try {
                Thread.sleep(SAVE_INTERVAL_MILLISECONDS);
            } catch (InterruptedException exception) {
                interrupt();
                break;
            }

            if (!isInterrupted() && !match.isComplete()) {
                try {
                    storage.saveProgress(username, match);
                    System.out.println("Match progress autosaved to match_progress.txt.");
                } catch (IOException exception) {
                    System.err.println("Could not autosave match progress: "
                            + exception.getMessage());
                }
            }
        }
    }
}
