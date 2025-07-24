package ui;

import database.DBConnection;
import util.PDFExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class ManageBillsUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JLabel totalPaidLabel, totalUnpaidLabel, totalUnitsLabel;

    public ManageBillsUI() {
        setTitle("Manage Bills");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // 🌆 Background setup
        ImageIcon bgIcon = new ImageIcon("resources/backgrounds/managebill2.jpg");
        BackgroundPanel bgPanel = new BackgroundPanel(bgIcon.getImage());
        bgPanel.setLayout(new BorderLayout());

        // 📊 Table setup
        model = new DefaultTableModel(new String[]{"Bill ID", "Customer ID", "Amount", "Units", "Month", "Paid"}, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        table.setForeground(Color.DARK_GRAY);
        table.setBackground(new Color(255, 255, 255, 0)); // semi-transparent background
        ((DefaultTableCellRenderer) table.getDefaultRenderer(Object.class)).setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        bgPanel.add(scrollPane, BorderLayout.CENTER);

        // 📦 Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        summaryPanel.setOpaque(false);

        Font summaryFont = new Font("Segoe UI", Font.BOLD, 14);
        totalPaidLabel = new JLabel("Total Paid: 0 BDT");
        totalUnpaidLabel = new JLabel("Total Unpaid: 0 BDT");
        totalUnitsLabel = new JLabel("Total Units: 0");

        totalPaidLabel.setFont(summaryFont);
        totalUnpaidLabel.setFont(summaryFont);
        totalUnitsLabel.setFont(summaryFont);

        summaryPanel.add(totalPaidLabel);
        summaryPanel.add(totalUnpaidLabel);
        summaryPanel.add(totalUnitsLabel);

        bgPanel.add(summaryPanel, BorderLayout.NORTH);

        // 📥 Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);

        JButton addBillButton = createStyledButton("Add Bill", new Color(91, 203, 108));
        JButton exportPDFButton = createStyledButton("Export to PDF", new Color(70, 146, 234));
        JButton backButton = createStyledButton("Back to Dashboard", new Color(238, 72, 72));

        addBillButton.addActionListener(e -> addBill());
        exportPDFButton.addActionListener(e -> exportSelectedBillToPDF());
        backButton.addActionListener(e -> {
            dispose();
            new Dashboard("admin");
        });

        buttonPanel.add(addBillButton);
        buttonPanel.add(exportPDFButton);
        buttonPanel.add(backButton);

        bgPanel.add(buttonPanel, BorderLayout.SOUTH);

        loadBills();
        add(bgPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    private void loadBills() {
        model.setRowCount(0);
        double totalPaid = 0;
        double totalUnpaid = 0;
        int totalUnits = 0;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM bills";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                String billId = rs.getString("bill_id");
                String customerId = rs.getString("customer_id");
                double amount = rs.getDouble("amount");
                int units = rs.getInt("units");
                int month = rs.getInt("month");
                boolean paid = rs.getBoolean("paid");

                row.add(billId);
                row.add(customerId);
                row.add(amount);
                row.add(units);
                row.add(month);
                row.add(paid ? "Paid" : "Unpaid");

                model.addRow(row);

                totalUnits += units;
                if (paid) totalPaid += amount;
                else totalUnpaid += amount;
            }

            totalPaidLabel.setText("Total Paid: " + totalPaid + " BDT");
            totalUnpaidLabel.setText("Total Unpaid: " + totalUnpaid + " BDT");
            totalUnitsLabel.setText("Total Units: " + totalUnits);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading bills: " + e.getMessage());
        }
    }

    private void addBill() {
        JTextField billIdField = new JTextField();
        JTextField customerIdField = new JTextField();
        JTextField unitField = new JTextField();
        JTextField monthField = new JTextField();
        JCheckBox paidBox = new JCheckBox("Paid");

        Object[] fields = {
                "Bill ID:", billIdField,
                "Customer ID:", customerIdField,
                "Units:", unitField,
                "Month:", monthField,
                paidBox
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add New Bill", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String billId = billIdField.getText().trim();
                String customerId = customerIdField.getText().trim();
                int units = Integer.parseInt(unitField.getText().trim());
                int month = Integer.parseInt(monthField.getText().trim());
                boolean paid = paidBox.isSelected();

                if (billId.isEmpty() || customerId.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Bill ID and Customer ID cannot be empty!");
                    return;
                }

                double baseRate = 15;
                double extraRate = 0;
                if (units > 300) extraRate = 15;
                else if (units > 200) extraRate = 10;
                else if (units > 100) extraRate = 5;

                double amount = units * (baseRate + extraRate);

                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "INSERT INTO bills (bill_id, customer_id, amount, units, month, paid) VALUES (?, ?, ?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, billId);
                    stmt.setString(2, customerId);
                    stmt.setDouble(3, amount);
                    stmt.setInt(4, units);
                    stmt.setInt(5, month);
                    stmt.setBoolean(6, paid);
                    stmt.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Bill added successfully! Amount: " + amount + " BDT");
                    loadBills();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Enter valid numbers for Units and Month.");
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(this, "Database error: " + sqle.getMessage());
            }
        }
    }

    private void exportSelectedBillToPDF() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill to export.");
            return;
        }

        String billId = model.getValueAt(row, 0).toString();
        String customerId = model.getValueAt(row, 1).toString();
        double amount = Double.parseDouble(model.getValueAt(row, 2).toString());
        int units = Integer.parseInt(model.getValueAt(row, 3).toString());
        int month = Integer.parseInt(model.getValueAt(row, 4).toString());
        String paidStatus = model.getValueAt(row, 5).toString();

        PDFExporter.exportBill(billId, customerId, amount, units, month, paidStatus);
        JOptionPane.showMessageDialog(this, "PDF exported successfully!");
    }

    // 🌄 Custom panel for background image
    static class BackgroundPanel extends JPanel {
        private final Image backgroundImage;

        public BackgroundPanel(Image image) {
            this.backgroundImage = image;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
