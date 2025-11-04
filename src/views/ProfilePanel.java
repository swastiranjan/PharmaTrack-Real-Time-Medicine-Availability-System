package views;

import app.DBUtil;
import app.PharmaTrackApp;
import components.GradientButton;
import components.ThemedComponentFactory;
import data.AppModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ProfilePanel extends JPanel {
    private final PharmaTrackApp mainApp;
    private final AppModel model;
    private final ThemedComponentFactory themeFactory;

    private JTextField profileNameField;
    private JTextField profileEmailField;
    private JTextField profileLocationField;

    public ProfilePanel(PharmaTrackApp mainApp, AppModel model, ThemedComponentFactory themeFactory) {
        this.mainApp = mainApp;
        this.model = model;
        this.themeFactory = themeFactory;
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBorder(new EmptyBorder(18, 18, 18, 18));
        this.setOpaque(false);
        buildUI();
        loadProfileData();
    }

    private void buildUI() {
        JLabel profileTitle = new JLabel("Profile Information");
        profileTitle.setFont(new Font("SF Pro Display", Font.BOLD, 18));
        profileTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        profileNameField = themeFactory.styledTextField();
        profileEmailField = themeFactory.styledTextField();
        profileLocationField = themeFactory.styledTextField();

        Dimension fieldMax = new Dimension(400, 36);
        profileNameField.setMaximumSize(fieldMax);
        profileEmailField.setMaximumSize(fieldMax);
        profileLocationField.setMaximumSize(fieldMax);

        profileNameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileEmailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileLocationField.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.add(profileTitle);
        this.add(Box.createVerticalStrut(18));
        this.add(new JLabel("Name:"));
        this.add(Box.createVerticalStrut(6));
        this.add(profileNameField);
        this.add(Box.createVerticalStrut(15));
        this.add(new JLabel("Email:"));
        this.add(Box.createVerticalStrut(6));
        this.add(profileEmailField);
        this.add(Box.createVerticalStrut(15));
        this.add(new JLabel("Location:"));
        this.add(Box.createVerticalStrut(6));
        this.add(profileLocationField);
        this.add(Box.createVerticalStrut(25));

        JButton save = new GradientButton("Save Profile", new Color(0, 110, 230), new Color(0, 90, 180));
        save.setPreferredSize(new Dimension(120, 36));
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(save);

        save.addActionListener(e -> handleSaveProfile());
    }

    private void loadProfileData() {
        profileNameField.setText(model.currentUserName);
        profileEmailField.setText(model.currentUserEmail);
        profileLocationField.setText(model.currentUserLocation);
    }

    private void handleSaveProfile() {
        model.currentUserName = profileNameField.getText().trim();
        model.currentUserEmail = profileEmailField.getText().trim();
        model.currentUserLocation = profileLocationField.getText().trim();

        updateUserProfile(model.currentUserName, model.currentUserEmail, model.currentUserLocation);

        // Update UI label (optional)
        Component shell = SwingUtilities.getAncestorOfClass(AppShellPanel.class, this);
        if (shell instanceof AppShellPanel appShell) {
            appShell.updateTopLabel();
        }
    }

    private void updateUserProfile(String username, String email, String location) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE users SET username = ?, email = ?, location = ? WHERE username = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, email);
            pst.setString(3, location);
            pst.setString(4, username); // assuming username as identifying field
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile saved to database.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
