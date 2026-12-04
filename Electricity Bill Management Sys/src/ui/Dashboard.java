package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Dashboard extends JFrame {
    private String username;

    public Dashboard(String username) {
        this.username = username;

        setTitle("Dashboard");
        setSize(600, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Load background image
        ImageIcon bgIcon = new ImageIcon("resources/backgrounds/dash.jpg");  // Change this path to your image location
        BackgroundPanel bgPanel = new BackgroundPanel(bgIcon.getImage());

        // Add components on top
        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Stencil", Font.BOLD, 28));
        welcomeLabel.setForeground(Color.BLACK);
        welcomeLabel.setOpaque(false);

        JButton manageCustomersBtn = createButton("Manage Customers", new Color(96, 149, 241));
        manageCustomersBtn.addActionListener(e -> new ManageCustomerUI());

        JButton manageBillsBtn = createButton("Manage Bills", new Color(4, 245, 130));
        manageBillsBtn.addActionListener(e -> new ManageBillsUI());

        JButton logoutBtn = createButton("Logout", new Color(245, 66, 66));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginUI();
        });

        // Use a vertical Box layout with some spacing
        Box box = Box.createVerticalBox();
        box.setOpaque(false);
        box.add(Box.createVerticalStrut(30));
        box.add(welcomeLabel);
        box.add(Box.createVerticalStrut(40));
        box.add(manageCustomersBtn);
        box.add(Box.createVerticalStrut(20));
        box.add(manageBillsBtn);
        box.add(Box.createVerticalStrut(20));
        box.add(logoutBtn);

        // Center the box horizontally
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new GridBagLayout());
        container.add(box);

        bgPanel.setLayout(new BorderLayout());
        bgPanel.add(container, BorderLayout.CENTER);

        add(bgPanel);
        setVisible(true);
    }

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 20));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));

        Dimension fixedSize = new Dimension(300, 50);
        button.setMinimumSize(fixedSize);
        button.setPreferredSize(fixedSize);
        button.setMaximumSize(fixedSize);  // This line is the key!

        // Hover effect: darken color on hover
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }


    // Inner class for background panel
    private static class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(Image image) {
            this.backgroundImage = image;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Stretch the image to fill panel
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
