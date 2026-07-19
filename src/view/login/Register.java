package view.login;

import dao.UserDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.User;

/** Account creation screen; successful registration returns directly to login. */
public class Register extends JFrame {
    private final LoginForm login;
    private final JTextField name = new JTextField();
    private final JTextField email = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();

    public Register(LoginForm login) {
        super("VelocityPOS - Create account"); this.login = login;
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(960, 700); setMinimumSize(new Dimension(780, 600)); setLocationRelativeTo(null); setContentPane(content());
        addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosing(java.awt.event.WindowEvent e) { goToLogin(); } });
    }

    private JPanel content() {
        JPanel root = new JPanel(new GridBagLayout()); root.setBackground(LoginForm.CANVAS);
        JPanel card = new JPanel(new GridBagLayout()); card.setBackground(LoginForm.CARD); card.setPreferredSize(new Dimension(430, 500));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LoginForm.LINE), new EmptyBorder(30, 42, 30, 42)));
        GridBagConstraints c = LoginForm.constraints(); c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0; card.add(LoginForm.label("VELOCITY", 24, Font.BOLD, LoginForm.ORANGE), c);
        c.gridy++; c.insets = new Insets(5, 0, 19, 0); card.add(LoginForm.label("Create your restaurant account", 13, Font.PLAIN, LoginForm.MUTED), c);
        addInput(card, c, "Full name", name, 2); addInput(card, c, "Email address", email, 4); addInput(card, c, "Password", password, 6); addInput(card, c, "Confirm password", confirm, 8);
        JButton create = LoginForm.button("Create account"); create.addActionListener(e -> register()); c.gridy = 10; c.insets = new Insets(8, 0, 10, 0); card.add(create, c);
        JButton back = new JButton("Already have an account? Login"); back.setForeground(LoginForm.ORANGE); back.setFont(new Font("SansSerif", Font.BOLD, 12)); back.setContentAreaFilled(false); back.setBorderPainted(false); back.addActionListener(e -> goToLogin()); c.gridy = 11; c.insets = new Insets(0, 0, 0, 0); c.anchor = GridBagConstraints.CENTER; card.add(back, c);
        root.add(card); return root;
    }

    private void addInput(JPanel card, GridBagConstraints c, String text, JTextField input, int row) {
        c.gridy = row; c.insets = new Insets(0, 0, 5, 0); card.add(LoginForm.label(text, 12, Font.BOLD, LoginForm.TEXT), c);
        c.gridy = row + 1; c.insets = new Insets(0, 0, 12, 0); card.add(LoginForm.field(input), c);
    }
    private void register() {
        String fullName = name.getText().trim(), address = email.getText().trim(), secret = new String(password.getPassword()), repeated = new String(confirm.getPassword());
        if (fullName.isEmpty() || address.isEmpty() || secret.isEmpty()) { error("Complete all fields before creating your account."); return; }
        if (!address.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { error("Enter a valid email address."); return; }
        if (secret.length() < 4) { error("Use a password with at least 4 characters."); return; }
        if (!secret.equals(repeated)) { error("The passwords do not match."); return; }
        boolean created;
        try { created = UserDAO.register(new User(fullName, address, secret, "0")); }
        catch (IllegalStateException ex) { error(ex.getMessage()); return; }
        if (!created) { error("An account already exists for this email address."); return; }
        JOptionPane.showMessageDialog(this, "Account created. You can now sign in.", "Account created", JOptionPane.INFORMATION_MESSAGE);
        login.setVisible(true); login.toFront(); dispose();
    }
    private void goToLogin() { login.setVisible(true); login.toFront(); dispose(); }
    private void error(String message) { JOptionPane.showMessageDialog(this, message, "Create account", JOptionPane.WARNING_MESSAGE); }
}
