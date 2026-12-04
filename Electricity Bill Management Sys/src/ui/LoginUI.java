package ui;
import dao.UserDAO;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JCheckBox showPassword;

    public LoginUI() {
        setTitle("Electricity Bill Management Login");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Background panel
        JPanel backgroundPanel = new JPanel() {
            private Image bgImage = new ImageIcon("resources/backgrounds/loginbg.jpg").getImage();
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(null);

        // Glass login box
        JPanel loginBox = new JPanel();
        loginBox.setLayout(null);
        loginBox.setBounds(100, 60, 300, 200);
        loginBox.setBackground(new Color(255, 255, 255, 180)); // white with opacity
        loginBox.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        backgroundPanel.add(loginBox);

        JLabel title = new JLabel("  Login");
        title.setFont(new Font("Snap ITC", Font.BOLD, 20));
        title.setBounds(110, 10, 100, 30);
        loginBox.add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(20, 50, 80, 25);
        loginBox.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(100, 50, 170, 25);
        loginBox.add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(20, 90, 80, 25);
        loginBox.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(100, 90, 170, 25);
        loginBox.add(passwordField);

        showPassword = new JCheckBox("Show");
        showPassword.setBounds(100, 115, 70, 20);
        showPassword.setOpaque(false);
        loginBox.add(showPassword);
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        loginButton = new JButton("Login");
        loginButton.setBounds(100, 150, 100, 30);
        loginButton.setFocusPainted(false);
        loginButton.setBackground(new Color(30, 144, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorder(BorderFactory.createEmptyBorder());

        // Hover effect
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                loginButton.setBackground(new Color(0, 191, 255));
            }

            public void mouseExited(MouseEvent evt) {
                loginButton.setBackground(new Color(30, 144, 255));
            }
        });

        loginBox.add(loginButton);

        // Login logic
        loginButton.addActionListener(e -> login());

        // Enter key support
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent ke) {
                if (ke.getKeyCode() == KeyEvent.VK_ENTER) {
                    login();
                }
            }
        });

        add(backgroundPanel);
        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password cannot be empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(username, password);

        if (user != null) {
            JOptionPane.showMessageDialog(this, "Welcome " + user.getUsername() + "!");
            dispose();
            new Dashboard(user.getUsername());
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

}
