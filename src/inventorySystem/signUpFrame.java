package inventorySystem;

import inventorySystem.UserDAO;
import inventorySystem.User;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

public class signUpFrame extends JFrame {
    
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private UserDAO userDAO;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        new signUpFrame().setVisible(true);
    }

    public signUpFrame() {
        userDAO = new UserDAO();
        
        setTitle("ShelfSense Inventory Monitoring System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        // Main container with gradient background
        JPanel mainContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(236, 240, 245), 
                                                     getWidth(), getHeight(), new Color(255, 255, 255));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainContainer.setLayout(null);
        
        // Close button
        JButton closeBtn = createModernCloseButton();
        
        // Left panel - Sign Up Form
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setLayout(null);
        leftPanel.setBounds(0, 0, 550, 650);
        
        // Create Account title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Segoe UI Emoji Emoji", Font.BOLD, 32));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBounds(80, 50, 300, 45);
        
        JLabel subtitleLabel = new JLabel("Join ShelfSense to manage your inventory smarter");
        subtitleLabel.setFont(new Font("Segoe UI Emoji Emoji", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setBounds(80, 100, 400, 25);
        
        // Full Name field
        JPanel namePanel = createStyledTextField("👤  Full Name");
        namePanel.setBounds(80, 160, 390, 50);
        txtFullName = (JTextField) namePanel.getComponent(0);
        
        // Email field
        JPanel emailPanel = createStyledTextField("📧  Email Address");
        emailPanel.setBounds(80, 225, 390, 50);
        txtEmail = (JTextField) emailPanel.getComponent(0);
        
        // Username field
        JPanel userPanel = createStyledTextField("👤  Username");
        userPanel.setBounds(80, 290, 390, 50);
        txtUsername = (JTextField) userPanel.getComponent(0);
        
        // Password field
        JPanel passPanel = createStyledPasswordField("🔒  Password");
        passPanel.setBounds(80, 355, 390, 50);
        txtPassword = (JPasswordField) passPanel.getComponent(0);
        
        // Confirm Password field
        JPanel confirmPanel = createStyledPasswordField("🔒  Confirm Password");
        confirmPanel.setBounds(80, 420, 390, 50);
        txtConfirmPassword = (JPasswordField) confirmPanel.getComponent(0);
        
        // Terms and Conditions checkbox
        JCheckBox termsCheck = new JCheckBox("I agree to the Terms & Conditions");
        termsCheck.setFont(new Font("Segoe UI Emoji Emoji", Font.PLAIN, 12));
        termsCheck.setForeground(new Color(127, 140, 141));
        termsCheck.setBounds(80, 485, 250, 25);
        termsCheck.setOpaque(false);
        
        // Modern gradient sign up button
        JButton signUpBtn = createGradientButton("SIGN UP", new Color(41, 128, 185), new Color(52, 152, 219));
        signUpBtn.setBounds(80, 525, 390, 45);
        
        signUpBtn.addActionListener(e -> {
            String fullName = txtFullName.getText();
            String email = txtEmail.getText();
            String user = txtUsername.getText();
            String pass = new String(txtPassword.getPassword());
            String confirmPass = new String(txtConfirmPassword.getPassword());
            
            // Validation
            if (fullName.isEmpty() || email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                showModernMessage("Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!pass.equals(confirmPass)) {
                showModernMessage("Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (pass.length() < 6) {
                showModernMessage("Password must be at least 6 characters!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!email.contains("@") || !email.contains(".")) {
                showModernMessage("Please enter a valid email address!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!termsCheck.isSelected()) {
                showModernMessage("Please agree to the Terms & Conditions", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                // Check if username already exists
                if (userDAO.isUsernameExists(user)) {
                    showModernMessage("Username already exists! Please choose another.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Check if email already exists
                if (userDAO.isEmailExists(email)) {
                    showModernMessage("Email already registered! Please use another email.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Register user
                User newUser = new User(fullName, user, email, pass, "staff");
                if (userDAO.registerUser(newUser)) {
                    showModernMessage("Account created successfully!\nWelcome " + fullName + "!\n\nPlease login to continue.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    new logInFrame().setVisible(true);
                } else {
                    showModernMessage("Registration failed! Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Sign in link
        JLabel signInLabel = new JLabel("Already have an account? Sign in");
        signInLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        signInLabel.setForeground(new Color(41, 128, 185));
        signInLabel.setBounds(80, 585, 250, 25);
        signInLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        signInLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new logInFrame().setVisible(true);
            }
        });
        
        // Right panel - Branding area (Blue side)
        JPanel rightPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw decorative circles
                g2d.setColor(new Color(255, 255, 255, 40));
                g2d.fillOval(350, 400, 150, 150);
                g2d.fillOval(50, 50, 100, 100);
                g2d.fillOval(400, -50, 120, 120);
                g2d.fillOval(-50, 250, 100, 100);
            }
        };
        rightPanel.setBackground(new Color(41, 128, 185));
        rightPanel.setLayout(null);
        rightPanel.setBounds(550, 0, 450, 650);
        
        // Logo/App name on right panel
        JLabel logoLabel = new JLabel("ShelfSense");
        logoLabel.setFont(new Font("Segoe UI Emoji Emoji", Font.BOLD, 42));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setBounds(60, 150, 350, 60);
        
        JLabel tagline = new JLabel("Smart Inventory Management System");
        tagline.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        tagline.setForeground(new Color(255, 255, 255, 220));
        tagline.setBounds(60, 220, 350, 30);
        
        // Decorative line
        JPanel line = new JPanel();
        line.setBackground(new Color(255, 255, 255, 120));
        line.setBounds(60, 270, 100, 3);
        rightPanel.add(line);
        
        // Feature list
        String[][] features = {
            {"📊", "Real-time analytics & insights"},
            {"🤖", "AI-powered inventory predictions"},
            {"🔄", "Automated reorder system"},
            {"🔒", "Secure multi-user access"}
        };
        
        int yOffset = 310;
        for (String[] feature : features) {
            JLabel iconLabel = new JLabel(feature[0]);
            iconLabel.setFont(new Font("Segoe UI Emoji Emoji", Font.PLAIN, 20));
            iconLabel.setForeground(Color.WHITE);
            iconLabel.setBounds(60, yOffset, 40, 30);
            
            JLabel featureLabel = new JLabel(feature[1]);
            featureLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
            featureLabel.setForeground(new Color(255, 255, 255, 200));
            featureLabel.setBounds(110, yOffset, 280, 30);
            
            rightPanel.add(iconLabel);
            rightPanel.add(featureLabel);
            yOffset += 45;
        }
        
        // Testimonial section
        JPanel testimonialPanel = new JPanel();
        testimonialPanel.setBackground(new Color(255, 255, 255, 30));
        testimonialPanel.setBounds(40, 530, 370, 80);
        testimonialPanel.setLayout(null);
        
        JLabel quoteLabel = new JLabel("⭐⭐⭐⭐⭐");
        quoteLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        quoteLabel.setForeground(Color.WHITE);
        quoteLabel.setBounds(20, 15, 100, 20);
        
        JLabel testimonialText = new JLabel("\"ShelfSense transformed our inventory");
        testimonialText.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        testimonialText.setForeground(new Color(255, 255, 255, 220));
        testimonialText.setBounds(20, 40, 330, 15);
        
        JLabel testimonialText2 = new JLabel("management. Highly recommended!\"");
        testimonialText2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        testimonialText2.setForeground(new Color(255, 255, 255, 220));
        testimonialText2.setBounds(20, 55, 330, 15);
        
        testimonialPanel.add(quoteLabel);
        testimonialPanel.add(testimonialText);
        testimonialPanel.add(testimonialText2);
        
        rightPanel.add(logoLabel);
        rightPanel.add(tagline);
        rightPanel.add(testimonialPanel);
        
        // Add components to left panel
        leftPanel.add(titleLabel);
        leftPanel.add(subtitleLabel);
        leftPanel.add(namePanel);
        leftPanel.add(emailPanel);
        leftPanel.add(userPanel);
        leftPanel.add(passPanel);
        leftPanel.add(confirmPanel);
        leftPanel.add(termsCheck);
        leftPanel.add(signUpBtn);
        leftPanel.add(signInLabel);
        
        // Add panels to main container
        mainContainer.add(closeBtn);
        mainContainer.add(leftPanel);
        mainContainer.add(rightPanel);
        
        setContentPane(mainContainer);
        addWindowDraggingSupport(closeBtn);
    }
    
    private JPanel createStyledTextField(String placeholder) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
            BorderFactory.createEmptyBorder(0, 15, 0, 15)
        ));
        
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        field.setForeground(new Color(73, 80, 87));
        field.setBackground(new Color(248, 249, 250));
        field.setBorder(null);
        
        // Add placeholder functionality
        field.putClientProperty("placeholder", placeholder);
        field.setText(placeholder);
        field.setForeground(new Color(173, 181, 189));
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(new Color(73, 80, 87));
                }
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                    BorderFactory.createEmptyBorder(0, 15, 0, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(173, 181, 189));
                }
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
                    BorderFactory.createEmptyBorder(0, 15, 0, 15)
                ));
            }
        });
        
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createStyledPasswordField(String placeholder) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
            BorderFactory.createEmptyBorder(0, 15, 0, 15)
        ));
        
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        field.setForeground(new Color(73, 80, 87));
        field.setBackground(new Color(248, 249, 250));
        field.setBorder(null);
        field.setEchoChar((char) 0);
        
        // Add placeholder functionality
        field.setText(placeholder);
        field.setForeground(new Color(173, 181, 189));
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (String.valueOf(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•');
                    field.setForeground(new Color(73, 80, 87));
                }
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                    BorderFactory.createEmptyBorder(0, 15, 0, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(new Color(173, 181, 189));
                }
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
                    BorderFactory.createEmptyBorder(0, 15, 0, 15)
                ));
            }
        });
        
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }
    
    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                g2d.setColor(Color.WHITE);
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.putClientProperty("hover", true);
                button.repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.putClientProperty("hover", false);
                button.repaint();
            }
        });
        
        return button;
    }
    
    private JButton createModernCloseButton() {
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        closeBtn.setBounds(960, 15, 25, 25);
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setContentAreaFilled(false);
        
        closeBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeBtn.setForeground(new Color(231, 76, 60));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                closeBtn.setForeground(Color.WHITE);
            }
        });
        
        closeBtn.addActionListener(e -> System.exit(0));
        return closeBtn;
    }
    
    private void showModernMessage(String message, String title, int messageType) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(380, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);
        
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(null);
        
        // Message icon
        String icon = messageType == JOptionPane.ERROR_MESSAGE ? "⚠️" : "✅";
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 45));
        iconLabel.setBounds(40, 35, 60, 60);
        
        // Message text
        JTextArea msgArea = new JTextArea(message);
        msgArea.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        msgArea.setForeground(new Color(73, 80, 87));
        msgArea.setBackground(Color.WHITE);
        msgArea.setEditable(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setBounds(110, 35, 220, 60);
        
        // OK button
        JButton okBtn = new JButton("OK");
        okBtn.setBounds(130, 115, 100, 35);
        okBtn.setBackground(new Color(41, 128, 185));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        okBtn.setBorderPainted(false);
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        
        okBtn.addActionListener(e -> dialog.dispose());
        
        panel.add(iconLabel);
        panel.add(msgArea);
        panel.add(okBtn);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void addWindowDraggingSupport(JButton closeBtn) {
        final Point[] mouseOffset = {null};
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseOffset[0] = e.getPoint();
            }
        });
        
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (mouseOffset[0] != null) {
                    Point newLocation = getLocation();
                    newLocation.translate(e.getX() - mouseOffset[0].x, e.getY() - mouseOffset[0].y);
                    setLocation(newLocation);
                }
            }
        });
    }
}