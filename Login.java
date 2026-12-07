import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.Console;

public class Login extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public Login() {

        setTitle("College Canteen Management System");
        setSize(850, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Color navy = new Color(25, 55, 85);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Left panel
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(navy);
        leftPanel.setPreferredSize(new Dimension(310, 480));

        JLabel title = new JLabel(
                "<html><center>COLLEGE CANTEEN<br>" +
                        "<br>Management System</center></html>");

        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(Color.WHITE);

        leftPanel.add(title);

        // Right panel
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(
                rightPanel, BoxLayout.Y_AXIS));

        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(
                new EmptyBorder(40, 55, 30, 55));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(navy);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("Username");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameField.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginButton = new JButton("LOGIN");
        loginButton.setBackground(navy);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton clearButton = new JButton("Clear");
        JButton exitButton = new JButton("Exit");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 35));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        // Add components
        rightPanel.add(heading);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(subtitle);
        rightPanel.add(Box.createVerticalStrut(25));

        rightPanel.add(userLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(usernameField);
        rightPanel.add(Box.createVerticalStrut(15));

        rightPanel.add(passLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(passwordField);
        rightPanel.add(Box.createVerticalStrut(20));

        rightPanel.add(loginButton);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(buttonPanel);

        // Button events
        loginButton.addActionListener(e -> checkLogin());

        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
            usernameField.requestFocus();
        });

        exitButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Do you want to exit?",
                    "Exit Application",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        getRootPane().setDefaultButton(loginButton);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    // Database login validation
    private void checkLogin() {

        if (!loginButton.isEnabled()) {
            return;
        }

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        // Check empty fields
        if (username.isEmpty() || password.length == 0) {

            Arrays.fill(password, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password.",
                    "Empty Fields",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("VERIFYING...");
        usernameField.setEnabled(false);
        passwordField.setEnabled(false);

        // Verify login in background
        SwingWorker<Boolean, Void> worker =
                new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                try {
                    return Authentication.authenticate(
                            username, password);

                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {

                try {

                    boolean validLogin = get();

                    if (validLogin) {

                        JOptionPane.showMessageDialog(
                                Login.this,
                                "Login Successful! Welcome Admin.");

                        Dashboard dashboard = new Dashboard();
                        dashboard.setVisible(true);

                        dispose();

                    } else {

                        JOptionPane.showMessageDialog(
                                Login.this,
                                "Invalid username or password.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE);

                        passwordField.setText("");
                    }

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                            Login.this,
                            "Unable to verify login. Please check database connection.",
                            "Login Error",
                            JOptionPane.ERROR_MESSAGE);

                    e.printStackTrace();

                } finally {

                    loginButton.setEnabled(true);
                    loginButton.setText("LOGIN");
                    usernameField.setEnabled(true);
                    passwordField.setEnabled(true);
                    passwordField.requestFocus();
                }
            }
        };

        worker.execute();
    }
}

class Authentication {

    public static boolean authenticate(
            String username, char[] password)
            throws Exception {

        String sql = "SELECT password_hash FROM users "
                + "WHERE username = ? AND role = 'Admin'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash =
                            rs.getString("password_hash");

                    return PasswordUtil.verifyPassword(
                            password, storedHash);
                }
            }
        }

        return false;
    }
}

class PasswordUtil {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;

    public static String hashPassword(char[] password)
            throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(
            char[] password, String storedPassword)
            throws Exception {

        String[] parts = storedPassword.split(":");

        if (parts.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] storedHash = Base64.getDecoder().decode(parts[1]);

        byte[] newHash = generateHash(password, salt);

        return MessageDigest.isEqual(storedHash, newHash);
    }

    private static byte[] generateHash(
            char[] password, byte[] salt)
            throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, ITERATIONS, KEY_LENGTH);

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }
}

class CreateAdmin {

    public static void main(String[] args) {

        Console console = System.console();

        if (console == null) {
            System.out.println("Please run from terminal.");
            return;
        }

        char[] password = console.readPassword(
                "Enter new Admin Password: ");

        if (password == null || password.length < 8) {
            System.out.println("Use at least 8 characters.");
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            return;
        }

        String sql = "INSERT INTO users "
                + "(username, password_hash, full_name, role) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            ps.setString(1, "admin");
            ps.setString(2, hashedPassword);
            ps.setString(3, "Canteen Administrator");
            ps.setString(4, "Admin");

            ps.executeUpdate();

            System.out.println("Admin Account Created Successfully!");
            System.out.println("Username: admin");

        } catch (Exception e) {

            System.out.println("Admin Creation Failed!");
            System.out.println(e.getMessage());

        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
