package inventorySystem;

import inventorySystem.ProductDAO;
import inventorySystem.OrderDAO;
import inventorySystem.UserDAO;
import inventorySystem.User;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MainDashboard extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private JLabel lblUserDisplay;

    // === Modern Design Tokens ===
    private final Color BG_MAIN        = new Color(248, 250, 252);
    private final Color BG_CARD        = Color.WHITE;
    private final Color BG_SIDEBAR     = new Color(15, 23, 42);
    private final Color BG_SIDEBAR_HOVER  = new Color(30, 41, 59);
    private final Color BG_SIDEBAR_ACTIVE = new Color(59, 130, 246);

    private final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    private final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private final Color TEXT_MUTED     = new Color(148, 163, 184);
    private final Color TEXT_ON_DARK   = Color.WHITE;

    private final Color ACCENT_BLUE   = new Color(59, 130, 246);
    private final Color ACCENT_GREEN  = new Color(16, 185, 129);
    private final Color ACCENT_AMBER  = new Color(245, 158, 11);
    private final Color ACCENT_RED    = new Color(239, 68, 68);
    private final Color ACCENT_PURPLE = new Color(139, 92, 246);

    private final Color BORDER_LIGHT = new Color(226, 232, 240);

    private static final String FONT_FAMILY = "Segoe UI Emoji";
    private static final int CARD_HEIGHT = 80;

    public MainDashboard(User user) {
        this.currentUser = user;
        setTitle("ShelfSense — Inventory Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 820);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 680));
        initializeUI();
        showDashboard();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);
        root.add(createSidebar(), BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_MAIN);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        root.add(contentPanel, BorderLayout.CENTER);

        add(root);
    }

    // ──────────────────────────────────────────────────────────────
    //  SIDEBAR
    // ──────────────────────────────────────────────────────────────
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, getHeight()));

        // ── Logo ──
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        JLabel logoIcon = new JLabel("📦");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JLabel logoText = new JLabel("ShelfSense");
        logoText.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        logoText.setForeground(TEXT_ON_DARK);

        logoPanel.add(logoIcon);
        logoPanel.add(logoText);
        sidebar.add(logoPanel, BorderLayout.NORTH);

        // ── Nav ──
        JPanel navWrapper = new JPanel(new BorderLayout());
        navWrapper.setOpaque(false);

        JPanel sep = new JPanel();
        sep.setBackground(new Color(30, 41, 59));
        sep.setPreferredSize(new Dimension(240, 1));
        navWrapper.add(sep, BorderLayout.NORTH);

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        String[][] navItems = {
            {"🏠", "Dashboard"},
            {"🛒", "Point of Sale"},
            {"📦", "Inventory"},
            {"👥", "Users"},
            {"📋", "Orders"},
            {"📊", "Reports"},
            {"⚙️", "Settings"}
        };

        for (String[] item : navItems) {
            navPanel.add(createNavButton(item[0], item[1]));
            navPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        }

        navWrapper.add(navPanel, BorderLayout.CENTER);
        sidebar.add(navWrapper, BorderLayout.CENTER);

        // ── User footer ──
        sidebar.add(createUserFooter(), BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String emoji, String label) {
        JButton btn = new JButton(emoji + "  " + label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground().equals(BG_SIDEBAR_ACTIVE)) {
                    g2.setColor(BG_SIDEBAR_ACTIVE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else if (getModel().isRollover()) {
                    g2.setColor(BG_SIDEBAR_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        btn.setForeground(TEXT_MUTED);
        btn.setBackground(BG_SIDEBAR);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(240, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!btn.getBackground().equals(BG_SIDEBAR_ACTIVE)) {
                    btn.setForeground(TEXT_ON_DARK);
                    btn.repaint();
                }
            }
            public void mouseExited(MouseEvent e) {
                if (!btn.getBackground().equals(BG_SIDEBAR_ACTIVE)) {
                    btn.setForeground(TEXT_MUTED);
                    btn.repaint();
                }
            }
        });

        btn.addActionListener(e -> {
            Container parent = btn.getParent();
            for (Component c : parent.getComponents()) {
                if (c instanceof JButton) {
                    c.setBackground(BG_SIDEBAR);
                    ((JButton) c).setForeground(TEXT_MUTED);
                }
            }
            btn.setBackground(BG_SIDEBAR_ACTIVE);
            btn.setForeground(TEXT_ON_DARK);

            switch (label) {
                case "Dashboard":     showDashboard();       break;
                case "Point of Sale": showPOS();             break;
                case "Inventory":     showInventory();        break;
                case "Users":         showUserManagement();   break;
                case "Orders":        showOrders();           break;
                case "Reports":       showReports();          break;
                case "Settings":      showSettings();         break;
            }
        });

        return btn;
    }

    private JPanel createUserFooter() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(30, 41, 59)),
            BorderFactory.createEmptyBorder(16, 16, 20, 16)
        ));

        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        info.setOpaque(false);

        JLabel avatar = new JLabel(getInitials(currentUser.getFullName())) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_BLUE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        avatar.setForeground(Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setVerticalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setOpaque(false);

        JPanel nameBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        nameBlock.setOpaque(false);
        JLabel nameLabel = new JLabel(currentUser.getFullName());
        nameLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        nameLabel.setForeground(TEXT_ON_DARK);
        JLabel roleLabel = new JLabel(currentUser.getRole());
        roleLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        roleLabel.setForeground(TEXT_MUTED);
        nameBlock.add(nameLabel);
        nameBlock.add(roleLabel);

        info.add(avatar);
        info.add(nameBlock);
        panel.add(info, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Sign Out") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()
                    ? new Color(185, 28, 28)
                    : new Color(220, 38, 38, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoutBtn.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        logoutBtn.setForeground(ACCENT_RED);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                logoutBtn.setForeground(Color.WHITE);
                logoutBtn.repaint();
            }
            public void mouseExited(MouseEvent e) {
                logoutBtn.setForeground(ACCENT_RED);
                logoutBtn.repaint();
            }
        });
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this, "Sign out of ShelfSense?", "Sign Out",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new logInFrame().setVisible(true);
            }
        });

        panel.add(logoutBtn, BorderLayout.SOUTH);
        return panel;
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    // ──────────────────────────────────────────────────────────────
    //  DASHBOARD
    // ──────────────────────────────────────────────────────────────
    private void showDashboard() {
        contentPanel.removeAll();
        contentPanel.add(buildDashboard(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel buildDashboard() {
        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setOpaque(false);

        // ── Page header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);
        JLabel greeting = new JLabel("Good " + getTimeOfDay() + ", " + firstWord(currentUser.getFullName()) + " 👋");
        greeting.setFont(new Font(FONT_FAMILY, Font.BOLD, 24));
        greeting.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("Here's what's happening with your store today.");
        sub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
        sub.setForeground(TEXT_SECONDARY);
        titleBlock.add(greeting);
        titleBlock.add(sub);
        header.add(titleBlock, BorderLayout.WEST);

        JLabel dateLbl = new JLabel(new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new Date()));
        dateLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        dateLbl.setForeground(TEXT_MUTED);
        header.add(dateLbl, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        // ── Center: stats + quick actions ──
        JPanel center = new JPanel(new BorderLayout(0, 24));
        center.setOpaque(false);

        // ── Stat cards row ──
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO     = new OrderDAO();

        int totalProducts = productDAO.getTotalProducts();
        int totalStock    = productDAO.getTotalQuantity();
        int lowStock      = productDAO.getLowStockCount();
        int totalOrders   = orderDAO.getRecentOrders(1000).size();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.add(buildStatCard("Total Products",   String.valueOf(totalProducts), "📦", ACCENT_BLUE));
        statsRow.add(buildStatCard("Items in Stock",   String.valueOf(totalStock),    "📊", ACCENT_GREEN));
        statsRow.add(buildStatCard("Low Stock Alerts", String.valueOf(lowStock),      "⚠️", ACCENT_AMBER));
        statsRow.add(buildStatCard("Total Orders",     String.valueOf(totalOrders),   "📋", ACCENT_PURPLE));

        // Pin stats to NORTH so they don't stretch
        JPanel statsWrapper = new JPanel(new BorderLayout());
        statsWrapper.setOpaque(false);
        statsWrapper.add(statsRow, BorderLayout.NORTH);
        center.add(statsWrapper, BorderLayout.NORTH);

        // ── Quick actions ──
        JPanel actionsSection = new JPanel(new BorderLayout(0, 8));
        actionsSection.setOpaque(false);

        JLabel sectionLabel = new JLabel("QUICK ACTIONS");
        sectionLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        sectionLabel.setForeground(TEXT_MUTED);
        actionsSection.add(sectionLabel, BorderLayout.NORTH);

        JPanel actionsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        actionsRow.setOpaque(false);
        actionsRow.add(buildActionCard("🛒", "Point of Sale", "Process a transaction",  ACCENT_GREEN,  e -> showPOS()));
        actionsRow.add(buildActionCard("📦", "Inventory",     "Add or update products", ACCENT_BLUE,   e -> showInventory()));
        actionsRow.add(buildActionCard("📋", "Orders",        "View recent orders",     ACCENT_PURPLE, e -> showOrders()));
        actionsRow.add(buildActionCard("📊", "Reports",       "Analyze sales & stock",  ACCENT_AMBER,  e -> showReports()));

        // Pin actions row to NORTH so it never stretches vertically
        JPanel actionsRowWrapper = new JPanel(new BorderLayout());
        actionsRowWrapper.setOpaque(false);
        actionsRowWrapper.add(actionsRow, BorderLayout.NORTH);
        actionsSection.add(actionsRowWrapper, BorderLayout.CENTER);

        center.add(actionsSection, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    // ──────────────────────────────────────────────────────────────
    //  STAT CARD
    // ──────────────────────────────────────────────────────────────
    private JPanel buildStatCard(String title, String value, String icon, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_LIGHT, 12),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 28));
        valueLbl.setForeground(accent);
        valueLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        top.add(iconLbl, BorderLayout.WEST);
        top.add(valueLbl, BorderLayout.EAST);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        titleLbl.setForeground(TEXT_SECONDARY);

        card.add(top, BorderLayout.CENTER);
        card.add(titleLbl, BorderLayout.SOUTH);

        return card;
    }

    // ──────────────────────────────────────────────────────────────
    //  ACTION CARD  (same height as stat card, no oval, colored)
    // ──────────────────────────────────────────────────────────────
    private JPanel buildActionCard(String emoji, String name, String desc, Color accent, ActionListener action) {
        Color tint = blend(accent, Color.WHITE, 0.85f);

        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                    public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
                    public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? blend(BG_CARD, accent, 0.04f) : BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_LIGHT, 12),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        // Tinted rounded icon box
        JPanel iconBox = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(tint);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(36, 36));

        JLabel iconLbl = new JLabel(emoji);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        iconBox.add(iconLbl);

        // Text block
        JPanel textBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        textBlock.setOpaque(false);

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        nameLbl.setForeground(TEXT_PRIMARY);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        descLbl.setForeground(TEXT_SECONDARY);

        textBlock.add(nameLbl);
        textBlock.add(descLbl);

        card.add(iconBox,   BorderLayout.WEST);
        card.add(textBlock, BorderLayout.CENTER);

        return card;
    }

    // ──────────────────────────────────────────────────────────────
    //  NAV DELEGATES
    // ──────────────────────────────────────────────────────────────
    private void showPOS()            { swap(new POSPanel(currentUser)); }
    private void showInventory()      { swap(new InventoryPanel(currentUser)); }
    private void showUserManagement() { swap(new UserManagementPanel(currentUser)); }
    private void showOrders()         { swap(new OrdersPanel(currentUser)); }
    private void showReports()        { swap(new ReportsPanel(currentUser)); }
    private void showSettings()       { swap(new SettingsPanel(currentUser)); }

    private void swap(JComponent panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ──────────────────────────────────────────────────────────────
    //  HELPERS
    // ──────────────────────────────────────────────────────────────
    private String getTimeOfDay() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) return "morning";
        if (hour < 17) return "afternoon";
        return "evening";
    }

    private String firstWord(String name) {
        if (name == null || name.isBlank()) return "there";
        return name.trim().split("\\s+")[0];
    }

    private Color blend(Color c, Color target, float t) {
        int r = (int)(c.getRed()   + t * (target.getRed()   - c.getRed()));
        int g = (int)(c.getGreen() + t * (target.getGreen() - c.getGreen()));
        int b = (int)(c.getBlue()  + t * (target.getBlue()  - c.getBlue()));
        return new Color(
            Math.max(0, Math.min(255, r)),
            Math.max(0, Math.min(255, g)),
            Math.max(0, Math.min(255, b))
        );
    }

    // ──────────────────────────────────────────────────────────────
    //  INNER: Rounded border for cards
    // ──────────────────────────────────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int   radius;

        RoundedBorder(Color color, int radius) {
            this.color  = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
        @Override public boolean isBorderOpaque()            { return false; }
    }
}