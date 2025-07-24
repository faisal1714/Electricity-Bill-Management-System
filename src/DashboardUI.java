package ui;

import javax.swing.*;
import java.awt.*;

public class DashboardUI extends JFrame {
    public DashboardUI(String username) {
        setTitle("Dashboard");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setContentPane(new JLabel(new ImageIcon("resources/dashboard_bg.jpg")));
        setLayout(null);

        JLabel welcomeLabel = new JLabel("Welcome, " + username);
        welcomeLabel.setBounds(30, 30, 300, 30);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        add(welcomeLabel);

        JButton customerBtn = new JButton("Manage Customers");
        customerBtn.setBounds(50, 100, 200, 40);
        styleButton(customerBtn);
        add(customerBtn);

        JButton billBtn = new JButton("Manage Bills");
        billBtn.setBounds(50, 160, 200, 40);
        styleButton(billBtn);
        add(billBtn);

        setVisible(true);
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(0, 102, 204));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBorder(BorderFactory.createEmptyBorder());
    }
}
