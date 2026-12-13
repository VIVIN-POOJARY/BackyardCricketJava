import java.io.IOException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import service.UserService;
import ui.AppFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                useSystemLookAndFeel();
                try {
                    UserService userService = new UserService();
                    AppFrame frame = new AppFrame(userService);
                    frame.setVisible(true);
                } catch (IOException exception) {
                    javax.swing.JOptionPane.showMessageDialog(
                            null, "Could not load saved accounts: "
                                    + exception.getMessage(),
                            "Startup Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException exception) {
            // Use Swing's default look and feel.
        } catch (InstantiationException exception) {
            // Use Swing's default look and feel.
        } catch (IllegalAccessException exception) {
            // Use Swing's default look and feel.
        } catch (UnsupportedLookAndFeelException exception) {
            // Use Swing's default look and feel.
        }
    }
}
