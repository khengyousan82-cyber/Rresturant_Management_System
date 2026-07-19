package view.login;

import dao.UserDAO;
import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.User;
import utils.Session;
import view.admin.AdminDashboard;

/** White-first sign-in screen for all restaurant roles. */
public class LoginForm extends JFrame {
    static final Color CANVAS = new Color(247, 248, 250);
    static final Color CARD = Color.WHITE;
    static final Color TEXT = new Color(36, 43, 51);
    static final Color MUTED = new Color(105, 117, 132);
    static final Color LINE = new Color(224, 228, 233);
    static final Color ORANGE = new Color(255, 101, 55);
    private final JTextField email = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final char passwordEcho = password.getEchoChar();

    public LoginForm() {
        super("VelocityPOS - Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620); setMinimumSize(new Dimension(780, 540)); setLocationRelativeTo(null);
        setContentPane(content());
    }

    private JPanel content() {
        JPanel root = new JPanel(new GridBagLayout()); root.setBackground(CANVAS);
        JPanel card = new JPanel(new GridBagLayout()); card.setBackground(CARD);
        card.setPreferredSize(new Dimension(430, 410));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(34, 42, 34, 42)));
        GridBagConstraints c = constraints(); c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0; card.add(label("VELOCITY", 25, Font.BOLD, ORANGE), c);
        c.gridy++; c.insets = new Insets(5, 0, 25, 0); card.add(label("Restaurant Management", 13, Font.PLAIN, MUTED), c);
        c.gridy++; c.insets = new Insets(0, 0, 7, 0); card.add(label("Welcome back", 24, Font.BOLD, TEXT), c);
        c.gridy++; c.insets = new Insets(0, 0, 24, 0); card.add(label("Sign in to continue to your workspace.", 12, Font.PLAIN, MUTED), c);
        c.gridy++; c.insets = new Insets(0, 0, 6, 0); card.add(label("Email address", 12, Font.BOLD, TEXT), c);
        c.gridy++; c.insets = new Insets(0, 0, 17, 0); card.add(field(email), c);
        c.gridy++; c.insets = new Insets(0, 0, 6, 0); card.add(label("Password", 12, Font.BOLD, TEXT), c);
        c.gridy++; c.insets = new Insets(0, 0, 5, 0); card.add(field(password), c);
        JCheckBox showPassword = new JCheckBox("Show password"); showPassword.setOpaque(false); showPassword.setFont(new Font("SansSerif", Font.PLAIN, 12)); showPassword.setForeground(MUTED);
        showPassword.addActionListener(e -> password.setEchoChar(showPassword.isSelected() ? (char) 0 : passwordEcho));
        c.gridy++; c.insets = new Insets(0, 0, 18, 0); card.add(showPassword, c);
        JButton signIn = button("Sign in"); signIn.addActionListener(e -> signIn());
        c.gridy++; c.insets = new Insets(0, 0, 14, 0); card.add(signIn, c);
        root.add(card); return root;
    }

    private void signIn() {
        String address = email.getText().trim(); String secret = new String(password.getPassword());
        if (address.isEmpty() || secret.isEmpty()) { error("Enter your email address and password."); return; }
        User user;
        try { user = UserDAO.authenticate(address, secret); }
        catch (IllegalStateException ex) { error(ex.getMessage()); return; }
        if (user == null) { error("Email address or password is incorrect."); return; }
        JFrame dashboard;
        try { dashboard = dashboardForRole(user.getRole()); }
        catch (RuntimeException ex) { error("Unable to open the dashboard: " + ex.getMessage()); return; }
        if (dashboard == null) { error("This account has an invalid role: " + user.getRole()); return; }
        Session.signIn(user);
        dashboard.setVisible(true);
        dispose();
    }

    /** Routes authenticated accounts by role, including role names from older databases. */
    private JFrame dashboardForRole(String role) {
        String normalized = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "admin", "administrator", "2" -> new AdminDashboard();
            case "1", "seller" -> optionalDashboard("view.seller.SellerForm");
            case "0", "customer" -> optionalDashboard("view.customer.CustomerDashboard");
            default -> null;
        };
    }

    /** Keeps role routing compatible when optional customer screens are not part of a build. */
    private JFrame optionalDashboard(String className) {
        try { return (JFrame) Class.forName(className).getDeclaredConstructor().newInstance(); }
        catch (ReflectiveOperationException ex) { return null; }
    }

    static GridBagConstraints constraints() { GridBagConstraints c = new GridBagConstraints(); c.gridx = 0; c.weightx = 1; c.anchor = GridBagConstraints.WEST; return c; }
    static JLabel label(String text, int size, int style, Color color) { JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", style, size)); l.setForeground(color); return l; }
    static JComponent field(JTextField input) { input.setFont(new Font("SansSerif", Font.PLAIN, 14)); input.setForeground(TEXT); input.setPreferredSize(new Dimension(330, 42)); input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(0, 11, 0, 11))); return input; }
    static JButton button(String text) { JButton b = new JButton(text); b.setBackground(ORANGE); b.setForeground(Color.BLACK); b.setFont(new Font("SansSerif", Font.BOLD, 13)); b.setFocusPainted(false); b.setBorder(new EmptyBorder(13, 18, 13, 18)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b; }
    private void error(String message) { JOptionPane.showMessageDialog(this, message, "Sign in", JOptionPane.WARNING_MESSAGE); }
}
