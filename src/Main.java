import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.login.LoginForm;
import view.login.Register;

/** Starts the Restaurant Management desktop application. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The application still works with Swing's default look and feel.
            }
            LoginForm loginForm = new LoginForm();
            new Register(loginForm).setVisible(true);
        });
    }
}
