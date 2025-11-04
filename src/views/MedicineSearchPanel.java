package views;

import app.PharmaTrackApp;
import app.DBUtil;
import components.GradientButton;
import components.ThemedComponentFactory;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MedicineSearchPanel extends JPanel {
    private final PharmaTrackApp mainApp;
    private final ThemedComponentFactory themeFactory;
    private JTable searchTable;
    private JTextField searchField;

    public MedicineSearchPanel(PharmaTrackApp mainApp, ThemedComponentFactory themeFactory) {
        this.mainApp = mainApp;
        this.themeFactory = themeFactory;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setOpaque(false);
        initUI();
    }

    private void initUI() {
        add(createSearchPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createActionPanel(), BorderLayout.SOUTH);
        refreshSearchTable(""); // Show all records at startup
    }

    private JPanel createSearchPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topPanel.setOpaque(false);

        searchField = themeFactory.styledTextField();
        searchField.setColumns(28);
        searchField.setPreferredSize(new Dimension(300, 36));

        JButton searchBtn = new GradientButton("Search", new Color(0, 110, 230), new Color(0, 90, 180));
        JButton resetBtn = new GradientButton("Reset", new Color(130, 130, 140), new Color(110, 110, 120));
        searchBtn.setPreferredSize(new Dimension(80, 36));
        resetBtn.setPreferredSize(new Dimension(80, 36));

        topPanel.add(new JLabel("Search medicine:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(resetBtn);

        // Event handlers
        searchField.addActionListener(e -> doSearch());
        searchBtn.addActionListener(e -> doSearch());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshSearchTable("");
        });

        return topPanel;
    }

    private JScrollPane createTablePanel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Pharmacy", "Medicine", "Price (INR)", "Stock", "Expiry"}, 0);
        searchTable = new JTable(model);
        searchTable.setName("searchTable");
        themeFactory.formatTable(searchTable, 5);
        searchTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = searchTable.getSelectedRow();
                    if (row >= 0) showMedicineDetails(row);
                }
            }
        });
        return new JScrollPane(searchTable);
    }

    private JPanel createActionPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        JPanel actionHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionHolder.setOpaque(false);

        JButton reserveBtn = new GradientButton("Reserve Selected", new Color(220, 70, 70), new Color(180, 50, 50));
        reserveBtn.setPreferredSize(new Dimension(150, 36));
        actionHolder.add(reserveBtn);

        // Add action listener for reservation
        reserveBtn.addActionListener(e -> reserveSelectedMedicine());

        bottomPanel.add(Box.createHorizontalStrut(10), BorderLayout.WEST);
        bottomPanel.add(actionHolder, BorderLayout.EAST);

        return bottomPanel;
    }

    private void doSearch() {
        String keyword = searchField.getText().trim();
        refreshSearchTable(keyword);
    }

    public void refreshSearchTable(String query) {
        DefaultTableModel model = (DefaultTableModel) searchTable.getModel();
        model.setRowCount(0);

        String sql = "SELECT p.name AS pharmacy, m.name AS medicine, i.price, i.quantity, i.expiry " +
                "FROM inventory i " +
                "JOIN pharmacy p ON i.pharmacy_id = p.pharmacy_id " +
                "JOIN medicine m ON i.medicine_id = m.medicine_id " +
                (query.isEmpty() ? "" : "WHERE m.name LIKE ? ") +
                "ORDER BY m.name";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            if (!query.isEmpty()) {
                pst.setString(1, "%" + query + "%");
            }
            ResultSet rs = pst.executeQuery();
            boolean resultFound = false;
            while (rs.next()) {
                resultFound = true;
                int quantity = rs.getInt("quantity");
                String stockLabel = quantity <= 0 ? "Out of Stock"
                        : quantity <= 3 ? "Low Stock (" + quantity + ")"
                        : "In Stock (" + quantity + ")";
                model.addRow(new Object[]{
                        rs.getString("pharmacy"),
                        rs.getString("medicine"),
                        rs.getDouble("price"),
                        stockLabel,
                        rs.getDate("expiry").toString()
                });
            }
            if (!resultFound && !query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No pharmacies found stocking '" + query + "'", "Search Results", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching medicines: " + ex.getMessage());
        }
    }

    private void reserveSelectedMedicine() {
        int selectedRow = searchTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a medicine to reserve.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) searchTable.getModel();
        int modelRow = searchTable.convertRowIndexToModel(selectedRow);

        String pharmacy = (String) model.getValueAt(modelRow, 0);
        String medicine = (String) model.getValueAt(modelRow, 1);
        String stockLabel = (String) model.getValueAt(modelRow, 3);

        int availableQuantity = 0;
        try {
            if (stockLabel.contains("(") && stockLabel.contains(")")) {
                String qtyStr = stockLabel.substring(stockLabel.indexOf("(") + 1, stockLabel.indexOf(")"));
                availableQuantity = Integer.parseInt(qtyStr);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot parse stock quantity", "Parse Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (availableQuantity <= 0) {
            JOptionPane.showMessageDialog(this, "Selected medicine is out of stock.", "Out of Stock", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false); // Begin transaction

            int pharmacyId = getPharmacyId(conn, pharmacy);
            int medicineId = getMedicineId(conn, medicine);

            if (pharmacyId == -1 || medicineId == -1) {
                JOptionPane.showMessageDialog(this, "Invalid pharmacy or medicine selected.", "Data Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int currentQuantity = getInventoryQuantity(conn, pharmacyId, medicineId);
            if (currentQuantity <= 0) {
                JOptionPane.showMessageDialog(this, "Sorry, the medicine is no longer available.", "Out of Stock", JOptionPane.ERROR_MESSAGE);
                conn.rollback();
                return;
            }

            String insertSql = "INSERT INTO reservations (pharmacy_id, medicine_id, reserved_quantity, reserved_date) VALUES (?, ?, ?, NOW())";
            try (PreparedStatement insertPst = conn.prepareStatement(insertSql)) {
                insertPst.setInt(1, pharmacyId);
                insertPst.setInt(2, medicineId);
                insertPst.setInt(3, 1); // Reserving one unit
                insertPst.executeUpdate();
            }

            String updateSql = "UPDATE inventory SET quantity = quantity - 1 WHERE pharmacy_id = ? AND medicine_id = ?";
            try (PreparedStatement updatePst = conn.prepareStatement(updateSql)) {
                updatePst.setInt(1, pharmacyId);
                updatePst.setInt(2, medicineId);
                updatePst.executeUpdate();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Medicine reserved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

            refreshSearchTable(searchField.getText().trim());

        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error reserving medicine: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getPharmacyId(Connection conn, String pharmacyName) throws SQLException {
        String sql = "SELECT pharmacy_id FROM pharmacy WHERE name = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, pharmacyName);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("pharmacy_id");
                }
            }
        }
        return -1;
    }

    private int getMedicineId(Connection conn, String medicineName) throws SQLException {
        String sql = "SELECT medicine_id FROM medicine WHERE name = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, medicineName);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("medicine_id");
                }
            }
        }
        return -1;
    }

    private int getInventoryQuantity(Connection conn, int pharmacyId, int medicineId) throws SQLException {
        String sql = "SELECT quantity FROM inventory WHERE pharmacy_id = ? AND medicine_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, pharmacyId);
            pst.setInt(2, medicineId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        }
        return 0;
    }

    private void showMedicineDetails(int viewRow) {
        DefaultTableModel model = (DefaultTableModel) searchTable.getModel();
        int modelRow = searchTable.convertRowIndexToModel(viewRow);

        String pharmacy = (String) model.getValueAt(modelRow, 0);
        String medicine = (String) model.getValueAt(modelRow, 1);
        Object price = model.getValueAt(modelRow, 2);
        String stock = (String) model.getValueAt(modelRow, 3);
        String expiry = (String) model.getValueAt(modelRow, 4);

        StringBuilder details = new StringBuilder();
        details.append("Pharmacy: ").append(pharmacy).append("\n");
        details.append("Medicine: ").append(medicine).append("\n");
        details.append("Price: ₹").append(price).append("\n");
        details.append("Stock: ").append(stock).append("\n");
        details.append("Nearest expiry: ").append(expiry).append("\n");
        details.append("Delivery Status: [DB integration needed]\n");
        details.append("Helpline: [DB integration needed]\n\n");
        details.append("This data is now dynamic based on database!");

        JTextArea textArea = new JTextArea(details.toString());
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setEditable(false);
        textArea.setBackground(themeFactory.getFieldBgColor());
        textArea.setForeground(themeFactory.getTextColor());
        textArea.setCaretColor(themeFactory.getTextColor());

        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(themeFactory.getPanelColor());
        messagePanel.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JOptionPane pane = new JOptionPane(messagePanel, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = pane.createDialog(mainApp, "Medicine Details");
        dialog.setVisible(true);
    }
}
