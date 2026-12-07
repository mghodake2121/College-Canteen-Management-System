import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class Inventory extends JPanel {

    private JComboBox<String> foodBox;
    private JTextField quantityField;
    private JTextField remarksField;

    private JLabel totalStockLabel;
    private JLabel lowStockLabel;
    private JLabel outOfStockLabel;

    private DefaultTableModel stockModel;
    private DefaultTableModel historyModel;

    private ArrayList<Object[]> stockList = new ArrayList<>();

    private final Color NAVY = new Color(25, 55, 85);
    private final Color BACKGROUND = new Color(240, 244, 248);
    private final Color GREEN = new Color(22, 130, 70);
    private final Color ORANGE = new Color(210, 120, 20);
    private final Color RED = new Color(190, 40, 40);

    public Inventory() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // Heading
        JLabel heading = new JLabel("Inventory Management");

        heading.setFont(
                new Font("Arial", Font.BOLD, 28));

        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Monitor and manage canteen stock");

        JPanel headingPanel = new JPanel(
                new GridLayout(2, 1, 5, 5));

        headingPanel.setBackground(BACKGROUND);

        headingPanel.add(heading);
        headingPanel.add(subtitle);

        // Statistics cards
        totalStockLabel = new JLabel("0");
        lowStockLabel = new JLabel("0");
        outOfStockLabel = new JLabel("0");

        JPanel cardsPanel = new JPanel(
                new GridLayout(1, 3, 15, 15));

        cardsPanel.setBackground(BACKGROUND);

        cardsPanel.add(createCard(
                "Total Stock", totalStockLabel, NAVY));

        cardsPanel.add(createCard(
                "Low Stock", lowStockLabel, ORANGE));

        cardsPanel.add(createCard(
                "Out of Stock", outOfStockLabel, RED));

        // Restock form
        foodBox = new JComboBox<>();

        quantityField = new JTextField();

        remarksField = new JTextField();

        JPanel formPanel = new JPanel(
                new GridLayout(2, 3, 10, 10));

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
                new EmptyBorder(15, 15, 15, 15));

        formPanel.add(new JLabel("Select Food"));
        formPanel.add(new JLabel("Add Quantity"));
        formPanel.add(new JLabel("Remarks"));

        formPanel.add(foodBox);
        formPanel.add(quantityField);
        formPanel.add(remarksField);

        // Buttons
        JButton restockButton =
                createButton("Restock Food");

        JButton refreshButton =
                createButton("Refresh");

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 2, 10, 10));

        buttonPanel.setBackground(BACKGROUND);

        buttonPanel.add(restockButton);
        buttonPanel.add(refreshButton);

        // Top section
        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setBackground(BACKGROUND);

        headingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(headingPanel);
        topPanel.add(Box.createVerticalStrut(15));

        topPanel.add(cardsPanel);
        topPanel.add(Box.createVerticalStrut(15));

        topPanel.add(formPanel);
        topPanel.add(Box.createVerticalStrut(10));

        topPanel.add(buttonPanel);

        // Current stock table
        String[] stockColumns = {
                "Food ID",
                "Food Name",
                "Category",
                "Available Stock",
                "Status"
        };

        stockModel = createTableModel(stockColumns);

        JTable stockTable = new JTable(stockModel);

        styleTable(stockTable);

        // Stock status colors
        stockTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column);

                String status = String.valueOf(value);

                if (isSelected) {

                    component.setForeground(
                            table.getSelectionForeground());

                } else if ("Available".equals(status)) {

                    component.setForeground(GREEN);

                } else if ("Low Stock".equals(status)) {

                    component.setForeground(ORANGE);

                } else {

                    component.setForeground(RED);
                }

                component.setFont(
                        new Font("Arial", Font.BOLD, 13));

                return component;
            }
        });

        // Transaction history table
        String[] historyColumns = {
                "Transaction ID",
                "Food Name",
                "Type",
                "Quantity",
                "Date & Time",
                "Remarks"
        };

        historyModel = createTableModel(historyColumns);

        JTable historyTable = new JTable(historyModel);

        styleTable(historyTable);

        // IN and OUT transaction colors
        historyTable.getColumnModel()
                .getColumn(2)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column);

                if (isSelected) {

                    component.setForeground(
                            table.getSelectionForeground());

                } else if ("IN".equals(String.valueOf(value))) {

                    component.setForeground(GREEN);

                } else {

                    component.setForeground(RED);
                }

                component.setFont(
                        new Font("Arial", Font.BOLD, 13));

                return component;
            }
        });

        // Inventory tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(
                new Font("Arial", Font.BOLD, 14));

        tabs.addTab(
                "Current Stock",
                new JScrollPane(stockTable));

        tabs.addTab(
                "Stock Transaction History",
                new JScrollPane(historyTable));

        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Button events
        restockButton.addActionListener(
                e -> restockFood());

        refreshButton.addActionListener(
                e -> loadInventory());

        // Load database records
        loadInventory();
    }

    // Create statistics card
    private JPanel createCard(
            String title, JLabel value, Color color) {

        JPanel card = new JPanel(
                new BorderLayout(5, 10));

        card.setBackground(Color.WHITE);

        card.setBorder(
                new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.PLAIN, 15));

        value.setFont(
                new Font("Arial", Font.BOLD, 30));

        value.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // Create professional button
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 14));

        button.setFocusPainted(false);

        button.setPreferredSize(
                new Dimension(150, 40));

        return button;
    }

    // Create non-editable table model
    private DefaultTableModel createTableModel(
            String[] columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };
    }

    // Professional table design
    private void styleTable(JTable table) {

        table.setRowHeight(30);

        table.setFont(
                new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setFillsViewportHeight(true);
    }

    // Load inventory from MySQL
    private void loadInventory() {

        try {

            ArrayList<Object[]> latestStock =
                    InventoryDAO.getStockDetails();

            ArrayList<Object[]> history =
                    InventoryDAO.getTransactionHistory();

            long totalStock = 0;

            int lowStock = 0;
            int outOfStock = 0;

            stockList = latestStock;

            foodBox.removeAllItems();

            stockModel.setRowCount(0);

            for (Object[] row : stockList) {

                stockModel.addRow(row);

                foodBox.addItem(
                        row[0] + " - " + row[1]);

                totalStock +=
                        ((Number) row[3]).longValue();

                if ("Low Stock".equals(row[4])) {

                    lowStock++;

                } else if ("Out of Stock".equals(row[4])) {

                    outOfStock++;
                }
            }

            historyModel.setRowCount(0);

            for (Object[] row : history) {

                historyModel.addRow(row);
            }

            totalStockLabel.setText(
                    String.valueOf(totalStock));

            lowStockLabel.setText(
                    String.valueOf(lowStock));

            outOfStockLabel.setText(
                    String.valueOf(outOfStock));

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load inventory: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Restock selected food item
    private void restockFood() {

        int index = foodBox.getSelectedIndex();

        if (index < 0 || index >= stockList.size()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a food item.");

            return;
        }

        try {

            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            if (quantity <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Quantity must be greater than zero.");

                return;
            }

            Object[] selectedFood = stockList.get(index);

            int foodId =
                    ((Number) selectedFood[0]).intValue();

            String foodName =
                    selectedFood[1].toString();

            String remarks =
                    remarksField.getText().trim();

            if (remarks.length() > 255) {

                JOptionPane.showMessageDialog(
                        this,
                        "Remarks cannot exceed 255 characters.");

                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Food: " + foodName
                            + "\nAdd Quantity: " + quantity
                            + "\n\nConfirm restock?",
                    "Confirm Restock",
                    JOptionPane.YES_NO_OPTION);

            if (choice != JOptionPane.YES_OPTION) {

                return;
            }

            if (InventoryDAO.restockFood(
                    foodId, quantity, remarks)) {

                quantityField.setText("");
                remarksField.setText("");

                loadInventory();

                JOptionPane.showMessageDialog(
                        this,
                        "Stock updated successfully!\n"
                                + foodName + ": +" + quantity,
                        "Restock Successful",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid quantity.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to restock food: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}

class InventoryDAO {

    private static final int LOW_STOCK_LIMIT = 10;

    // Retrieve all current stock details
    public static ArrayList<Object[]> getStockDetails()
            throws SQLException {

        ArrayList<Object[]> stockList = new ArrayList<>();

        String sql =
                "SELECT food_id, food_name, category, stock "
                + "FROM food_items ORDER BY food_id";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                int stock = rs.getInt("stock");

                String status;

                if (stock == 0) {

                    status = "Out of Stock";

                } else if (stock <= LOW_STOCK_LIMIT) {

                    status = "Low Stock";

                } else {

                    status = "Available";
                }

                stockList.add(new Object[] {

                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getString("category"),
                        stock,
                        status
                });
            }
        }

        return stockList;
    }

    // Restock food item
    public static boolean restockFood(
            int foodId, int quantity, String remarks)
            throws SQLException {

        if (quantity <= 0) {

            throw new SQLException(
                    "Quantity must be greater than zero.");
        }

        String updateSQL =
                "UPDATE food_items "
                + "SET stock = stock + ? "
                + "WHERE food_id = ?";

        String inventorySQL =
                "INSERT INTO inventory "
                + "(food_id, transaction_type, quantity, remarks) "
                + "VALUES (?, 'IN', ?, ?)";

        try (Connection con =
                     DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try (
                PreparedStatement updatePS =
                        con.prepareStatement(updateSQL);

                PreparedStatement inventoryPS =
                        con.prepareStatement(inventorySQL)
            ) {

                // Increase food stock
                updatePS.setInt(1, quantity);
                updatePS.setInt(2, foodId);

                int updated = updatePS.executeUpdate();

                if (updated != 1) {

                    throw new SQLException(
                            "Food item not found.");
                }

                // Record stock IN transaction
                inventoryPS.setInt(1, foodId);
                inventoryPS.setInt(2, quantity);

                inventoryPS.setString(
                        3,
                        remarks == null || remarks.isBlank()
                                ? "Stock replenishment"
                                : remarks);

                inventoryPS.executeUpdate();

                con.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                try {

                    con.rollback();

                } catch (SQLException rollbackError) {

                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // Get total available stock
    public static long getTotalStock()
            throws SQLException {

        return FoodDAO.getTotalStock();
    }

    // Count low stock food items
    public static int getLowStockCount()
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM food_items "
                + "WHERE stock > 0 AND stock <= ?";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            ps.setInt(1, LOW_STOCK_LIMIT);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Count out of stock food items
    public static int getOutOfStockCount()
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM food_items "
                + "WHERE stock = 0";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {

                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Retrieve stock transaction history
    public static ArrayList<Object[]> getTransactionHistory()
            throws SQLException {

        ArrayList<Object[]> history = new ArrayList<>();

        String sql =
                "SELECT i.inventory_id, f.food_name, "
                + "i.transaction_type, i.quantity, "
                + "i.transaction_date, i.remarks "
                + "FROM inventory i "
                + "JOIN food_items f "
                + "ON i.food_id = f.food_id "
                + "ORDER BY i.inventory_id DESC";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                history.add(new Object[] {

                        rs.getInt("inventory_id"),
                        rs.getString("food_name"),
                        rs.getString("transaction_type"),
                        rs.getInt("quantity"),
                        rs.getTimestamp("transaction_date"),
                        rs.getString("remarks")
                });
            }
        }

        return history;
    }
}
