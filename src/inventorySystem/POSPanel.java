package inventorySystem;

import inventorySystem.ProductDAO;
import inventorySystem.OrderDAO;
import inventorySystem.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

public class POSPanel extends JPanel {
    private User currentUser;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private JTable productTable, cartTable;
    private DefaultTableModel productTableModel, cartTableModel;
    private JLabel lblTotalProducts, lblTotalQuantity, lblLowStock, lblCartTotal, lblChange;
    private JTextField txtSearch, txtPaymentAmount;
    private JComboBox<String> cmbPaymentMethod;
    private List<CartItem> cartItems = new ArrayList<>();
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
    private BigDecimal currentTotal = BigDecimal.ZERO;

    public POSPanel(User user) {
        this.currentUser = user;
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 245));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeUI();
        loadProducts();
        updateStats();
    }

    private void initializeUI() {
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setDividerLocation(800);
        mainSplitPane.setResizeWeight(0.6);

        JPanel leftPanel = createProductPanel();
        mainSplitPane.setLeftComponent(leftPanel);

        JPanel rightPanel = createCartPanel();
        mainSplitPane.setRightComponent(rightPanel);

        add(mainSplitPane, BorderLayout.CENTER);
    }

    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);

        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        statsPanel.add(createStatCard("Total Products", "0", new Color(52, 152, 219)));
        statsPanel.add(createStatCard("Total Stock",    "0", new Color(46, 204, 113)));
        statsPanel.add(createStatCard("Low Stock",      "0", new Color(231, 76, 60)));

        panel.add(statsPanel, BorderLayout.NORTH);

        // Search Panel - Made smaller
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("🔍");
        searchLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        
        txtSearch = new JTextField(20);  // Reduced column width
        txtSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        txtSearch.setMaximumSize(new Dimension(200, 25));
        txtSearch.setPreferredSize(new Dimension(200, 25));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search products...");

        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(new Color(52, 152, 219));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchBtn.setPreferredSize(new Dimension(80, 25));

        searchBtn.addActionListener(e -> searchProducts());
        txtSearch.addActionListener(e -> searchProducts());

        searchPanel.add(searchLabel);
        searchPanel.add(txtSearch);
        searchPanel.add(searchBtn);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Product Table
        String[] columns = {"ID", "Code", "Name", "Category", "Qty", "Price", "Action"};
        productTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        productTable = new JTable(productTableModel);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productTable.setRowHeight(35);
        productTable.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(new Color(41, 128, 185));
        productTable.getTableHeader().setForeground(Color.WHITE);

        productTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        productTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Product Inventory"));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(248, 249, 250));

        // Cart Title
        JLabel cartTitle = new JLabel("🛒 Shopping Cart");
        cartTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        cartTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(cartTitle, BorderLayout.NORTH);

        // Cart Table
        String[] cartColumns = {"Product", "Qty", "Price", "Total", "Action"};
        cartTableModel = new DefaultTableModel(cartColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        cartTable = new JTable(cartTableModel);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cartTable.setRowHeight(30);
        cartTable.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        cartTable.getTableHeader().setBackground(new Color(52, 152, 219));
        cartTable.getTableHeader().setForeground(Color.WHITE);

        cartTable.getColumn("Action").setCellRenderer(new ButtonRenderer("Remove"));
        cartTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), "Remove"));

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setPreferredSize(new Dimension(400, 200));
        panel.add(cartScroll, BorderLayout.CENTER);

        // Cart Total
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        totalPanel.setBackground(new Color(248, 249, 250));

        lblCartTotal = new JLabel("Total: ₱0.00");
        lblCartTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblCartTotal.setForeground(new Color(41, 128, 185));
        lblCartTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        totalPanel.add(lblCartTotal, BorderLayout.EAST);

        // Checkout Panel
        JPanel checkoutPanel = new JPanel(new GridBagLayout());
        checkoutPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        checkoutPanel.setBackground(Color.WHITE);

        // Payment Method label
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        gbc.gridwidth = 1;
        checkoutPanel.add(new JLabel("Payment Method:"), gbc);

        // Payment Method combo
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1; 
        gbc.gridy = 0; 
        gbc.gridwidth = 1;
        cmbPaymentMethod = new JComboBox<>(new String[]{"CASH", "CARD", "GCASH", "PAYMAYA"});
        cmbPaymentMethod.setPreferredSize(new Dimension(150, 30));
        checkoutPanel.add(cmbPaymentMethod, gbc);

        // Amount Paid label
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        gbc.gridy = 1; 
        gbc.gridwidth = 1;
        checkoutPanel.add(new JLabel("Amount Paid:"), gbc);

        // Amount Paid field
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1; 
        gbc.gridy = 1; 
        gbc.gridwidth = 1;
        txtPaymentAmount = new JTextField(15);
        txtPaymentAmount.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        txtPaymentAmount.setHorizontalAlignment(JTextField.RIGHT);
        txtPaymentAmount.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calculateChange();
            }
        });
        checkoutPanel.add(txtPaymentAmount, gbc);

        // Change label
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        gbc.gridy = 2; 
        gbc.gridwidth = 1;
        checkoutPanel.add(new JLabel("Change:"), gbc);

        // Change value
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1; 
        gbc.gridy = 2; 
        gbc.gridwidth = 1;
        lblChange = new JLabel("₱0.00");
        lblChange.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblChange.setForeground(new Color(46, 204, 113));
        lblChange.setHorizontalAlignment(SwingConstants.RIGHT);
        checkoutPanel.add(lblChange, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton clearBtn = new JButton("🗑️ Clear Cart");
        clearBtn.setBackground(new Color(231, 76, 60));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearCart());

        JButton checkoutBtn = new JButton("💰 Checkout");
        checkoutBtn.setBackground(new Color(46, 204, 113));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        checkoutBtn.setFocusPainted(false);
        checkoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        checkoutBtn.addActionListener(e -> processCheckout());

        buttonPanel.add(clearBtn);
        buttonPanel.add(checkoutBtn);

        // Buttons span both columns
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        gbc.gridy = 3; 
        gbc.gridwidth = 2;
        checkoutPanel.add(buttonPanel, gbc);

        // Wrap totalPanel and checkoutPanel into one south wrapper
        JPanel southWrapper = new JPanel(new BorderLayout());
        southWrapper.setBackground(new Color(248, 249, 250));
        southWrapper.add(totalPanel, BorderLayout.NORTH);
        southWrapper.add(checkoutPanel, BorderLayout.CENTER);

        panel.add(southWrapper, BorderLayout.SOUTH);

        return panel;
    }

    private void calculateChange() {
        try {
            String amountText = txtPaymentAmount.getText().trim();
            if (!amountText.isEmpty()) {
                BigDecimal payment = new BigDecimal(amountText);
                BigDecimal change = payment.subtract(currentTotal);

                if (change.compareTo(BigDecimal.ZERO) >= 0) {
                    lblChange.setText(currencyFormat.format(change));
                    lblChange.setForeground(new Color(46, 204, 113));
                } else {
                    lblChange.setText(currencyFormat.format(change));
                    lblChange.setForeground(new Color(231, 76, 60));
                }
            } else {
                lblChange.setText("₱0.00");
                lblChange.setForeground(new Color(46, 204, 113));
            }
        } catch (NumberFormatException e) {
            // Invalid input, ignore
        }
    }

    private void loadProducts() {
        productTableModel.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();

        for (Product product : products) {
            Object[] row = {
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                product.getCategory(),
                product.getQuantity(),
                currencyFormat.format(product.getUnitPrice()),
                "Add to Cart"
            };
            productTableModel.addRow(row);
        }
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }

        productTableModel.setRowCount(0);
        List<Product> products = productDAO.searchProducts(keyword);

        for (Product product : products) {
            Object[] row = {
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                product.getCategory(),
                product.getQuantity(),
                currencyFormat.format(product.getUnitPrice()),
                "Add to Cart"
            };
            productTableModel.addRow(row);
        }
    }

    private void updateStats() {
        lblTotalProducts.setText(String.valueOf(productDAO.getTotalProducts()));
        lblTotalQuantity.setText(String.valueOf(productDAO.getTotalQuantity()));
        lblLowStock.setText(String.valueOf(productDAO.getLowStockCount()));
    }

    private void addToCart(int productId, String productName, int quantity, BigDecimal price) {
        for (CartItem item : cartItems) {
            if (item.getProductId() == productId) {
                item.setQuantity(item.getQuantity() + quantity);
                item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                updateCartTable();
                return;
            }
        }

        CartItem newItem = new CartItem(productId, productName, quantity, price);
        cartItems.add(newItem);
        updateCartTable();
    }

    private void updateCartTable() {
        cartTableModel.setRowCount(0);
        currentTotal = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            Object[] row = {
                item.getProductName(),
                item.getQuantity(),
                currencyFormat.format(item.getUnitPrice()),
                currencyFormat.format(item.getTotalPrice()),
                "Remove"
            };
            cartTableModel.addRow(row);
            currentTotal = currentTotal.add(item.getTotalPrice());
        }

        lblCartTotal.setText("Total: " + currencyFormat.format(currentTotal));
        calculateChange();
    }

    private void clearCart() {
        cartItems.clear();
        updateCartTable();
        txtPaymentAmount.setText("");
        lblChange.setText("₱0.00");
        lblChange.setForeground(new Color(46, 204, 113));
    }

    private void removeFromCart(int index) {
        if (index >= 0 && index < cartItems.size()) {
            cartItems.remove(index);
            updateCartTable();
        }
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String paymentMethod = (String) cmbPaymentMethod.getSelectedItem();
        BigDecimal paymentAmount = BigDecimal.ZERO;

        try {
            String paymentText = txtPaymentAmount.getText().trim();
            if (paymentText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the amount paid!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            paymentAmount = new BigDecimal(paymentText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid payment amount!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BigDecimal change = paymentAmount.subtract(currentTotal);
        if (change.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(this,
                "Insufficient payment!\nAmount due: " + currencyFormat.format(currentTotal) +
                "\nAmount paid: " + currencyFormat.format(paymentAmount),
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder message = new StringBuilder();
        message.append("📋 ORDER SUMMARY\n");
        message.append("=================\n");
        message.append("Payment Method: ").append(paymentMethod).append("\n");
        message.append("Total Amount: ").append(currencyFormat.format(currentTotal)).append("\n");
        message.append("Payment: ").append(currencyFormat.format(paymentAmount)).append("\n");
        message.append("Change: ").append(currencyFormat.format(change)).append("\n");
        message.append("=================\n");
        message.append("Items: ").append(cartItems.size()).append("\n");

        int confirm = JOptionPane.showConfirmDialog(this, message.toString(), "Confirm Order", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Order order = new Order();
        order.setUserId(currentUser.getUserId());
        order.setCustomerName("Walk-in Customer");
        order.setTotalAmount(currentTotal);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentAmount(paymentAmount);
        order.setChangeAmount(change);
        order.setNotes("POS Transaction");

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem(
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice()
            );
            orderItems.add(orderItem);
        }

        int orderId = orderDAO.createOrder(order, orderItems);
        if (orderId > 0) {
            printReceipt(orderId, order, orderItems);

            JOptionPane.showMessageDialog(this,
                "✅ Order completed successfully!\nOrder #: " + order.getOrderNumber() +
                "\nChange: " + currencyFormat.format(change),
                "Success", JOptionPane.INFORMATION_MESSAGE);

            clearCart();
            loadProducts();
            updateStats();
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ Failed to process order!\nPlease check product quantities.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printReceipt(int orderId, Order order, List<OrderItem> items) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("  🏪 SHELFSENSE GROCERY POS  ");
        System.out.println("=".repeat(50));
        System.out.println("Order #: " + order.getOrderNumber());
        System.out.println("Date: " + new java.util.Date());
        System.out.println("Cashier: " + currentUser.getFullName());
        System.out.println("-".repeat(50));
        System.out.println("Item          Qty  Price    Total");
        System.out.println("-".repeat(50));

        for (OrderItem item : items) {
            System.out.printf("%-12s %3d  %6.2f   %6.2f%n",
                item.getProductName().length() > 12 ? item.getProductName().substring(0, 12) : item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice());
        }

        System.out.println("-".repeat(50));
        System.out.printf("TOTAL: %27.2f%n", order.getTotalAmount());
        System.out.printf("Payment: %26.2f%n", order.getPaymentAmount());
        System.out.printf("Change: %27.2f%n", order.getChangeAmount());
        System.out.println("=".repeat(50));
        System.out.println("  Thank you for shopping!  ");
        System.out.println("  Visit us again!  ");
        System.out.println("=".repeat(50) + "\n");
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(127, 140, 141));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        if (title.equals("Total Products")) {
            lblTotalProducts = valueLabel;
        } else if (title.equals("Total Stock")) {
            lblTotalQuantity = valueLabel;
        } else if (title.equals("Low Stock")) {
            lblLowStock = valueLabel;
        }

        return card;
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        private String text;

        public ButtonRenderer() {
            this.text = "Add to Cart";
            setOpaque(true);
            setBackground(new Color(46, 204, 113));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI Emoji", Font.BOLD, 10));
            setFocusPainted(false);
            setBorderPainted(false);
        }

        public ButtonRenderer(String text) {
            this.text = text;
            setOpaque(true);
            setBackground(new Color(231, 76, 60));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI Emoji", Font.BOLD, 10));
            setFocusPainted(false);
            setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText(text);
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private int row;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Add to Cart");
            button.setOpaque(true);
            button.setBackground(new Color(46, 204, 113));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 10));
            button.setFocusPainted(false);
            button.setBorderPainted(false);

            button.addActionListener(e -> {
                fireEditingStopped();
                int productId = (int) productTableModel.getValueAt(row, 0);
                String productName = (String) productTableModel.getValueAt(row, 2);
                String priceStr = ((String) productTableModel.getValueAt(row, 5)).replace("₱", "").replace(",", "");
                BigDecimal price = new BigDecimal(priceStr);
                int currentQty = (int) productTableModel.getValueAt(row, 4);

                String qtyStr = JOptionPane.showInputDialog(POSPanel.this,
                    "Enter quantity for " + productName + ":",
                    "Add to Cart", JOptionPane.QUESTION_MESSAGE);

                if (qtyStr != null && !qtyStr.isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(qtyStr);
                        if (quantity > 0 && quantity <= currentQty) {
                            addToCart(productId, productName, quantity, price);
                        } else if (quantity > currentQty) {
                            JOptionPane.showMessageDialog(POSPanel.this,
                                "Not enough stock! Available: " + currentQty,
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(POSPanel.this,
                            "Invalid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
        }

        public ButtonEditor(JCheckBox checkBox, String text) {
            super(checkBox);
            button = new JButton(text);
            button.setOpaque(true);
            button.setBackground(new Color(231, 76, 60));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 10));
            button.setFocusPainted(false);
            button.setBorderPainted(false);

            button.addActionListener(e -> {
                fireEditingStopped();
                removeFromCart(row);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.row = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return label;
        }
    }
}