package inventorySystem;

import inventorySystem.User;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

public class SettingsPanel extends JPanel {
    private User currentUser;
    private final UserDAO userDAO = new UserDAO();

    public SettingsPanel(User user) {
        this.currentUser = user;
        
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 245));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
    }
    
    private void initializeUI() {
        JLabel titleLabel = new JLabel("⚙️ Settings");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);
        
        JPanel settingsPanel = new JPanel(new GridBagLayout());
        settingsPanel.setBackground(Color.WHITE);
        settingsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // User Profile
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel profileLabel = new JLabel("👤 User Profile");
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        settingsPanel.add(profileLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        settingsPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(new JLabel(currentUser.getFullName()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        settingsPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(new JLabel(currentUser.getUsername()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        settingsPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(new JLabel(currentUser.getEmail()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        settingsPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(new JLabel(currentUser.getRole()), gbc);
        
        // Separator
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        settingsPanel.add(new JSeparator(), gbc);
        
        // System Information
        gbc.gridy = 6;
        JLabel systemLabel = new JLabel("💻 System Information");
        systemLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        settingsPanel.add(systemLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 7;
        settingsPanel.add(new JLabel("Version:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(new JLabel("ShelfSense v2.0"), gbc);
        
        gbc.gridx = 0; gbc.gridy = 8;
        settingsPanel.add(new JLabel("Database:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(new JLabel("MySQL - Connected"), gbc);
        
        // Change Password Button
        gbc.gridx = 0; gbc.gridy = 9;
        gbc.gridwidth = 2;
        JButton changePasswordBtn = new JButton("🔑 Change Password");
        changePasswordBtn.setBackground(new Color(41, 128, 185));
        changePasswordBtn.setForeground(Color.WHITE);
        changePasswordBtn.setFocusPainted(false);
        changePasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changePasswordBtn.addActionListener(e -> showChangePasswordDialog());
        settingsPanel.add(changePasswordBtn, gbc);
        
        add(settingsPanel, BorderLayout.CENTER);
    }
    
    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Change Password", true);
        dialog.setSize(420, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JPasswordField txtCurrentPass = new JPasswordField(20);
        JPasswordField txtNewPass = new JPasswordField(20);
        JPasswordField txtConfirmPass = new JPasswordField(20);
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Current Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtCurrentPass, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtNewPass, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtConfirmPass, gbc);

        // Inline status/error message
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(192, 57, 43));
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        dialog.add(statusLabel, gbc);
        
        JButton updateBtn = new JButton("Update Password");
        updateBtn.setBackground(new Color(46, 204, 113));
        updateBtn.setForeground(Color.WHITE);
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(149, 165, 166));
        cancelBtn.setForeground(Color.WHITE);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);
        
        updateBtn.addActionListener(e -> {
            char[] currentChars = txtCurrentPass.getPassword();
            char[] newChars = txtNewPass.getPassword();
            char[] confirmChars = txtConfirmPass.getPassword();

            try {
                String currentPass = new String(currentChars);
                String newPass = new String(newChars);
                String confirmPass = new String(confirmChars);

                if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                    statusLabel.setText("All fields are required.");
                    return;
                }
                if (!newPass.equals(confirmPass)) {
                    statusLabel.setText("New password and confirmation do not match.");
                    return;
                }
                if (newPass.length() < 6) {
                    statusLabel.setText("New password must be at least 6 characters.");
                    return;
                }
                if (newPass.equals(currentPass)) {
                    statusLabel.setText("New password must be different from the current one.");
                    return;
                }

                UserDAO.PasswordChangeStatus result =
                        userDAO.changePassword(currentUser.getUserId(), currentPass, newPass);

                switch (result) {
                    case SUCCESS:
                        JOptionPane.showMessageDialog(dialog, "Password updated successfully.");
                        dialog.dispose();
                        break;
                    case INCORRECT_CURRENT_PASSWORD:
                        statusLabel.setText("Current password is incorrect.");
                        break;
                    case USER_NOT_FOUND:
                        statusLabel.setText("User account not found.");
                        break;
                    case DATABASE_ERROR:
                    default:
                        statusLabel.setText("Something went wrong. Please try again.");
                        break;
                }
            } finally {
                // Don't leave plaintext passwords sitting in memory
                Arrays.fill(currentChars, '\0');
                Arrays.fill(newChars, '\0');
                Arrays.fill(confirmChars, '\0');
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
}