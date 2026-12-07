import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.sql.*;

public class OrderManagement extends JPanel {

    private JComboBox<String> foodBox;
    private JTextField quantityField;

    private JLabel priceLabel;
    private JLabel stockLabel;
    private JLabel totalLabel;

    private JTable cartTable;
    private DefaultTableModel model;

    private ArrayList<FoodItem> foods = new ArrayList<>();
    private final ArrayList<OrderItem> cart = new ArrayList<>();

    private final Color NAVY = new Color(25, 55, 85);
    private final Color BACKGROUND = new Color(240, 244, 248);

    public OrderManagement() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("New Order");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(NAVY);

        // Food selection
        foodBox = new JComboBox<>();

        quantityField = new JTextField("1");

        priceLabel = new JLabel("Rs. 0");
        stockLabel = new JLabel("0");

        JPanel formPanel = new JPanel(
                new GridLayout(2, 4, 12, 12));

        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                new EmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Select Food"));
        formPanel.add(foodBox);

        formPanel.add(new JLabel("Price"));
        formPanel.add(priceLabel);

        formPanel.add(new JLabel("Quantity"));
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Available Stock"));
        formPanel.add(stockLabel);

        JButton addButton = createButton("Add to Cart");
        JButton removeButton = createButton("Remove Item");

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 2, 10, 10));

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);

        JPanel topPanel = new JPanel(
                new BorderLayout(10, 15));

        topPanel.setBackground(BACKGROUND);

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Cart table
        String[] columns = {
                "Food ID", "Food Name",
                "Price", "Quantity", "Amount"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        cartTable = new JTable(model);

        cartTable.setRowHeight(30);
        cartTable.setFont(
                new Font("Arial", Font.PLAIN, 14));

        cartTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(cartTable);

        // Bottom section
        totalLabel = new JLabel("Total Amount: Rs. 0.00");

        totalLabel.setFont(
                new Font("Arial", Font.BOLD, 24));

        totalLabel.setForeground(NAVY);

        JButton orderButton = createButton("Place Order");
        JButton clearButton = createButton("Clear Cart");

        JPanel bottomButtons = new JPanel(
                new GridLayout(1, 2, 10, 10));

        bottomButtons.add(orderButton);
        bottomButtons.add(clearButton);

        JPanel bottomPanel = new JPanel(
                new BorderLayout(10, 15));

        bottomPanel.setBackground(BACKGROUND);

        bottomPanel.add(totalLabel, BorderLayout.NORTH);
        bottomPanel.add(bottomButtons, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button events
        foodBox.addActionListener(e -> showFoodDetails());

        addButton.addActionListener(e -> addToCart());

        removeButton.addActionListener(e -> removeItem());

        orderButton.addActionListener(e -> placeOrder());

        clearButton.addActionListener(e -> {

            cart.clear();
            refreshCart();
            loadFoodItems();
        });

        // Load food items from database
        loadFoodItems();
    }

    // Professional button design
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

    // Load available food items from MySQL
    private void loadFoodItems() {

        try {

            ArrayList<FoodItem> latestFoods =
                    FoodDAO.getAllFood();

            foodBox.removeAllItems();

            foods = latestFoods;

            for (FoodItem food : foods) {

                foodBox.addItem(food.getName());
            }

            if (!foods.isEmpty()) {

                foodBox.setSelectedIndex(0);
            }

            showFoodDetails();

        } catch (SQLException e) {

            foodBox.removeAllItems();
            foods.clear();
            showFoodDetails();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load food items: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Display selected food details
    private void showFoodDetails() {

        int index = foodBox.getSelectedIndex();

        if (index >= 0 && index < foods.size()) {

            FoodItem food = foods.get(index);

            priceLabel.setText(
                    String.format("Rs. %.2f", food.getPrice()));

            stockLabel.setText(
                    String.valueOf(food.getStock()));

        } else {

            priceLabel.setText("Rs. 0.00");
            stockLabel.setText("0");
        }
    }

    // Add food item to cart
    private void addToCart() {

        int index = foodBox.getSelectedIndex();

        if (index == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please add food items in Food Menu first.");

            return;
        }

        try {

            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            FoodItem food = foods.get(index);

            if (quantity <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Quantity must be greater than zero.");

                return;
            }

            OrderItem existing = null;

            for (OrderItem item : cart) {

                if (item.getFoodId() == food.getId()) {

                    existing = item;
                    break;
                }
            }

            int oldQuantity = existing == null
                    ? 0
                    : existing.getQuantity();

            if ((long) oldQuantity + quantity
                    > food.getStock()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Insufficient stock!");

                return;
            }

            if (existing != null) {

                existing.setQuantity(
                        oldQuantity + quantity);

            } else {

                cart.add(new OrderItem(
                        food.getId(),
                        food.getName(),
                        food.getPrice(),
                        quantity));
            }

            refreshCart();

            quantityField.setText("1");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid quantity.");
        }
    }

    // Remove selected item from cart
    private void removeItem() {

        int row = cartTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the cart.");

            return;
        }

        cart.remove(
                cartTable.convertRowIndexToModel(row));

        refreshCart();
    }

    // Calculate total amount
    private double calculateTotal() {

        double total = 0;

        for (OrderItem item : cart) {

            total += item.getAmount();
        }

        return total;
    }

    // Refresh cart table
    private void refreshCart() {

        model.setRowCount(0);

        for (OrderItem item : cart) {

            model.addRow(new Object[] {

                    item.getFoodId(),
                    item.getFoodName(),
                    item.getPrice(),
                    item.getQuantity(),
                    item.getAmount()
            });
        }

        totalLabel.setText(
                String.format(
                        "Total Amount: Rs. %.2f",
                        calculateTotal()));
    }

    // Confirm and save order in MySQL
    private void placeOrder() {

        if (cart.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Your cart is empty.");

            return;
        }

        double total = calculateTotal();

        int choice = JOptionPane.showConfirmDialog(
                this,
                String.format(
                        "Confirm order of Rs. %.2f?", total),
                "Confirm Order",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        int orderId;

        try {

            // Save order and deduct stock
            orderId = OrderDAO.placeOrder(cart);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to place order: "
                            + e.getMessage(),
                    "Order Failed",
                    JOptionPane.ERROR_MESSAGE);

            return;
        }

        // Clear cart after successful database commit
        cart.clear();

        refreshCart();

        quantityField.setText("1");

        JOptionPane.showMessageDialog(
                this,
                "Order placed successfully!\n\n"
                        + "Order ID: " + orderId + "\n"
                        + String.format(
                                "Total: Rs. %.2f", total),
                "Order Successful",
                JOptionPane.INFORMATION_MESSAGE);

        // Reload updated stock from database
        loadFoodItems();
    }

    // Dashboard today's order count
    public static int getTotalOrders() {

        try {

            return OrderDAO.getTotalOrders();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to load total orders.", e);
        }
    }

    // Dashboard today's order amount
    public static double getTotalSales() {

        try {

            return OrderDAO.getTotalSales();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to load total sales.", e);
        }
    }

    // Order history for Dashboard and Billing
    public static ArrayList<Object[]> getOrderHistory() {

        try {

            return OrderDAO.getOrderHistory();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to load order history.", e);
        }
    }
}

class OrderItem {

    private final int foodId;
    private final String foodName;
    private final double price;
    private int quantity;

    public OrderItem(int foodId, String foodName,
            double price, int quantity) {

        this.foodId = foodId;
        this.foodName = foodName;
        this.price = price;
        this.quantity = quantity;
    }

    public int getFoodId() {
        return foodId;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getAmount() {
        return price * quantity;
    }
}

class OrderDAO {

    // Save complete order in database
    public static int placeOrder(
            ArrayList<OrderItem> cart) throws SQLException {

        if (cart == null || cart.isEmpty()) {
            throw new SQLException("Cart is empty.");
        }

        String orderSQL =
                "INSERT INTO orders (total_amount, order_status) "
                + "VALUES (?, 'Completed')";

        String checkSQL =
                "SELECT price, stock FROM food_items "
                + "WHERE food_id = ? FOR UPDATE";

        String itemSQL =
                "INSERT INTO order_items "
                + "(order_id, food_id, quantity, price, amount) "
                + "VALUES (?, ?, ?, ?, ?)";

        String stockSQL =
                "UPDATE food_items SET stock = stock - ? "
                + "WHERE food_id = ? AND stock >= ?";

        String inventorySQL =
                "INSERT INTO inventory "
                + "(food_id, transaction_type, quantity, remarks) "
                + "VALUES (?, 'OUT', ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BigDecimal total = BigDecimal.ZERO;

                // Validate current price and stock
                try (PreparedStatement check =
                             con.prepareStatement(checkSQL)) {

                    for (OrderItem item : cart) {

                        if (item.getQuantity() <= 0) {
                            throw new SQLException("Invalid quantity.");
                        }

                        check.setInt(1, item.getFoodId());

                        try (ResultSet rs = check.executeQuery()) {

                            if (!rs.next()) {

                                throw new SQLException(
                                        "Food item not found: "
                                        + item.getFoodName());
                            }

                            if (rs.getInt("stock")
                                    < item.getQuantity()) {

                                throw new SQLException(
                                        "Insufficient stock for "
                                        + item.getFoodName());
                            }

                            BigDecimal price =
                                    rs.getBigDecimal("price");

                            if (price.compareTo(
                                    BigDecimal.valueOf(
                                            item.getPrice())) != 0) {

                                throw new SQLException(
                                        "Price changed for "
                                        + item.getFoodName()
                                        + ". Please create a new order.");
                            }

                            BigDecimal amount = price.multiply(
                                    BigDecimal.valueOf(
                                            item.getQuantity()));

                            total = total.add(amount);
                        }
                    }
                }

                int orderId;

                // Insert order
                try (PreparedStatement ps =
                             con.prepareStatement(
                                     orderSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setBigDecimal(1, total);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                    "Unable to generate Order ID.");
                        }

                        orderId = rs.getInt(1);
                    }
                }

                // Save items and update stock
                try (
                    PreparedStatement itemPS =
                            con.prepareStatement(itemSQL);

                    PreparedStatement stockPS =
                            con.prepareStatement(stockSQL);

                    PreparedStatement inventoryPS =
                            con.prepareStatement(inventorySQL)
                ) {

                    for (OrderItem item : cart) {

                        BigDecimal price = BigDecimal.valueOf(
                                item.getPrice());

                        BigDecimal amount = price.multiply(
                                BigDecimal.valueOf(
                                        item.getQuantity()));

                        // Insert order item
                        itemPS.setInt(1, orderId);
                        itemPS.setInt(2, item.getFoodId());
                        itemPS.setInt(3, item.getQuantity());
                        itemPS.setBigDecimal(4, price);
                        itemPS.setBigDecimal(5, amount);

                        itemPS.executeUpdate();

                        // Reduce available stock
                        stockPS.setInt(1, item.getQuantity());
                        stockPS.setInt(2, item.getFoodId());
                        stockPS.setInt(3, item.getQuantity());

                        int updated = stockPS.executeUpdate();

                        if (updated != 1) {

                            throw new SQLException(
                                    "Stock update failed for "
                                    + item.getFoodName());
                        }

                        // Record inventory transaction
                        inventoryPS.setInt(1, item.getFoodId());
                        inventoryPS.setInt(2, item.getQuantity());

                        inventoryPS.setString(
                                3, "Order ID: " + orderId);

                        inventoryPS.executeUpdate();
                    }
                }

                con.commit();

                return orderId;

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

    // Get today's total orders
    public static int getTotalOrders() throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM orders "
                + "WHERE DATE(order_date) = CURDATE() "
                + "AND order_status = 'Completed'";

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

            return 0;
        }
    }

    // Get today's actual paid sales
    public static double getTotalSales() throws SQLException {

        return BillDAO.getTodayPaidSales();
    }

    // Retrieve order history
    public static ArrayList<Object[]> getOrderHistory()
            throws SQLException {

        ArrayList<Object[]> history = new ArrayList<>();

        String sql =
                "SELECT o.order_id, f.food_name, "
                + "oi.quantity, oi.amount "
                + "FROM orders o "
                + "JOIN order_items oi "
                + "ON o.order_id = oi.order_id "
                + "JOIN food_items f "
                + "ON oi.food_id = f.food_id "
                + "WHERE o.order_status = 'Completed' "
                + "ORDER BY o.order_id, oi.order_item_id";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                history.add(new Object[] {

                        rs.getInt("order_id"),
                        rs.getString("food_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("amount")
                });
            }
        }

        return history;
    }
}
