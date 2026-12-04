package ui;

import database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class CustomerBillsUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private String customerId;

    public CustomerBillsUI(String customerId) {
        this.customerId = customerId;

        setTitle("Bills for Customer ID: " + customerId);
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"Bill ID", "Amount", "Units", "Month", "Paid"}, 0);
        table = new JTable(model);
        table.setOpaque(false);
        ((DefaultTableCellRenderer) table.getDefaultRenderer(Object.class)).setOpaque(false);
        table.setForeground(Color.BLACK);
        table.setFont(new Font("Times New Roman", Font.BOLD, 14));
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Bills"));
        add(scrollPane, BorderLayout.CENTER);

        loadBills();
        setVisible(true);
    }

    private void loadBills() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM bills WHERE customer_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("bill_id"));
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
}
