package inventorySystem;

import inventorySystem.ProductDAO;
import inventorySystem.Product;
import inventorySystem.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;

public class InventoryPanel extends JPanel {
    private User currentUser;
    private ProductDAO productDAO;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JLabel lblTotalProducts, lblTotalQuantity, lblLowStock;
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
    
    public InventoryPanel(User user) {
        this.currentUser = user;
        this.productDAO = new ProductDAO();
        
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 245));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        loadProducts();
        updateStats();
    }
    
    private void initializeUI() {
        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        statsPanel.setOpaque(false);
        
        lblTotalProducts = createStatCard("Total Products", "0", new Color(52, 152, 219));
        lblTotalQuantity = createStatCard("Total Stock", "0", new Color(46, 204, 113));
        lblLowStock = createStatCard("Low Stock Items", "0", new Color(231, 76, 60));
        
        statsPanel.add(lblTotalProducts);
        statsPanel.add(lblTotalQuantity);
        statsPanel.add(lblLowStock);
        
        add(statsPanel, BorderLayout.NORTH);
        
        // Center Panel - Product Table
        String[] columns = {"ID", "Product Code", "Product Name", "Category", "Quantity", "Unit Price", "Reorder Level", "Supplier", "Location"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setFont(new Font("Segoe UI Emoji Emoji", Font.PLAIN, 12));
        productTable.setRowHeight(30);
        productTable.getTableHeader().setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(new Color(41, 128, 185));
        productTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Product Inventory"));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
        
        // Bottom Panel - Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JButton addBtn = createActionButton("➕ Add Product", new Color(46, 204, 113));
        JButton updateBtn = createActionButton("📦 Update Stock", new Color(52, 152, 219));
        JButton searchBtn = createActionButton("🔍 Search", new Color(155, 89, 182));
        JButton refreshBtn = createActionButton("🔄 Refresh", new Color(241, 196, 15));
        
        addBtn.addActionListener(e -> showAddProductDialog());
        updateBtn.addActionListener(e -> showUpdateStockDialog());
        searchBtn.addActionListener(e -> showSearchDialog());
        refreshBtn.addActionListener(e -> {
            loadProducts();
            updateStats();
        });
        
        actionPanel.add(addBtn);
        actionPanel.add(updateBtn);
        actionPanel.add(searchBtn);
        actionPanel.add(refreshBtn);
        
        add(actionPanel, BorderLayout.SOUTH);
    }
    
    private JLabel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(127, 140, 141));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return valueLabel;
    }
    
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));
        return button;
    }
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();
        
        for (Product product : products) {
            Object[] row = {
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                product.getCategory(),
                product.getQuantity(),
                currencyFormat.format(product.getUnitPrice()),
                product.getReorderLevel(),
                product.getSupplier(),
                product.getLocation()
            };
            tableModel.addRow(row);
        }
    }
    
    private void updateStats() {
        lblTotalProducts.setText(String.valueOf(productDAO.getTotalProducts()));
        lblTotalQuantity.setText(String.valueOf(productDAO.getTotalQuantity()));
        lblLowStock.setText(String.valueOf(productDAO.getLowStockCount()));
    }
    
    private void showAddProductDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Product", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField txtCode = new JTextField(20);
        JTextField txtName = new JTextField(20);
        JTextField txtCategory = new JTextField(20);
        JTextField txtQuantity = new JTextField(20);
        JTextField txtPrice = new JTextField(20);
        JTextField txtReorderLevel = new JTextField(20);
        JTextField txtSupplier = new JTextField(20);
        JTextField txtLocation = new JTextField(20);
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Product Code:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtCode, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtCategory, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtQuantity, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Unit Price:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtPrice, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(new JLabel("Reorder Level:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtReorderLevel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        dialog.add(new JLabel("Supplier:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtSupplier, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        dialog.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtLocation, gbc);
        
        JButton saveBtn = new JButton("Save Product");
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
        
        gbc.gridx = 0; gbc.gridy = 8;
        gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);
        
        saveBtn.addActionListener(e -> {
            try {
                Product product = new Product();
                product.setProductCode(txtCode.getText());
                product.setProductName(txtName.getText());
                product.setCategory(txtCategory.getText());
                product.setQuantity(Integer.parseInt(txtQuantity.getText()));
                product.setUnitPrice(new BigDecimal(txtPrice.getText()));
                product.setReorderLevel(Integer.parseInt(txtReorderLevel.getText()));
                product.setSupplier(txtSupplier.getText());
                product.setLocation(txtLocation.getText());
                product.setCreatedBy(currentUser.getUserId());
                
                if (productDAO.addProduct(product)) {
                    JOptionPane.showMessageDialog(dialog, "Product added successfully!");
                    dialog.dispose();
                    loadProducts();
                    updateStats();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add product!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input! Please check all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void showUpdateStockDialog() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product first!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        String productName = (String) tableModel.getValueAt(selectedRow, 2);
        int currentQty = (int) tableModel.getValueAt(selectedRow, 4);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Stock - " + productName, true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblCurrent = new JLabel("Current Quantity: " + currentQty);
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"IN (Add Stock)", "OUT (Remove Stock)"});
        JTextField txtQuantity = new JTextField(10);
        JTextArea txtNotes = new JTextArea(3, 20);
        txtNotes.setLineWrap(true);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(lblCurrent, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Transaction Type:"), gbc);
        gbc.gridx = 1;
        dialog.add(cmbType, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtQuantity, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        dialog.add(new JScrollPane(txtNotes), gbc);

        JButton updateBtn = new JButton("Update Stock");
        updateBtn.setBackground(new Color(52, 152, 219));
        updateBtn.setForeground(Color.WHITE);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(149, 165, 166));
        cancelBtn.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(buttonPanel, gbc);
        
        updateBtn.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(txtQuantity.getText());
                String type = cmbType.getSelectedItem().toString().startsWith("IN") ? "IN" : "OUT";
                String notes = txtNotes.getText();
                
                if (productDAO.updateProductQuantity(productId, quantity, type, currentUser.getUserId(), notes)) {
                    JOptionPane.showMessageDialog(dialog, "Stock updated successfully!");
                    dialog.dispose();
                    loadProducts();
                    updateStats();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update stock! Insufficient stock for OUT transaction.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void showSearchDialog() {
        String keyword = JOptionPane.showInputDialog(this, "Enter product name, code, or category to search:");
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Product> products = productDAO.searchProducts(keyword);
            tableModel.setRowCount(0);
            for (Product product : products) {
                Object[] row = {
                    product.getProductId(),
                    product.getProductCode(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getQuantity(),
                    currencyFormat.format(product.getUnitPrice()),
                    product.getReorderLevel(),
                    product.getSupplier(),
                    product.getLocation()
                };
                tableModel.addRow(row);
            }
            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No products found!", "Search Result", JOptionPane.INFORMATION_MESSAGE);
                loadProducts();
            }
        }
    }
}