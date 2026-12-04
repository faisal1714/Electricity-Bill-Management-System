package ui;

import database.DBConnection;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.Vector;

public class ManageCustomerUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, viewBillsButton, backButton;
    private Image backgroundImage;

    public ManageCustomerUI() {
        setTitle("Manage Customers");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        backgroundImage = new ImageIcon("resources/backgrounds/managecus.png").getImage();

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }; 
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        // Model & table setup
        model = new DefaultTableModel(new String[]{"Customer ID", "Name", "Address", "Email", "Phone"}, 0);
        table = new JTable(model);
        table.setOpaque(false);
        ((DefaultTableCellRenderer) table.getDefaultRenderer(Object.class)).setOpaque(false);
        table.setForeground(Color.BLACK);
        table.setFont(new Font("Times New Roman", Font.BOLD, 14));
        table.setRowHeight(25);

        // Sorter + Search field setup
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Customer List"));

        backgroundPanel.add(scrollPane, BorderLayout.CENTER);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search: "));
        searchField = new JTextField(20);
        searchPanel.add(searchField);

        backgroundPanel.add(searchPanel, BorderLayout.NORTH);

        // Listen to search input for filtering
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { filter(); }

            @Override
            public void removeUpdate(DocumentEvent e) { filter(); }

            @Override
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);

        addButton = new JButton("Add Customer");
        editButton = new JButton("Edit Customer");
        deleteButton = new JButton("Delete Customer");
        viewBillsButton = new JButton("View Customer Bills");
        backButton = new JButton("Back to Dashboard");

        styleButton(addButton, new Color(91, 203, 108));
        styleButton(editButton, new Color(70, 146, 234));
        styleButton(deleteButton, new Color(238, 72, 72));
        styleButton(viewBillsButton, new Color(255, 165, 0));
        styleButton(backButton, new Color(238, 72, 72));

        addButton.addActionListener(e -> addCustomer());
        editButton.addActionListener(e -> editCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        viewBillsButton.addActionListener(e -> viewCustomerBills());
        backButton.addActionListener(e -> {
            dispose();
            new Dashboard("admin");
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewBillsButton);
        buttonPanel.add(backButton);

        backgroundPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Double click row to edit
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editCustomer();
                }
            }
        });

        loadCustomers();
        setVisible(true);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setFocusPainted(false);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(160, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void loadCustomers() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM customers ORDER BY CAST(customer_id AS UNSIGNED)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("customer_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("address"));
                row.add(rs.getString("email"));
                row.add(rs.getString("phone"));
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
        JTextField phoneField = new JTextField();

        Object[] fields = {
                "Customer ID:", idField,
                "Name:", nameField,
                "Address:", addressField,
                "Email:", emailField,
                "Phone:", phoneField
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add New Customer", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer ID and Name cannot be empty!");
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "INSERT INTO customers (customer_id, name, address, email, phone) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, id);
                stmt.setString(2, name);
                stmt.setString(3, address);
                stmt.setString(4, email);
                stmt.setString(5, phone);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer added successfully!");
                loadCustomers();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }

    private void editCustomer() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);

        Object idObj = model.getValueAt(modelRow, 0);
        String id = (idObj != null) ? idObj.toString() : "";

        Object nameObj = model.getValueAt(modelRow, 1);
        JTextField nameField = new JTextField(nameObj != null ? nameObj.toString() : "");

        Object addressObj = model.getValueAt(modelRow, 2);
        JTextField addressField = new JTextField(addressObj != null ? addressObj.toString() : "");

        Object emailObj = model.getValueAt(modelRow, 3);
        JTextField emailField = new JTextField(emailObj != null ? emailObj.toString() : "");

        Object phoneObj = model.getValueAt(modelRow, 4);
        JTextField phoneField = new JTextField(phoneObj != null ? phoneObj.toString() : "");

        Object[] fields = {
                "Name:", nameField,
                "Address:", addressField,
                "Email:", emailField,
                "Phone:", phoneField
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Edit Customer ID: " + id, JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty!");
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "UPDATE customers SET name = ?, address = ?, email = ?, phone = ? WHERE customer_id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, name);
                stmt.setString(2, address);
                stmt.setString(3, email);
                stmt.setString(4, phone);
                stmt.setString(5, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer updated successfully!");
                loadCustomers();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }

    private void deleteCustomer() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);

        Object idObj = model.getValueAt(modelRow, 0);
        String id = (idObj != null) ? idObj.toString() : "";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Customer ID: " + id + " ?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                String sql = "DELETE FROM customers WHERE customer_id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, id);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
                loadCustomers();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }

    private void viewCustomerBills() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to view bills.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);

        Object idObj = model.getValueAt(modelRow, 0);
        String customerId = (idObj != null) ? idObj.toString() : "";

        // Open new window for customer's bills
        new CustomerBillsUI(customerId);
    }
}
