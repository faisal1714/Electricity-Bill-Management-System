import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    public boolean addBill(Bill bill) {
        String sql = "INSERT INTO bills (bill_id, customer_id, month, units, amount, paid) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bill.getBillId());
            stmt.setString(2, bill.getCustomerId());
            stmt.setString(3, bill.getMonth());
            stmt.setInt(4, bill.getUnits());
            stmt.setDouble(5, bill.getAmount());
            stmt.setBoolean(6, bill.isPaid());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Bill> getBillsByCustomer(String customerId) {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM bills WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Bill bill = new Bill(
                        rs.getString("bill_id"),
                        rs.getString("customer_id"),
                        rs.getString("month"),
                        rs.getInt("units"),
                        rs.getDouble("amount"),
                        rs.getBoolean("paid")
                );
                bills.add(bill);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return bills;
    }
}
