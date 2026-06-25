package inventorySystem;

import inventorySystem.UserDAO;
import inventorySystem.User;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

public class logInFrame extends JFrame {
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private UserDAO userDAO;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        new logInFrame().setVisible(true);
    }

    public logInFrame() {
        userDAO = new UserDAO();
        
        setTitle("ShelfSense Inventory Monitoring System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        JPanel mainContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(44, 62, 80), 
                                                     getWidth(), getHeight(), new Color(52, 73, 94));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainContainer.setLayout(null);
        
        JButton closeBtn = createModernCloseButton();
        
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillOval(50, 400, 150, 150);
                g2d.fillOval(300, 50, 100, 100);
                g2d.fillOval(-50, 200, 120, 120);
            }
        };
        leftPanel.setBackground(new Color(41, 128, 185));
        leftPanel.setLayout(null);
        leftPanel.setBounds(0, 0, 400, 600);
        
        JLabel logoLabel = new JLabel("ShelfSense");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 36));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setBounds(50, 200, 300, 50);
        
        JLabel tagline = new JLabel("Smart Inventory Management");
        tagline.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        tagline.setForeground(new Color(255, 255, 255, 200));
        tagline.setBounds(50, 260, 300, 30);
        
        JPanel line = new JPanel();
        line.setBackground(new Color(255, 255, 255, 100));
        line.setBounds(50, 300, 80, 2);
        leftPanel.add(line);
        
        String[] features = {
            "• Real-time inventory tracking",
            "• Smart analytics dashboard", 
            "• Automated reordering system",
            "• Multi-warehouse support"
        };
        
        int yOffset = 340;
        for (String feature : features) {
            JLabel featureLabel = new JLabel(feature);
            featureLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
            featureLabel.setForeground(new Color(255, 255, 255, 180));
            featureLabel.setBounds(50, yOffset, 300, 25);
            leftPanel.add(featureLabel);
            yOffset += 30;
        }
        
        leftPanel.add(logoLabel);
        leftPanel.add(tagline);
        
        // Right panel - Login form
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(null);
        rightPanel.setBounds(400, 0, 500, 600);
        
        // Welcome text
        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(44, 62, 80));
        welcomeLabel.setBounds(80, 100, 300, 40);
        
        JLabel signInLabel = new JLabel("Sign in to continue");
        signInLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        signInLabel.setForeground(new Color(127, 140, 141));
        signInLabel.setBounds(80, 145, 200, 25);
        
        // Username field
        JPanel userPanel = createStyledTextField("👤  Username");
        userPanel.setBounds(80, 200, 340, 50);
        
        // Password field
        JPanel passPanel = createStyledPasswordField("🔒  Password");
        passPanel.setBounds(80, 270, 340, 50);
        
        // Extract components from panels
        txtUsername = (JTextField) userPanel.getComponent(0);
        txtPassword = (JPasswordField) passPanel.getComponent(0);
        
        // Remember me checkbox
        JCheckBox rememberCheck = new JCheckBox("Remember me");
        rememberCheck.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        rememberCheck.setForeground(new Color(127, 140, 141));
        rememberCheck.setBounds(80, 335, 120, 25);
        rememberCheck.setOpaque(false);
        
        // Modern gradient login button
        JButton loginBtn = createGradientButton("SIGN IN", new Color(41, 128, 185), new Color(52, 152, 219));
        loginBtn.setBounds(80, 380, 340, 45);
        
     // In your logInFrame.java, replace the line that opens POSDashboard with:
        loginBtn.addActionListener(e -> {
            String user = txtUsername.getText();
            String pass = new String(txtPassword.getPassword());
            
            if (user.isEmpty() || pass.isEmpty()) {
                showModernMessage("Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                User loggedInUser = userDAO.loginUser(user, pass);
                if (loggedInUser != null) {
                    showModernMessage("Welcome back, " + loggedInUser.getFullName() + "!\nRole: " + loggedInUser.getRole(), "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    // Open Main Dashboard instead of POSDashboard
                    new MainDashboard(loggedInUser).setVisible(true);
                } else {
                    showModernMessage("Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Sign up link
        JLabel signUpLabel = new JLabel("Don't have an account? Sign up");
        signUpLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        signUpLabel.setForeground(new Color(41, 128, 185));
        signUpLabel.setBounds(80, 445, 200, 25);
        signUpLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        signUpLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new signUpFrame().setVisible(true);
            }
        });
        
        // Add components to panels
        rightPanel.add(welcomeLabel);
        rightPanel.add(signInLabel);
        rightPanel.add(userPanel);
        rightPanel.add(passPanel);
        rightPanel.add(rememberCheck);
        rightPanel.add(loginBtn);
        rightPanel.add(signUpLabel);
        
        // Add close button to main container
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
        closeBtn.setBounds(860, 15, 25, 25);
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
        dialog.setSize(350, 180);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);
        
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(null);
        
        // Message icon
        JLabel iconLabel = new JLabel(messageType == JOptionPane.ERROR_MESSAGE ? "⚠️" : "✅");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setBounds(40, 30, 50, 50);
        
        // Message text
        JLabel msgLabel = new JLabel(message);
        msgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        msgLabel.setForeground(new Color(73, 80, 87));
        msgLabel.setBounds(100, 45, 200, 20);
        
        // OK button
        JButton okBtn = new JButton("OK");
        okBtn.setBounds(120, 100, 100, 30);
        okBtn.setBackground(new Color(41, 128, 185));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        okBtn.setBorderPainted(false);
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        okBtn.addActionListener(e -> dialog.dispose());
        
        panel.add(iconLabel);
        panel.add(msgLabel);
        panel.add(okBtn);
        
        dialog.getContentPane().add(panel);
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