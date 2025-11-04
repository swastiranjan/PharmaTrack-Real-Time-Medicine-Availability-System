package data;

import java.sql.*;
import app.DBUtil;
import javax.swing.JOptionPane;

public class InventoryManager {

    // Get or insert pharmacy, return pharmacy_id
    public static int getPharmacyId(Connection conn, String pharmacyName) throws SQLException {
        String select = "SELECT pharmacy_id FROM pharmacy WHERE name = ?";
        try (PreparedStatement pst = conn.prepareStatement(select)) {
            pst.setString(1, pharmacyName);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        String insert = "INSERT INTO pharmacy (name) VALUES (?)";
        try (PreparedStatement pst = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, pharmacyName);
            pst.executeUpdate();
            ResultSet keys = pst.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    // Get or insert medicine, return medicine_id
    public static int getMedicineId(Connection conn, String medicineName) throws SQLException {
        String select = "SELECT medicine_id FROM medicine WHERE name = ?";
        try (PreparedStatement pst = conn.prepareStatement(select)) {
            pst.setString(1, medicineName);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        String insert = "INSERT INTO medicine (name) VALUES (?)";
        try (PreparedStatement pst = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, medicineName);
            pst.executeUpdate();
            ResultSet keys = pst.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    // Safely add or update inventory, never duplicates for same pharmacy/medicine
    public static void addOrUpdateMedicineStock(
            String pharmacyName,
            String medicineName,
            double price,
            int quantity,
            String stockStatus,
            String expiry // Must be yyyy-MM-dd
    ) {
        try (Connection conn = DBUtil.getConnection()) {
            int pharmacyId = getPharmacyId(conn, pharmacyName);
            int medicineId = getMedicineId(conn, medicineName);

            // Check and update existing, or insert new
            String selectInv = "SELECT inventory_id FROM inventory WHERE pharmacy_id=? AND medicine_id=?";
            try (PreparedStatement pst = conn.prepareStatement(selectInv)) {
                pst.setInt(1, pharmacyId);
                pst.setInt(2, medicineId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    // Record exists, UPDATE
                    int inventoryId = rs.getInt(1);
                    String updateInv = "UPDATE inventory SET price=?, quantity=?, stock_status=?, expiry=? WHERE inventory_id=?";
                    try (PreparedStatement upst = conn.prepareStatement(updateInv)) {
                        upst.setDouble(1, price);
                        upst.setInt(2, quantity);
                        upst.setString(3, stockStatus);
                        upst.setDate(4, java.sql.Date.valueOf(expiry));
                        upst.setInt(5, inventoryId);
                        upst.executeUpdate();
                    }
                } else {
                    // No record, INSERT
                    String insertInv = "INSERT INTO inventory (pharmacy_id, medicine_id, price, quantity, stock_status, expiry) VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ipst = conn.prepareStatement(insertInv)) {
                        ipst.setInt(1, pharmacyId);
                        ipst.setInt(2, medicineId);
                        ipst.setDouble(3, price);
                        ipst.setInt(4, quantity);
                        ipst.setString(5, stockStatus);
                        ipst.setDate(6, java.sql.Date.valueOf(expiry));
                        ipst.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error updating inventory: " + e.getMessage());
            e.printStackTrace();
        }
    }
}