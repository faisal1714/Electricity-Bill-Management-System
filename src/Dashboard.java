package ui;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {
    private String username;

    public Dashboard(String username) {
        this.username = username;

        setTitle("Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(welcomeLabel);

        JButton manageCustomersBtn = new JButton("Manage Customers");
        manageCustomersBtn.addActionListener(e -> new ManageCustomerUI());
        panel.add(manageCustomersBtn);

        JButton manageBillsBtn = new JButton("Manage Bills");
        manageBillsBtn.addActionListener(e -> new ManageBillsUI());
        panel.add(manageBillsBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginUI();
        });
        panel.add(logoutBtn);

        add(panel);
        setVisible(true);
    }
}
