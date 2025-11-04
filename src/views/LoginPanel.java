package views;

import app.PharmaTrackApp;
import app.DBUtil;                      // Import DBUtil for JDBC connection
import components.ThemedComponentFactory;
import components.GradientButton;
import data.AppModel;
import data.ManagerData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Objects;

public class LoginPanel extends JPanel {
    private final PharmaTrackApp mainApp;
    private final AppModel model;
    private final ThemedComponentFactory themeFactory;

    private JPanel loginSheet;
    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    private JRadioButton managerBtn;

    public LoginPanel(PharmaTrackApp mainApp, AppModel model, ThemedComponentFactory themeFactory) {
        this.mainApp = mainApp;
        this.model = model;
        this.themeFactory = themeFactory;
        setLayout(new GridBagLayout());
        setOpaque(false);
        buildUI();
    }

    private void buildUI() {
        loginSheet = new JPanel();
        loginSheet.setLayout(new BoxLayout(loginSheet, BoxLayout.Y_AXIS));
        loginSheet.setBorder(new EmptyBorder(25, 30, 25, 30));
        loginSheet.setMaximumSize(new Dimension(460, 480));
        loginSheet.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("PharmaTrack Login");
        title.setFont(new Font("SF Pro Display", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        final int FIELD_MAX_WIDTH = 350;

        loginUsernameField = themeFactory.styledTextField();
        loginUsernameField.setMaximumSize(new Dimension(FIELD_MAX_WIDTH, 40));

        loginPasswordField = new JPasswordField();
        loginPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        loginPasswordField.setMaximumSize(new Dimension(FIELD_MAX_WIDTH, 40));
        themeFactory.updateTextFieldColors(loginPasswordField);

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        rolePanel.setOpaque(false);
        JRadioButton userBtn = new JRadioButton("User");
        managerBtn = new JRadioButton("Manager");
        userBtn.setSelected(true);
        ButtonGroup grp = new ButtonGroup();
        grp.add(userBtn);
        grp.add(managerBtn);
        rolePanel.add(new JLabel("Login as:"));
        rolePanel.add(userBtn);
        rolePanel.add(managerBtn);
        rolePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton signIn = new GradientButton("Sign In", new Color(0, 122, 255), new Color(0, 100, 200));
        JButton signUp = new GradientButton("Sign Up as Manager", new Color(40, 180, 99), new Color(30, 150, 80));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        signIn.setPreferredSize(new Dimension(140, 40));
        signUp.setPreferredSize(new Dimension(180, 40));
        buttonPanel.add(signIn);
        buttonPanel.add(signUp);
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginSheet.add(title);
        loginSheet.add(new JLabel("Username:"));
        loginSheet.add(Box.createVerticalStrut(6));
        loginSheet.add(loginUsernameField);
        loginSheet.add(Box.createVerticalStrut(6));
        loginSheet.add(new JLabel("Password:"));
        loginSheet.add(Box.createVerticalStrut(6));
        loginSheet.add(loginPasswordField);
        loginSheet.add(Box.createVerticalStrut(6));
        loginSheet.add(rolePanel);
        loginSheet.add(Box.createVerticalStrut(20));
        loginSheet.add(buttonPanel);
        loginSheet.add(Box.createVerticalStrut(20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 1;
        this.add(loginSheet, gbc);

        signUp.addActionListener(e -> mainApp.showCard(PharmaTrackApp.CARD_PHARMACY_REGISTRATION));
        signIn.addActionListener(e -> handleLogin());
    }

    // Paste this method inside LoginPanel class
    private void insertUser(String username, String password, String role) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, role);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "User registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    private void handleLogin() {
        String user = loginUsernameField.getText().trim();
        String pass = new String(loginPasswordField.getPassword()).trim();
        String role = managerBtn.isSelected() ? "manager" : "user";

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // For demo only: always insert (should be only for registration in production)
        insertUser(user, pass, role);

        if (managerBtn.isSelected()) {
            // Demo/placeholder values, use actual DB data in production
            int id = 0;
            String username = user;
            String password = pass;
            String pharmacyName = user + "'s Pharmacy";
            String drugLicenseNumber = "9999-D-01";
            String registrationId = "8888-R-01";
            String contactNumber = "9876543210";

            // Update this to real DB values after login/registration logic is ready!
            model.setManagerData(new ManagerData(
                    id,
                    username,
                    password,
                    pharmacyName,
                    drugLicenseNumber,
                    registrationId,
                    contactNumber
            ));

            mainApp.showCard(PharmaTrackApp.CARD_MANAGER_SETUP);
        } else {
            model.currentUserName = user;
            model.currentUserEmail = user + "@pharmatrack.com";
            model.currentUserLocation = "Kolkata, India";
            mainApp.showCard(PharmaTrackApp.CARD_APP);
        }
    }


    @Override
    public void repaint() {
        super.repaint();
        if (loginSheet != null) {
            // loginSheet.setBorder(new EmptyBorder(25, 30, 25, 30));
        }
    }
}
