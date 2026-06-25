package inventorySystem;

import inventorySystem.UserDAO;
import inventorySystem.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.util.List;

public class UserManagementPanel extends JPanel {
    private User currentUser;
    private UserDAO userDAO;
    private JTable userTable;
    private DefaultTableModel tableModel;

    public UserManagementPanel(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 245));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeUI();
        loadUsers();
    }

    private void initializeUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel("👥 User Management");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadUsers());
        headerPanel.add(refreshBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Users Table
        String[] columns = {"ID", "Full Name", "Username", "Email", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userTable.setRowHeight(30);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        userTable.getTableHeader().setBackground(new Color(41, 128, 185));
        userTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("System Users"));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Only show action buttons for admin
        if ("admin".equals(currentUser.getRole())) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            actionPanel.setBackground(Color.WHITE);
            actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

            // Add User button
            JButton addBtn = new JButton("➕ Add User");
            addBtn.setBackground(new Color(46, 204, 113));
            addBtn.setForeground(Color.WHITE);
            addBtn.setFocusPainted(false);
            addBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            addBtn.addActionListener(e -> showAddUserDialog());

            // Edit User button
            JButton editBtn = new JButton("✏️ Edit User");
            editBtn.setBackground(new Color(243, 156, 18));
            editBtn.setForeground(Color.WHITE);
            editBtn.setFocusPainted(false);
            editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            editBtn.addActionListener(e -> showEditUserDialog());

            // Archive User button
            JButton archiveBtn = new JButton("📦 Archive User");
            archiveBtn.setBackground(new Color(231, 76, 60));
            archiveBtn.setForeground(Color.WHITE);
            archiveBtn.setFocusPainted(false);
            archiveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            archiveBtn.addActionListener(e -> archiveSelectedUser());

            // Unarchive User button
            JButton unarchiveBtn = new JButton("♻️ Unarchive User");
            unarchiveBtn.setBackground(new Color(39, 174, 96));
            unarchiveBtn.setForeground(Color.WHITE);
            unarchiveBtn.setFocusPainted(false);
            unarchiveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            unarchiveBtn.addActionListener(e -> unarchiveSelectedUser());

            actionPanel.add(addBtn);
            actionPanel.add(editBtn);
            actionPanel.add(archiveBtn);
            actionPanel.add(unarchiveBtn);

            add(actionPanel, BorderLayout.SOUTH);
        }
    }

    private void loadUsers() {
        tableModel.setRowCount(0);

        List<User> users = userDAO.getAllUsers();

        for (User user : users) {
            Object[] row = {
                user.getUserId(),
                user.getFullName(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.isActive() ? "Active" : "Inactive"
            };
            tableModel.addRow(row);
        }
    }

    private void archiveSelectedUser() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to archive.");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);

        // Prevent admin from archiving themselves
        if (userId == currentUser.getUserId()) {
            JOptionPane.showMessageDialog(this, "You cannot archive your own account.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to archive this user?",
                "Confirm Archive",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.archiveUser(userId)) {
                JOptionPane.showMessageDialog(this, "User archived successfully.");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to archive user.");
            }
        }
    }

    private void unarchiveSelectedUser() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to unarchive.");
            return;
        }

        String status = (String) tableModel.getValueAt(selectedRow, 5);
        if ("Active".equals(status)) {
            JOptionPane.showMessageDialog(this, "This user is already active.");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String userName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Unarchive user \"" + userName + "\"? They will be able to log in again.",
                "Confirm Unarchive",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.restoreUser(userId)) {
                JOptionPane.showMessageDialog(this, "User unarchived successfully.");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to unarchive user.");
            }
        }
    }

    private void showEditUserDialog() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to edit.");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);

        // Fetch fresh data from DB
        User existingUser = userDAO.getUserById(userId);
        if (existingUser == null) {
            JOptionPane.showMessageDialog(this, "Could not load user data.");
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit User", true);
        dialog.setSize(420, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Pre-fill fields with existing user data
        JTextField txtFullName = new JTextField(existingUser.getFullName(), 20);
        JTextField txtUsername = new JTextField(existingUser.getUsername(), 20);
        JTextField txtEmail = new JTextField(existingUser.getEmail(), 20);
        JPasswordField txtPassword = new JPasswordField(20);
        JLabel passwordHint = new JLabel("Leave blank to keep current password");
        passwordHint.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        passwordHint.setForeground(Color.GRAY);

        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"staff", "manager", "admin"});
        cmbRole.setSelectedItem(existingUser.getRole());

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtFullName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtPassword, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        dialog.add(passwordHint, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(cmbRole, gbc);

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(149, 165, 166));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);

        saveBtn.addActionListener(e -> {
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String email = txtEmail.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();
            String role = cmbRole.getSelectedItem().toString();

            // Validate required fields
            if (fullName.isEmpty() || username.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Full name, username, and email are required.");
                return;
            }

            // Check username uniqueness, excluding this user's own ID
            if (userDAO.isUsernameExistsExcluding(username, userId)) {
                JOptionPane.showMessageDialog(dialog, "Username already taken by another user.");
                return;
            }

            // Check email uniqueness, excluding this user's own ID
            if (userDAO.isEmailExistsExcluding(email, userId)) {
                JOptionPane.showMessageDialog(dialog, "Email already taken by another user.");
                return;
            }

            User updatedUser = new User();
            updatedUser.setUserId(userId);
            updatedUser.setFullName(fullName);
            updatedUser.setUsername(username);
            updatedUser.setEmail(email);
            updatedUser.setRole(role);

            boolean changePassword = !password.isEmpty();
            if (changePassword) {
                updatedUser.setPassword(password);
            }

            if (userDAO.updateUser(updatedUser, changePassword)) {
                JOptionPane.showMessageDialog(dialog, "User updated successfully!");
                loadUsers();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update user.");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New User", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtFullName = new JTextField(20);
        JTextField txtUsername = new JTextField(20);
        JTextField txtEmail = new JTextField(20);
        JPasswordField txtPassword = new JPasswordField(20);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"staff", "manager", "admin"});

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtFullName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(cmbRole, gbc);

        JButton saveBtn = new JButton("Create User");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(149, 165, 166));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);

        saveBtn.addActionListener(e -> {
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String email = txtEmail.getText().trim();
            String password = new String(txtPassword.getPassword());
            String role = cmbRole.getSelectedItem().toString();

            if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.");
                return;
            }

            if (userDAO.isUsernameExists(username)) {
                JOptionPane.showMessageDialog(dialog, "Username already exists.");
                return;
            }

            if (userDAO.isEmailExists(email)) {
                JOptionPane.showMessageDialog(dialog, "Email already exists.");
                return;
            }

            User newUser = new User();
            newUser.setFullName(fullName);
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setRole(role);

            if (userDAO.registerUser(newUser)) {
                JOptionPane.showMessageDialog(dialog, "User created successfully!");
                loadUsers();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create user.");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }
}