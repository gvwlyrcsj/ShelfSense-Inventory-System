package inventorySystem;

import inventorySystem.OrderDAO;
import inventorySystem.Order;
import inventorySystem.OrderItem;
import inventorySystem.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;

public class OrdersPanel extends JPanel {
    private User currentUser;
    private OrderDAO orderDAO;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
    
    public OrdersPanel(User user) {
        this.currentUser = user;
        this.orderDAO = new OrderDAO();
        
        setLayout(new BorderLayout());
        setBackground(new Color(236, 240, 245));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        loadOrders();
    }
    
    private void initializeUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("📋 Order History");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadOrders());
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Orders Table
        String[] columns = {"Order ID", "Order #", "Customer", "Total", "Payment", "Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ordersTable = new JTable(tableModel);
        ordersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ordersTable.setRowHeight(30);
        ordersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        ordersTable.getTableHeader().setBackground(new Color(41, 128, 185));
        ordersTable.getTableHeader().setForeground(Color.WHITE);
        
        // Double click to view order details
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = ordersTable.rowAtPoint(evt.getPoint());
                if (row >= 0) {
                    int orderId = (int) tableModel.getValueAt(row, 0);
                    showOrderDetails(orderId);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("All Orders"));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadOrders() {
        tableModel.setRowCount(0);
        List<Order> orders = orderDAO.getRecentOrders(1000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        for (Order order : orders) {
            Object[] row = {
                order.getOrderId(),
                order.getOrderNumber(),
                order.getCustomerName(),
                currencyFormat.format(order.getTotalAmount()),
                order.getPaymentMethod(),
                sdf.format(order.getOrderDate()),
                order.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    private void showOrderDetails(int orderId) {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) return;
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Order Details - " + order.getOrderNumber(), true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        // Order Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoPanel.setBackground(Color.WHITE);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        infoPanel.add(new JLabel("Order Number:"));
        infoPanel.add(new JLabel(order.getOrderNumber()));
        infoPanel.add(new JLabel("Customer:"));
        infoPanel.add(new JLabel(order.getCustomerName()));
        infoPanel.add(new JLabel("Date:"));
        infoPanel.add(new JLabel(sdf.format(order.getOrderDate())));
        infoPanel.add(new JLabel("Payment Method:"));
        infoPanel.add(new JLabel(order.getPaymentMethod()));
        infoPanel.add(new JLabel("Status:"));
        infoPanel.add(new JLabel(order.getStatus()));
        
        dialog.add(infoPanel, BorderLayout.NORTH);
        
        // Items Table
        String[] columns = {"Product", "Quantity", "Unit Price", "Total"};
        DefaultTableModel itemModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable itemTable = new JTable(itemModel);
        itemTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemTable.setRowHeight(30);
        itemTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        for (OrderItem item : order.getItems()) {
            Object[] row = {
                item.getProductName(),
                item.getQuantity(),
                currencyFormat.format(item.getUnitPrice()),
                currencyFormat.format(item.getTotalPrice())
            };
            itemModel.addRow(row);
        }
        
        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Order Items"));
        dialog.add(scrollPane, BorderLayout.CENTER);
        
        // Total Panel
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(Color.WHITE);
        totalPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel totalLabel = new JLabel("Total Amount: " + currencyFormat.format(order.getTotalAmount()));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(new Color(41, 128, 185));
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalPanel.add(totalLabel, BorderLayout.EAST);
        
        dialog.add(totalPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
}