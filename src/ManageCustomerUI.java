package ui;

import database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class ManageCustomerUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JButton addButton, backButton;

    public ManageCustomerUI() {
        setTitle("Manage Customers");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"Customer ID", "Name", "Address", "Email"}, 0);
        table = new JTable(model);
        loadCustomers();

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        addButton = new JButton("Add Customer");
        addButton.addActionListener(e -> addCustomer());

        backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            dispose();
            new Dashboard("admin");
        });

        buttonPanel.add(addButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadCustomers() {
        model.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM customers";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("customer_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("address"));
                row.add(rs.getString("email"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage());
        }
    }

    private void addCustomer() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField emailField = new JTextField();

        Object[] fields = {
                "Customer ID:", idField,
                "Name:", nameField,
                "Address:", addressField,
                "Email:", emailField
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add New Customer", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer ID and Name cannot be empty!");
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "INSERT INTO customers (customer_id, name, address, email) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, id);
                stmt.setString(2, name);
                stmt.setString(3, address);
                stmt.setString(4, email);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer added successfully!");
                loadCustomers();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }
}
