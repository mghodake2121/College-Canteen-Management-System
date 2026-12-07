import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class SalesReport extends JPanel {

    private final Color NAVY = new Color(25, 55, 85);
    private final Color BACKGROUND = new Color(240, 244, 248);
    private final Color GREEN = new Color(22, 130, 70);

    private JTextField fromField;
    private JTextField toField;

    private JLabel revenueLabel;
    private JLabel billsLabel;
    private JLabel itemsLabel;

    private DefaultTableModel salesModel;
    private DefaultTableModel foodModel;
    private DefaultTableModel paymentModel;

    private ArrayList<Object[]> chartData = new ArrayList<>();

    private JPanel chartPanel;

    private LocalDate reportFrom;
    private LocalDate reportTo;

    public SalesReport() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // Heading
        JLabel heading = new JLabel("Sales Report");

        heading.setFont(
                new Font("Arial", Font.BOLD, 28));

        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Monitor sales and business performance");

        JPanel headingPanel = new JPanel(
                new GridLayout(2, 1, 5, 5));

        headingPanel.setBackground(BACKGROUND);

        headingPanel.add(heading);
        headingPanel.add(subtitle);

        // Revenue cards
        revenueLabel = new JLabel("Rs. 0.00");
        billsLabel = new JLabel("0");
        itemsLabel = new JLabel("0");

        JPanel cardsPanel = new JPanel(
                new GridLayout(1, 3, 15, 15));

        cardsPanel.setBackground(BACKGROUND);

        cardsPanel.add(createCard(
                "Total Revenue", revenueLabel, GREEN));

        cardsPanel.add(createCard(
                "Paid Bills", billsLabel, NAVY));

        cardsPanel.add(createCard(
                "Items Sold", itemsLabel, NAVY));

        // Date filter
        fromField = new JTextField(
                LocalDate.now().toString());

        toField = new JTextField(
                LocalDate.now().toString());

        JPanel filterPanel = new JPanel(
                new GridLayout(2, 2, 10, 10));

        filterPanel.setBackground(Color.WHITE);

        filterPanel.setBorder(
                new EmptyBorder(12, 15, 12, 15));

        filterPanel.add(new JLabel(
                "From Date (YYYY-MM-DD)"));

        filterPanel.add(new JLabel(
                "To Date (YYYY-MM-DD)"));

        filterPanel.add(fromField);
        filterPanel.add(toField);

        // Buttons
        JButton todayButton = createButton("Today");

        JButton monthButton = createButton("This Month");

        JButton generateButton =
                createButton("Generate Report");

        JButton exportButton =
                createButton("Export CSV");

        JPanel buttonsPanel = new JPanel(
                new GridLayout(1, 4, 10, 10));

        buttonsPanel.setBackground(BACKGROUND);

        buttonsPanel.add(todayButton);
        buttonsPanel.add(monthButton);
        buttonsPanel.add(generateButton);
        buttonsPanel.add(exportButton);

        // Top section
        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setBackground(BACKGROUND);

        headingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(headingPanel);
        topPanel.add(Box.createVerticalStrut(15));

        topPanel.add(cardsPanel);
        topPanel.add(Box.createVerticalStrut(15));

        topPanel.add(filterPanel);
        topPanel.add(Box.createVerticalStrut(10));

        topPanel.add(buttonsPanel);

        // Sales history table
        salesModel = createTableModel(new String[] {
                "Bill No.",
                "Order ID",
                "Date & Time",
                "Payment Method",
                "Amount (Rs.)",
                "Status"
        });

        JTable salesTable = new JTable(salesModel);

        styleTable(salesTable);

        // Food sales table
        foodModel = createTableModel(new String[] {
                "Food Name",
                "Quantity Sold",
                "Revenue (Rs.)"
        });

        JTable foodTable = new JTable(foodModel);

        styleTable(foodTable);

        // Payment summary table
        paymentModel = createTableModel(new String[] {
                "Payment Method",
                "Total Bills",
                "Revenue (Rs.)"
        });

        JTable paymentTable = new JTable(paymentModel);

        styleTable(paymentTable);

        // Sales bar chart
        chartPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                drawSalesChart(g);
            }
        };

        chartPanel.setBackground(Color.WHITE);

        chartPanel.setPreferredSize(
                new Dimension(650, 300));

        // Report tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(
                new Font("Arial", Font.BOLD, 14));

        tabs.addTab(
                "Sales History",
                new JScrollPane(salesTable));

        tabs.addTab(
                "Best Selling Foods",
                new JScrollPane(foodTable));

        tabs.addTab(
                "Payment Summary",
                new JScrollPane(paymentTable));

        tabs.addTab(
                "Sales Chart",
                new JScrollPane(chartPanel));

        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Today's report
        todayButton.addActionListener(e -> {

            LocalDate today = LocalDate.now();

            fromField.setText(today.toString());
            toField.setText(today.toString());

            loadReport();
        });

        // Monthly report
        monthButton.addActionListener(e -> {

            LocalDate today = LocalDate.now();

            fromField.setText(
                    today.withDayOfMonth(1).toString());

            toField.setText(today.toString());

            loadReport();
        });

        // Custom date report
        generateButton.addActionListener(
                e -> loadReport());

        // Export CSV
        exportButton.addActionListener(
                e -> exportCSV());

        // Load today's sales automatically
        loadReport();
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
                new Font("Arial", Font.BOLD, 28));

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
                new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);

        button.setPreferredSize(
                new Dimension(130, 40));

        return button;
    }

    // Non-editable table model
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

    // Professional table styling
    private void styleTable(JTable table) {

        table.setRowHeight(30);

        table.setFont(
                new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.setFillsViewportHeight(true);

        table.setAutoCreateRowSorter(true);
    }

    // Load report from MySQL
    private void loadReport() {

        try {

            LocalDate from = LocalDate.parse(
                    fromField.getText().trim());

            LocalDate to = LocalDate.parse(
                    toField.getText().trim());

            if (from.isAfter(to)) {

                JOptionPane.showMessageDialog(
                        this,
                        "From Date cannot be after To Date.");

                return;
            }

            double revenue =
                    SalesDAO.getTotalRevenue(from, to);

            int bills =
                    SalesDAO.getTotalBills(from, to);

            long items =
                    SalesDAO.getTotalItemsSold(from, to);

            ArrayList<Object[]> sales =
                    SalesDAO.getSalesHistory(from, to);

            ArrayList<Object[]> foods =
                    SalesDAO.getFoodSales(from, to);

            ArrayList<Object[]> payments =
                    SalesDAO.getPaymentSummary(from, to);

            // Update cards
            revenueLabel.setText(
                    String.format("Rs. %.2f", revenue));

            billsLabel.setText(
                    String.valueOf(bills));

            itemsLabel.setText(
                    String.valueOf(items));

            // Update sales history
            salesModel.setRowCount(0);

            for (Object[] row : sales) {

                salesModel.addRow(row);
            }

            // Update food sales
            foodModel.setRowCount(0);

            for (Object[] row : foods) {

                foodModel.addRow(row);
            }

            // Update payment summary
            paymentModel.setRowCount(0);

            for (Object[] row : payments) {

                paymentModel.addRow(row);
            }

            // Update chart
            chartData = foods;

            chartPanel.setPreferredSize(
                    new Dimension(
                            650,
                            Math.max(300,
                                    foods.size() * 55 + 90)));

            chartPanel.revalidate();
            chartPanel.repaint();

            reportFrom = from;
            reportTo = to;

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter date in YYYY-MM-DD format.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load report: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Draw food-wise revenue bar chart
    private void drawSalesChart(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(NAVY);

            g2.setFont(
                    new Font("Arial", Font.BOLD, 20));

            g2.drawString(
                    "Food-wise Sales Revenue", 25, 35);

            if (chartData.isEmpty()) {

                g2.setFont(
                        new Font("Arial", Font.PLAIN, 15));

                g2.drawString(
                        "No sales available for selected dates.",
                        25, 80);

                return;
            }

            double maxRevenue = 0;

            for (Object[] row : chartData) {

                double amount =
                        ((Number) row[2]).doubleValue();

                maxRevenue = Math.max(maxRevenue, amount);
            }

            int availableWidth = Math.max(
                    20, chartPanel.getWidth() - 320);

            int y = 65;

            for (Object[] row : chartData) {

                String foodName = row[0].toString();

                if (foodName.length() > 20) {

                    foodName =
                            foodName.substring(0, 17) + "...";
                }

                double amount =
                        ((Number) row[2]).doubleValue();

                int barWidth = maxRevenue == 0
                        ? 0
                        : (int) ((amount / maxRevenue)
                                * availableWidth);

                g2.setFont(
                        new Font("Arial", Font.BOLD, 13));

                g2.setColor(NAVY);

                g2.drawString(foodName, 25, y + 20);

                g2.setColor(
                        new Color(225, 232, 239));

                g2.fillRoundRect(
                        180, y,
                        availableWidth, 28, 8, 8);

                g2.setColor(NAVY);

                g2.fillRoundRect(
                        180, y,
                        barWidth, 28, 8, 8);

                g2.drawString(
                        String.format("Rs. %.2f", amount),
                        190 + availableWidth,
                        y + 20);

                y += 55;
            }

        } finally {

            g2.dispose();
        }
    }

    // Escape CSV values
    private String csvValue(Object value) {

        String text = value == null
                ? ""
                : value.toString();

        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    // Export sales history to CSV
    private void exportCSV() {

        if (salesModel.getRowCount() == 0
                || reportFrom == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No sales data available to export.");

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Export Sales Report");

        chooser.setSelectedFile(new File(
                "Sales_Report_"
                        + reportFrom
                        + "_to_"
                        + reportTo
                        + ".csv"));

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {

            file = new File(
                    file.getAbsolutePath() + ".csv");
        }

        if (file.exists()) {

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "File already exists. Replace it?",
                    "Confirm Export",
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {

                return;
            }
        }

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             file.toPath(),
                             StandardCharsets.UTF_8)) {

            // Write column headings
            for (int col = 0;
                    col < salesModel.getColumnCount();
                    col++) {

                if (col > 0) {

                    writer.write(",");
                }

                writer.write(csvValue(
                        salesModel.getColumnName(col)));
            }

            writer.newLine();

            // Write sales records
            for (int row = 0;
                    row < salesModel.getRowCount();
                    row++) {

                for (int col = 0;
                        col < salesModel.getColumnCount();
                        col++) {

                    if (col > 0) {

                        writer.write(",");
                    }

                    writer.write(csvValue(
                            salesModel.getValueAt(row, col)));
                }

                writer.newLine();
            }

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Export failed: " + e.getMessage());

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Sales report exported successfully!\n"
                        + file.getAbsolutePath());
    }
}

class SalesDAO {

    // Validate report date range
    private static void validateDates(
            LocalDate from, LocalDate to) {

        if (from == null || to == null || from.isAfter(to)) {

            throw new IllegalArgumentException(
                    "Invalid date range.");
        }
    }

    // Set date range in SQL query
    private static void setDates(
            PreparedStatement ps,
            LocalDate from,
            LocalDate to) throws SQLException {

        validateDates(from, to);

        ps.setTimestamp(1,
                Timestamp.valueOf(from.atStartOfDay()));

        ps.setTimestamp(2,
                Timestamp.valueOf(
                        to.plusDays(1).atStartOfDay()));
    }

    // Calculate total paid revenue
    public static double getTotalRevenue(
            LocalDate from, LocalDate to)
            throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(total_amount), 0) "
                + "FROM bills "
                + "WHERE payment_status = 'Paid' "
                + "AND bill_date >= ? AND bill_date < ?";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            setDates(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getDouble(1);
                }
            }
        }

        return 0;
    }

    // Count total paid bills
    public static int getTotalBills(
            LocalDate from, LocalDate to)
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM bills "
                + "WHERE payment_status = 'Paid' "
                + "AND bill_date >= ? AND bill_date < ?";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            setDates(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Calculate total food items sold
    public static long getTotalItemsSold(
            LocalDate from, LocalDate to)
            throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(oi.quantity), 0) "
                + "FROM order_items oi "
                + "JOIN bills b "
                + "ON oi.order_id = b.order_id "
                + "WHERE b.payment_status = 'Paid' "
                + "AND b.bill_date >= ? "
                + "AND b.bill_date < ?";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            setDates(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getLong(1);
                }
            }
        }

        return 0;
    }

    // Retrieve sales history
    public static ArrayList<Object[]> getSalesHistory(
            LocalDate from, LocalDate to)
            throws SQLException {

        ArrayList<Object[]> history = new ArrayList<>();

        String sql =
                "SELECT bill_id, order_id, bill_date, "
                + "payment_method, total_amount, "
                + "payment_status FROM bills "
                + "WHERE payment_status = 'Paid' "
                + "AND bill_date >= ? AND bill_date < ? "
                + "ORDER BY bill_date DESC, bill_id DESC";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            setDates(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    history.add(new Object[] {

                            String.format(
                                    "BILL-%04d",
                                    rs.getInt("bill_id")),

                            rs.getInt("order_id"),
                            rs.getTimestamp("bill_date"),
                            rs.getString("payment_method"),
                            rs.getBigDecimal("total_amount"),
                            rs.getString("payment_status")
                    });
                }
            }
        }

        return history;
    }

    // Retrieve best selling food items
    public static ArrayList<Object[]> getFoodSales(
            LocalDate from, LocalDate to)
            throws SQLException {

        ArrayList<Object[]> foodSales = new ArrayList<>();

        String sql =
                "SELECT f.food_name, "
                + "SUM(oi.quantity) AS total_quantity, "
                + "SUM(oi.amount) AS total_sales "
                + "FROM order_items oi "
                + "JOIN food_items f "
                + "ON oi.food_id = f.food_id "
                + "JOIN bills b "
                + "ON oi.order_id = b.order_id "
                + "WHERE b.payment_status = 'Paid' "
                + "AND b.bill_date >= ? "
                + "AND b.bill_date < ? "
                + "GROUP BY f.food_id, f.food_name "
                + "ORDER BY total_quantity DESC, "
                + "total_sales DESC";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            setDates(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    foodSales.add(new Object[] {

                            rs.getString("food_name"),
                            rs.getLong("total_quantity"),
                            rs.getBigDecimal("total_sales")
                    });
                }
            }
        }

        return foodSales;
    }

    // Retrieve payment method summary
    public static ArrayList<Object[]> getPaymentSummary(
            LocalDate from, LocalDate to)
            throws SQLException {

        ArrayList<Object[]> summary = new ArrayList<>();

        String sql =
                "SELECT payment_method, "
                + "COUNT(*) AS total_bills, "
                + "SUM(total_amount) AS total_sales "
                + "FROM bills "
                + "WHERE payment_status = 'Paid' "
                + "AND bill_date >= ? AND bill_date < ? "
                + "GROUP BY payment_method "
                + "ORDER BY total_sales DESC";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            setDates(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    summary.add(new Object[] {

                            rs.getString("payment_method"),
                            rs.getInt("total_bills"),
                            rs.getBigDecimal("total_sales")
                    });
                }
            }
        }

        return summary;
    }
}
