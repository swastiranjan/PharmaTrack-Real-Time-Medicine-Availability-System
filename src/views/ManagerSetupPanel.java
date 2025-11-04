package views;
import app.DBUtil;
import java.sql.*;
import app.PharmaTrackApp;
import components.GradientButton;
import components.ThemedComponentFactory;
import data.AppModel;
import data.ManagerData;
import data.Medicine; // Assuming this is used for temporary data model before DB update
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import data.InventoryManager; // You might not need this import here if it's not directly used
import java.awt.event.ActionEvent; // Added for explicit clarity, though 'e' in lambda is fine

public class ManagerSetupPanel extends JPanel {
    private final PharmaTrackApp mainApp;
    private final AppModel model;
    private final ThemedComponentFactory themeFactory;

    // --- NEW FIELD ---
    private final MedicineSearchPanel medicineSearchPanelInstance;

    // UI Components
    private JTextField medNameField, medPriceField, medStockField, medExpiryField;
    private JComboBox<String> medDeliveryStatus;
    private JLabel topUserLabel;

    // --- UPDATED CONSTRUCTOR ---
    public ManagerSetupPanel(PharmaTrackApp mainApp, AppModel model,
                             ThemedComponentFactory themeFactory,
                             MedicineSearchPanel medicineSearchPanelInstance) {
        this.mainApp = mainApp;
        this.model = model;
        this.themeFactory = themeFactory;
        this.medicineSearchPanelInstance = medicineSearchPanelInstance; // Store the instance

        this.setName(PharmaTrackApp.CARD_MANAGER_SETUP);
        this.setLayout(new GridBagLayout());
        buildUI();
    }

    public void updateTopLabel() {
        ManagerData manager = model.getManagerData();
        if (manager != null) {
            topUserLabel.setText("Manager: " + manager.pharmacyName); // Or manager.username
        } else {
            topUserLabel.setText("Manager: (Not logged in)");
        }
    }

    private void buildUI() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(themeFactory.getSubtleColor(), 1, true),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)));
        inner.setMaximumSize(new Dimension(500, 600));
        inner.setPreferredSize(new Dimension(500, 500));
        inner.setAlignmentX(Component.CENTER_ALIGNMENT);

        topUserLabel = new JLabel();
        topUserLabel.setFont(new Font("SF Pro Display", Font.PLAIN, 16));
        topUserLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateTopLabel();
        inner.add(topUserLabel);
        inner.add(Box.createVerticalStrut(10));

        JLabel title = new JLabel("Add New Medicine Stock");
        title.setFont(new Font("SF Pro Display", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(title);
        inner.add(Box.createVerticalStrut(20));

        // Initialize fields using the factory
        medNameField = themeFactory.styledTextField();
        medPriceField = themeFactory.styledTextField();
        medStockField = themeFactory.styledTextField();
        medExpiryField = themeFactory.styledTextField();

        medDeliveryStatus = new JComboBox<>(new String[]{
                "Fast Delivery Possible",
                "Fast Delivery Not Possible",
                "Delivery Partner Not Available"
        });
        medDeliveryStatus.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        medDeliveryStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        medDeliveryStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        medDeliveryStatus.setPreferredSize(new Dimension(400, 40));

        // Use the factory helper to wrap components
        inner.add(themeFactory.createLabeledField("Medicine Name:", medNameField));
        inner.add(themeFactory.createLabeledField("Price (INR):", medPriceField));
        inner.add(themeFactory.createLabeledField("Stock Quantity:", medStockField));
        inner.add(themeFactory.createLabeledField("Expiry Date (YYYY-MM-DD):", medExpiryField));
        inner.add(themeFactory.createLabeledField("Delivery Availability:", medDeliveryStatus));

        inner.add(Box.createVerticalStrut(20));

        JButton addStockBtn = new GradientButton("Add Stock and Continue", new Color(40, 180, 99), new Color(30, 150, 80));
        addStockBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- CORRECTED ACTION LISTENER ---
        addStockBtn.addActionListener(e -> {
            // 1. Execute the medicine entry/DB update logic
            boolean success = finalizeMedicineEntry();

            // 2. If the entry was successful, refresh the search panel instance
            if (success && medicineSearchPanelInstance != null) {
                // The instance variable is the key fix
                medicineSearchPanelInstance.refreshSearchTable("");
            }
        });

        addStockBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        inner.add(addStockBtn);
        inner.add(Box.createVerticalStrut(10));

        JButton backToLogin = new JButton("Back to Login");
        backToLogin.setName("BackToLoginBtn");
        backToLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        backToLogin.addActionListener(e -> {
            model.setManagerData(null); // Clear manager state on back/logout
            mainApp.showCard(PharmaTrackApp.CARD_LOGIN);
        });
        inner.add(backToLogin);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 1;
        this.add(inner, gbc);
    }

    // --- MODIFIED RETURN TYPE FOR finalizeMedicineEntry ---
    // ManagerSetupPanel.java (The core logic method)
    private void ensureManagerPharmacyId() {
        ManagerData manager = model.getManagerData();
        if (manager != null && manager.pharmacyId <= 0 && manager.pharmacyName != null && !manager.pharmacyName.isEmpty()) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT pharmacy_id FROM pharmacy WHERE name = ?";
                try (PreparedStatement pst = conn.prepareStatement(sql)) {
                    pst.setString(1, manager.pharmacyName);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            manager.pharmacyId = rs.getInt("pharmacy_id");
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Could not fetch your pharmacy ID!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean finalizeMedicineEntry() {
        String name = medNameField.getText().trim();

        // --- BASIC INPUT VALIDATION ---
        try {
            double price = Double.parseDouble(medPriceField.getText().trim());
            int qty = Integer.parseInt(medStockField.getText().trim());
            String expiry = medExpiryField.getText().trim();
            ManagerData manager = model.getManagerData();

            if (name.isEmpty() || expiry.isEmpty() || qty <= 0 || price <= 0 || manager == null) {
                JOptionPane.showMessageDialog(this, "Please fill in valid details and ensure manager is logged in.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            // --- ENSURE PHARMACY ID IS SET! ---
            if (manager.pharmacyId <= 0 && manager.pharmacyName != null && !manager.pharmacyName.isEmpty()) {
                try (Connection conn = DBUtil.getConnection()) {
                    String sql = "SELECT pharmacy_id FROM pharmacy WHERE name = ?";
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setString(1, manager.pharmacyName);
                        try (ResultSet rs = pst.executeQuery()) {
                            if (rs.next()) {
                                manager.pharmacyId = rs.getInt("pharmacy_id");
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Could not fetch your pharmacy ID!", "DB Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }

            // --- DATABASE TRANSACTION ---
            try (Connection conn = DBUtil.getConnection()) {
                conn.setAutoCommit(false); // Begin transaction

                // 1. Resolve IDs
                int pharmacyId = manager.pharmacyId;
                if (pharmacyId <= 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Error: Manager's Pharmacy ID is missing or invalid.", "DB Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                int medicineId = ensureMedicineExists(conn, name);

                if (medicineId == -1 || pharmacyId == -1) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Pharmacy or Medicine ID could not be found/created. Check Manager's login status and database names.", "DB Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                String inventorySql = "INSERT INTO inventory (pharmacy_id, medicine_id, price, quantity, expiry) " +
                        "VALUES (?, ?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity), price = VALUES(price), expiry = VALUES(expiry)";

                try (PreparedStatement invPst = conn.prepareStatement(inventorySql)) {
                    invPst.setInt(1, pharmacyId);
                    invPst.setInt(2, medicineId);
                    invPst.setDouble(3, price);
                    invPst.setInt(4, qty);
                    invPst.setString(5, expiry);
                    invPst.executeUpdate();
                }

                conn.commit(); // Success!

                JOptionPane.showMessageDialog(this,
                        "Stock added successfully! '" + name + "' quantity updated by " + qty + ".",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                medNameField.setText("");
                medPriceField.setText("");
                medStockField.setText("");
                medExpiryField.setText("");
                medDeliveryStatus.setSelectedIndex(0);

                return true;

            } catch (SQLException | ClassNotFoundException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "SQL/Connection Error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price and Quantity must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ManagerSetupPanel.java (Add these methods below finalizeMedicineEntry)

    // Helper methods needed for DB operations:
    // ManagerSetupPanel.java (Add these to the end of the class)

    private int getPharmacyId(Connection conn, String pharmacyName) throws SQLException {
        // This looks up the pharmacy ID based on the logged-in manager's name
        // (assuming the manager name == pharmacy name).
        String sql = "SELECT pharmacy_id FROM pharmacy WHERE name = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, pharmacyName);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt("pharmacy_id") : -1;
            }
        }
    }

    private int ensureMedicineExists(Connection conn, String medicineName) throws SQLException {
        // 1. Check if medicine exists
        String selectSql = "SELECT medicine_id FROM medicine WHERE name = ?";
        try (PreparedStatement selectPst = conn.prepareStatement(selectSql)) {
            selectPst.setString(1, medicineName);
            try (ResultSet rs = selectPst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("medicine_id"); // Exists, return ID
                }
            }
        }

        // 2. If it doesn't exist, insert it and retrieve the generated key
        String insertSql = "INSERT INTO medicine (name) VALUES (?)";
        try (PreparedStatement insertPst = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insertPst.setString(1, medicineName);
            int affectedRows = insertPst.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = insertPst.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1); // Return the newly generated ID
                    }
                }
            }
        }
        return -1; // Failed to get or insert ID
    }

}