import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class BillPayment {

    public boolean markBillAsPaid(String billId) {
        String sql = "UPDATE bills SET paid = TRUE WHERE bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, billId);
            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
