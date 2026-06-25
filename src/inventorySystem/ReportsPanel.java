package inventorySystem;

import inventorySystem.ProductDAO;
import inventorySystem.OrderDAO;
import inventorySystem.User;
import java.awt.*;
import javax.swing.*;
import java.text.NumberFormat;
import java.util.List;

public class ReportsPanel extends JPanel {
    private User currentUser;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
    private JTextArea reportArea;
    
    public ReportsPanel(User user) {
        this.currentUser = user;
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();
        
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 245));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        generateInventoryReport();
    }
    
    private void initializeUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("📊 Reports");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Report type selector
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlPanel.setOpaque(false);
        
        String[] reportTypes = {"Inventory Report", "Sales Report", "Low Stock Report"};
        JComboBox<String> cmbReportType = new JComboBox<>(reportTypes);
        cmbReportType.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        cmbReportType.setPreferredSize(new Dimension(150, 30));
        
        JButton generateBtn = new JButton("📄 Generate");
        generateBtn.setBackground(new Color(41, 128, 185));
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        generateBtn.addActionListener(e -> {
            String selected = (String) cmbReportType.getSelectedItem();
            switch (selected) {
                case "Inventory Report":
                    generateInventoryReport();
                    break;
                case "Sales Report":
                    generateSalesReport();
                    break;
                case "Low Stock Report":
                    generateLowStockReport();
                    break;
            }
        });
        
        controlPanel.add(cmbReportType);
        controlPanel.add(generateBtn);
        headerPanel.add(controlPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Report display area
        reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setEditable(false);
        reportArea.setBackground(Color.WHITE);
        reportArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Report Output"));
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void generateInventoryReport() {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(60)).append("\n");
        report.append("  📦 INVENTORY REPORT\n");
        report.append("  Generated: ").append(new java.util.Date()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        List<inventorySystem.Product> products = productDAO.getAllProducts();
        
        report.append(String.format("%-4s %-12s %-20s %-10s %-12s%n", 
            "ID", "Code", "Product Name", "Quantity", "Price"));
        report.append("-".repeat(60)).append("\n");
        
        int totalItems = 0;
        double totalValue = 0;
        
        for (inventorySystem.Product product : products) {
            report.append(String.format("%-4d %-12s %-20s %-10d %-12s%n",
                product.getProductId(),
                product.getProductCode(),
                product.getProductName().length() > 20 ? product.getProductName().substring(0, 20) : product.getProductName(),
                product.getQuantity(),
                currencyFormat.format(product.getUnitPrice())));
            totalItems += product.getQuantity();
            totalValue += product.getUnitPrice().doubleValue() * product.getQuantity();
        }
        
        report.append("-".repeat(60)).append("\n");
        report.append("Total Products: ").append(products.size()).append("\n");
        report.append("Total Items: ").append(totalItems).append("\n");
        report.append("Total Inventory Value: ").append(currencyFormat.format(totalValue)).append("\n");
        report.append("=".repeat(60));
        
        reportArea.setText(report.toString());
    }
    
    private void generateSalesReport() {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(60)).append("\n");
        report.append("  📋 SALES REPORT\n");
        report.append("  Generated: ").append(new java.util.Date()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        List<Order> orders = orderDAO.getRecentOrders(1000);
        
        if (orders.isEmpty()) {
            report.append("No orders found.\n");
        } else {
            report.append(String.format("%-10s %-15s %-12s %-10s%n", 
                "Order #", "Customer", "Amount", "Date"));
            report.append("-".repeat(60)).append("\n");
            
            double totalSales = 0;
            for (Order order : orders) {
                report.append(String.format("%-10s %-15s %-12s %-10s%n",
                    order.getOrderNumber(),
                    order.getCustomerName().length() > 15 ? order.getCustomerName().substring(0, 15) : order.getCustomerName(),
                    currencyFormat.format(order.getTotalAmount()),
                    order.getOrderDate().toString().substring(0, 10)));
                totalSales += order.getTotalAmount().doubleValue();
            }
            
            report.append("-".repeat(60)).append("\n");
            report.append("Total Orders: ").append(orders.size()).append("\n");
            report.append("Total Sales: ").append(currencyFormat.format(totalSales)).append("\n");
            report.append("Average Order Value: ").append(currencyFormat.format(totalSales / orders.size())).append("\n");
        }
        
        report.append("=".repeat(60));
        reportArea.setText(report.toString());
    }
    
    private void generateLowStockReport() {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(60)).append("\n");
        report.append("  ⚠️ LOW STOCK REPORT\n");
        report.append("  Generated: ").append(new java.util.Date()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        List<inventorySystem.Product> products = productDAO.getAllProducts();
        boolean hasLowStock = false;
        
        report.append(String.format("%-4s %-12s %-20s %-10s %-10s%n", 
            "ID", "Code", "Product Name", "Current", "Reorder"));
        report.append("-".repeat(60)).append("\n");
        
        for (inventorySystem.Product product : products) {
            if (product.getQuantity() <= product.getReorderLevel()) {
                report.append(String.format("%-4d %-12s %-20s %-10d %-10d%n",
                    product.getProductId(),
                    product.getProductCode(),
                    product.getProductName().length() > 20 ? product.getProductName().substring(0, 20) : product.getProductName(),
                    product.getQuantity(),
                    product.getReorderLevel()));
                hasLowStock = true;
            }
        }
        
        if (!hasLowStock) {
            report.append("✅ All products have sufficient stock levels.\n");
        }
        
        report.append("=".repeat(60));
        reportArea.setText(report.toString());
    }
}