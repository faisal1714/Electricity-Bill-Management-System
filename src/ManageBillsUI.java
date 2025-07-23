package ui;

import database.DBConnection;
import utils.ExportPDF;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class ManageBillsUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JButton backButton, addBillButton, exportPDFButton;

    public ManageBillsUI() {
        setTitle("Manage Bills");
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"Bill ID", "Customer ID", "Amount", "Units", "Month", "Paid"}, 0);
        table = new JTable(model);
        loadBills();

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        addBillButton = new JButton("Add Bill");
        addBillButton.addActionListener(e -> addBill());

        exportPDFButton = new JButton("Export Selected Bill to PDF");
        exportPDFButton.addActionListener(e -> exportSelectedBillToPDF());

        backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            dispose();
            new Dashboard("admin");
        });

        buttonPanel.add(addBillButton);
        buttonPanel.add(exportPDFButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadBills() {
        model.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM bills";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("bill_id"));
                row.add(rs.getString("customer_id"));
                row.add(rs.getDouble("amount"));
                row.add(rs.getInt("units"));
                row.add(rs.getInt("month"));
                row.add(rs.getBoolean("paid") ? "Paid" : "Unpaid");

                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading bills: " + e.getMessage());
        }
    }

    private void addBill() {
        JTextField billIdField = new JTextField();
        JTextField customerIdField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField unitField = new JTextField();
        JTextField monthField = new JTextField();
        JCheckBox paidBox = new JCheckBox("Paid");

        Object[] fields = {
                "Bill ID:", billIdField,
                "Customer ID:", customerIdField,
                "Amount:", amountField,
                "Units:", unitField,
                "Month:", monthField,
                paidBox
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add New Bill", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String billId = billIdField.getText().trim();
                String customerId = customerIdField.getText().trim();
                double amount = Double.parseDouble(amountField.getText().trim());
                int units = Integer.parseInt(unitField.getText().trim());
                int month = Integer.parseInt(monthField.getText().trim());
                boolean paid = paidBox.isSelected();

                if (billId.isEmpty() || customerId.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Bill ID and Customer ID cannot be empty!");
                    return;
                }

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

                    JOptionPane.showMessageDialog(this, "Bill added successfully!");
                    loadBills();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for amount, units, and month.");
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(this, "Database error: " + sqle.getMessage());
            }
        }
    }

    private void exportSelectedBillToPDF() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill to export.");
            return;
        }

        String billId = model.getValueAt(selectedRow, 0).toString();
        String customerId = model.getValueAt(selectedRow, 1).toString();
        double amount = Double.parseDouble(model.getValueAt(selectedRow, 2).toString());
        int units = Integer.parseInt(model.getValueAt(selectedRow, 3).toString());
        int month = Integer.parseInt(model.getValueAt(selectedRow, 4).toString());
        boolean paid = model.getValueAt(selectedRow, 5).toString().equalsIgnoreCase("Paid");

        ExportPDF.exportBillToPDF(billId, customerId, amount, units, month, paid);

        JOptionPane.showMessageDialog(this, "PDF exported successfully!");
    }
}
