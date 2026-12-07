import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.sql.*;

public class Billing extends JPanel {

    private JComboBox<Integer> orderBox;
    private JComboBox<String> paymentBox;

    private JTextArea receiptArea;
    private JLabel totalLabel;

    private Bill currentBill;

    private final Color NAVY = new Color(25, 55, 85);
    private final Color BACKGROUND = new Color(240, 244, 248);

    public Billing() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(
                new EmptyBorder(25, 25, 25, 25));

        // Heading
        JLabel heading = new JLabel("Billing System");

        heading.setFont(
                new Font("Arial", Font.BOLD, 28));

        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Generate and manage customer bills");

        JPanel headingPanel = new JPanel(
                new GridLayout(2, 1, 5, 5));

        headingPanel.setBackground(BACKGROUND);
        headingPanel.add(heading);
        headingPanel.add(subtitle);

        // Order selection
        orderBox = new JComboBox<>();

        paymentBox = new JComboBox<>(
                new String[] {"Cash", "UPI", "Card"});

        JPanel formPanel = new JPanel(
                new GridLayout(2, 2, 15, 10));

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
                new EmptyBorder(15, 20, 15, 20));

        formPanel.add(new JLabel("Select Order ID"));
        formPanel.add(orderBox);

        formPanel.add(new JLabel("Payment Method"));
        formPanel.add(paymentBox);

        JPanel topPanel = new JPanel(
                new BorderLayout(10, 15));

        topPanel.setBackground(BACKGROUND);

        topPanel.add(
                headingPanel, BorderLayout.NORTH);

        topPanel.add(
                formPanel, BorderLayout.CENTER);

        // Receipt area
        receiptArea = new JTextArea();

        receiptArea.setEditable(false);

        receiptArea.setFont(
                new Font("Monospaced", Font.PLAIN, 15));

        receiptArea.setBackground(Color.WHITE);

        receiptArea.setBorder(
                new EmptyBorder(15, 20, 15, 20));

        receiptArea.setText(
                "Select an order and click Generate Bill.");

        JScrollPane scrollPane =
                new JScrollPane(receiptArea);

        // Total amount
        totalLabel = new JLabel(
                "Grand Total: Rs. 0.00");

        totalLabel.setFont(
                new Font("Arial", Font.BOLD, 24));

        totalLabel.setForeground(NAVY);

        // Buttons
        JButton generateButton =
                createButton("Generate Bill");

        JButton saveButton =
                createButton("Save Bill");

        JButton printButton =
                createButton("Print Bill");

        JButton clearButton =
                createButton("Clear");

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 4, 10, 10));

        buttonPanel.add(generateButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(printButton);
        buttonPanel.add(clearButton);

        JPanel bottomPanel = new JPanel(
                new BorderLayout(10, 15));

        bottomPanel.setBackground(BACKGROUND);

        bottomPanel.add(
                totalLabel, BorderLayout.NORTH);

        bottomPanel.add(
                buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load orders from database
        loadOrders();

        // Button events
        generateButton.addActionListener(
                e -> generateBill());

        saveButton.addActionListener(
                e -> saveBill());

        printButton.addActionListener(
                e -> printBill());

        clearButton.addActionListener(
                e -> clearBill());

        orderBox.addActionListener(
                e -> clearBill());

        paymentBox.addActionListener(
                e -> clearBill());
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
                new Dimension(130, 40));

        return button;
    }

    // Load completed orders from MySQL
    private void loadOrders() {

        try {

            ArrayList<Integer> orderIds =
                    BillDAO.getOrderIds();

            orderBox.removeAllItems();

            for (Integer id : orderIds) {

                orderBox.addItem(id);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load orders: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Generate or retrieve customer bill
    private void generateBill() {

        Integer orderId =
                (Integer) orderBox.getSelectedItem();

        if (orderId == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No orders available. Place an order first.");

            return;
        }

        String paymentMethod =
                (String) paymentBox.getSelectedItem();

        try {

            Bill existingBill =
                    BillDAO.getBillByOrderId(orderId);

            ArrayList<Object[]> items =
                    BillDAO.getBillItems(orderId);

            if (items.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No food items found for this order.");

                return;
            }

            // Retrieve existing bill
            if (existingBill != null) {

                paymentBox.setSelectedItem(
                        existingBill.getPaymentMethod());

                currentBill = existingBill;

                displayReceipt(currentBill, items);

                JOptionPane.showMessageDialog(
                        this,
                        "Bill already exists.\n"
                                + "Existing bill loaded successfully!");

                return;
            }

            // Calculate order total
            double total = 0;

            for (Object[] row : items) {

                total += ((Number) row[3]).doubleValue();
            }

            // Confirm payment received
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    String.format(
                            "Order ID: %d%n"
                            + "Total Amount: Rs. %.2f%n"
                            + "Payment Method: %s%n%n"
                            + "Have you received the payment?",
                            orderId,
                            total,
                            paymentMethod),
                    "Confirm Payment",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (choice != JOptionPane.YES_OPTION) {

                return;
            }

            // Save bill permanently in MySQL
            Bill savedBill = BillDAO.generateBill(
                    orderId, paymentMethod);

            paymentBox.setSelectedItem(
                    savedBill.getPaymentMethod());

            currentBill = savedBill;

            displayReceipt(currentBill, items);

            JOptionPane.showMessageDialog(
                    this,
                    "Bill generated successfully!\n"
                            + "Bill No: "
                            + currentBill.getBillNumber(),
                    "Billing Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to generate bill: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Professional customer receipt
    private void displayReceipt(
            Bill bill, ArrayList<Object[]> items) {

        StringBuilder receipt = new StringBuilder();

        receipt.append(
                "==============================================\n");

        receipt.append(
                "              COLLEGE CANTEEN\n");

        receipt.append(
                "            CUSTOMER BILL RECEIPT\n");

        receipt.append(
                "==============================================\n");

        receipt.append("Bill No    : ")
                .append(bill.getBillNumber())
                .append("\n");

        receipt.append("Order ID   : ")
                .append(bill.getOrderId())
                .append("\n");

        receipt.append("Date & Time: ")
                .append(bill.getBillDateTime())
                .append("\n");

        receipt.append("Cashier    : Admin\n");

        receipt.append(
                "----------------------------------------------\n");

        receipt.append(String.format(
                "%-18s %5s %9s %10s%n",
                "Item", "Qty", "Rate", "Amount"));

        receipt.append(
                "----------------------------------------------\n");

        // Display ordered food items
        for (Object[] row : items) {

            String foodName = row[0].toString();

            int quantity =
                    ((Number) row[1]).intValue();

            double price =
                    ((Number) row[2]).doubleValue();

            double amount =
                    ((Number) row[3]).doubleValue();

            if (foodName.length() > 18) {

                foodName = foodName.substring(0, 15)
                        + "...";
            }

            receipt.append(String.format(
                    "%-18s %5d %9.2f %10.2f%n",
                    foodName,
                    quantity,
                    price,
                    amount));
        }

        receipt.append(
                "----------------------------------------------\n");

        receipt.append(String.format(
                "Grand Total     : Rs. %.2f%n",
                bill.getTotalAmount()));

        receipt.append("Payment Method  : ")
                .append(bill.getPaymentMethod())
                .append("\n");

        receipt.append("Payment Status  : PAID\n");

        receipt.append(
                "==============================================\n");

        receipt.append(
                "          Thank You! Visit Again.\n");

        receipt.append(
                "==============================================\n");

        receiptArea.setText(receipt.toString());

        receiptArea.setCaretPosition(0);

        totalLabel.setText(String.format(
                "Grand Total: Rs. %.2f",
                bill.getTotalAmount()));
    }

    // Save bill using file handling
    private void saveBill() {

        if (currentBill == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please generate a bill first.");

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save Customer Bill");

        chooser.setSelectedFile(
                new File(
                        currentBill.getBillNumber() + ".txt"));

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            if (file.exists()) {

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "File already exists. Replace it?",
                        "Confirm Save",
                        JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) {

                    return;
                }
            }

            try {

                Files.writeString(
                        file.toPath(),
                        receiptArea.getText());

                JOptionPane.showMessageDialog(
                        this,
                        "Bill saved successfully!\n"
                                + file.getAbsolutePath());

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error saving bill: "
                                + e.getMessage());
            }
        }
    }

    // Print customer bill
    private void printBill() {

        if (currentBill == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please generate a bill first.");

            return;
        }

        try {

            boolean printed = receiptArea.print();

            if (printed) {

                JOptionPane.showMessageDialog(
                        this,
                        "Bill sent to printer successfully!");
            }

        } catch (PrinterException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Printing error: "
                            + e.getMessage());
        }
    }

    // Clear receipt preview
    private void clearBill() {

        currentBill = null;

        receiptArea.setText(
                "Select an order and click Generate Bill.");

        totalLabel.setText(
                "Grand Total: Rs. 0.00");
    }
}

class Bill {

    private final int billId;
    private final int orderId;
    private final String billNumber;
    private final double totalAmount;
    private final String paymentMethod;
    private final LocalDateTime billDateTime;

    // Existing constructor for compatibility
    public Bill(int orderId, double totalAmount,
                String paymentMethod) {

        this(orderId, orderId, totalAmount,
                paymentMethod, LocalDateTime.now());
    }

    // Database constructor
    public Bill(int billId, int orderId,
                double totalAmount,
                String paymentMethod,
                LocalDateTime billDateTime) {

        this.billId = billId;
        this.orderId = orderId;

        this.billNumber = String.format(
                "BILL-%04d", billId);

        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.billDateTime = billDateTime;
    }

    // Getter methods
    public int getBillId() {
        return billId;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getBillDateTime() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy hh:mm:ss a");

        return billDateTime.format(formatter);
    }
}

class BillDAO {

    // Retrieve completed order IDs
    public static ArrayList<Integer> getOrderIds()
            throws SQLException {

        ArrayList<Integer> orderIds = new ArrayList<>();

        String sql =
                "SELECT order_id FROM orders "
                + "WHERE order_status = 'Completed' "
                + "ORDER BY order_id DESC";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                orderIds.add(rs.getInt("order_id"));
            }
        }

        return orderIds;
    }

    // Retrieve existing bill
    public static Bill getBillByOrderId(int orderId)
            throws SQLException {

        try (Connection con =
                     DatabaseConnection.getConnection()) {

            return findBill(con, orderId);
        }
    }

    // Internal method to retrieve a bill
    private static Bill findBill(
            Connection con, int orderId)
            throws SQLException {

        String sql =
                "SELECT bill_id, order_id, bill_date, "
                + "payment_method, total_amount "
                + "FROM bills WHERE order_id = ?";

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Bill(
                            rs.getInt("bill_id"),
                            rs.getInt("order_id"),
                            rs.getDouble("total_amount"),
                            rs.getString("payment_method"),
                            rs.getTimestamp("bill_date")
                                    .toLocalDateTime());
                }
            }
        }

        return null;
    }

    // Generate and permanently save bill
    public static Bill generateBill(
            int orderId, String paymentMethod)
            throws SQLException {

        if (!"Cash".equals(paymentMethod)
                && !"UPI".equals(paymentMethod)
                && !"Card".equals(paymentMethod)) {

            throw new SQLException(
                    "Invalid payment method.");
        }

        String orderSQL =
                "SELECT total_amount FROM orders "
                + "WHERE order_id = ? "
                + "AND order_status = 'Completed' "
                + "FOR UPDATE";

        String billSQL =
                "INSERT INTO bills "
                + "(order_id, payment_method, "
                + "total_amount, payment_status) "
                + "VALUES (?, ?, ?, 'Paid')";

        try (Connection con =
                     DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                BigDecimal total;

                // Validate and lock order
                try (PreparedStatement ps =
                             con.prepareStatement(orderSQL)) {

                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                    "Order not found.");
                        }

                        total = rs.getBigDecimal(
                                "total_amount");
                    }
                }

                // Prevent duplicate bills
                Bill existingBill =
                        findBill(con, orderId);

                if (existingBill != null) {

                    con.commit();

                    return existingBill;
                }

                // Save new bill
                try (PreparedStatement ps =
                             con.prepareStatement(billSQL)) {

                    ps.setInt(1, orderId);
                    ps.setString(2, paymentMethod);
                    ps.setBigDecimal(3, total);

                    ps.executeUpdate();
                }

                Bill savedBill = findBill(con, orderId);

                if (savedBill == null) {

                    throw new SQLException(
                            "Unable to retrieve saved bill.");
                }

                con.commit();

                return savedBill;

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

    // Retrieve ordered food items
    public static ArrayList<Object[]> getBillItems(
            int orderId) throws SQLException {

        ArrayList<Object[]> items = new ArrayList<>();

        String sql =
                "SELECT f.food_name, oi.quantity, "
                + "oi.price, oi.amount "
                + "FROM order_items oi "
                + "JOIN food_items f "
                + "ON oi.food_id = f.food_id "
                + "WHERE oi.order_id = ? "
                + "ORDER BY oi.order_item_id";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    items.add(new Object[] {

                            rs.getString("food_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            rs.getDouble("amount")
                    });
                }
            }
        }

        return items;
    }

    // Calculate today's actual paid sales
    public static double getTodayPaidSales()
            throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(total_amount), 0) "
                + "FROM bills "
                + "WHERE DATE(bill_date) = CURDATE() "
                + "AND payment_status = 'Paid'";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {

                return rs.getDouble(1);
            }

            return 0;
        }
    }
}
