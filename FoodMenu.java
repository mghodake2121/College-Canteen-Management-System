import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class FoodMenu extends JPanel {

    private JTextField nameField;
    private JTextField priceField;
    private JTextField stockField;
    private JTextField searchField;

    private JComboBox<String> categoryBox;

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private final Color NAVY = new Color(25, 55, 85);
    private final Color BACKGROUND = new Color(240, 244, 248);

    public FoodMenu() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header
        JLabel heading = new JLabel("Food Menu Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(NAVY);

        // Input fields
        nameField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();

        String[] categories = {
                "Snacks", "Meals", "Beverages", "Desserts"
        };

        categoryBox = new JComboBox<>(categories);

        JPanel formPanel = new JPanel(
                new GridLayout(2, 4, 12, 12));

        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Food Name"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Category"));
        formPanel.add(categoryBox);

        formPanel.add(new JLabel("Price (Rs.)"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Stock Quantity"));
        formPanel.add(stockField);

        // Buttons
        JButton addButton = createButton("Add Food");
        JButton updateButton = createButton("Update");
        JButton deleteButton = createButton("Delete");
        JButton clearButton = createButton("Clear");

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 4, 10, 10));

        buttonPanel.setBackground(BACKGROUND);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Search field
        searchField = new JTextField();

        JPanel searchPanel = new JPanel(
                new BorderLayout(10, 10));

        searchPanel.setBackground(BACKGROUND);

        searchPanel.add(
                new JLabel("Search Food:"), BorderLayout.WEST);

        searchPanel.add(searchField, BorderLayout.CENTER);

        // Top section
        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setBackground(BACKGROUND);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(heading);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(formPanel);
        topPanel.add(Box.createVerticalStrut(15));
        topPanel.add(buttonPanel);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(searchPanel);

        // Table
        String[] columns = {
                "Food ID", "Food Name", "Category",
                "Price (Rs.)", "Stock"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                switch (column) {
                    case 0:
                    case 4:
                        return Integer.class;

                    case 3:
                        return Double.class;

                    default:
                        return String.class;
                }
            }
        };

        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);

        // Button events
        addButton.addActionListener(e -> addFood());
        updateButton.addActionListener(e -> updateFood());
        deleteButton.addActionListener(e -> deleteFood());
        clearButton.addActionListener(e -> clearFields());

        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int selectedRow = table.getSelectedRow();

                if (selectedRow != -1) {

                    int row = table.convertRowIndexToModel(
                            selectedRow);

                    nameField.setText(
                            model.getValueAt(row, 1).toString());

                    categoryBox.setSelectedItem(
                            model.getValueAt(row, 2));

                    priceField.setText(
                            model.getValueAt(row, 3).toString());

                    stockField.setText(
                            model.getValueAt(row, 4).toString());
                }
            }
        });

        // Search functionality
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        searchFood();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        searchFood();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        searchFood();
                    }
                });

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refreshTable();
    }

    // Button design
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(NAVY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(120, 38));

        return button;
    }

    // Add food to MySQL database
    private void addFood() {

        try {

            String name = nameField.getText().trim();

            String category =
                    categoryBox.getSelectedItem().toString();

            double price = Double.parseDouble(
                    priceField.getText().trim());

            int stock = Integer.parseInt(
                    stockField.getText().trim());

            if (name.isEmpty() || !Double.isFinite(price)
                    || price <= 0 || stock < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid food details.");

                return;
            }

            FoodItem food = new FoodItem(
                    0, name, category, price, stock);

            if (FoodDAO.addFood(food)) {

                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(
                        this,
                        "Food item saved successfully!");

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Food item could not be saved.");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid price and stock quantity.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Update food in MySQL database
    private void updateFood() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a food item.");

            return;
        }

        try {

            int row = table.convertRowIndexToModel(selectedRow);

            int id = Integer.parseInt(
                    model.getValueAt(row, 0).toString());

            String name = nameField.getText().trim();

            String category =
                    categoryBox.getSelectedItem().toString();

            double price = Double.parseDouble(
                    priceField.getText().trim());

            int stock = Integer.parseInt(
                    stockField.getText().trim());

            if (name.isEmpty() || !Double.isFinite(price)
                    || price <= 0 || stock < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid food details.");

                return;
            }

            FoodItem food = new FoodItem(
                    id, name, category, price, stock);

            if (FoodDAO.updateFood(food)) {

                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(
                        this,
                        "Food item updated successfully!");

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No food item was updated.");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid price and stock quantity.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Delete food from MySQL database
    private void deleteFood() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a food item.");

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString());

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to delete this food item?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            try {

                if (FoodDAO.deleteFood(id)) {

                    refreshTable();
                    clearFields();

                    JOptionPane.showMessageDialog(
                            this,
                            "Food item deleted successfully!");

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Food item not found.");
                }

            } catch (SQLException e) {

                if (e.getErrorCode() == 1451) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Cannot delete food linked to existing records.",
                            "Delete Failed",
                            JOptionPane.WARNING_MESSAGE);

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Database Error: " + e.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // Search food
    private void searchFood() {

        String text = searchField.getText().trim();

        if (text.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(text), 1, 2));
        }
    }

    // Load food items from MySQL
    private void refreshTable() {

        try {

            ArrayList<FoodItem> foods = FoodDAO.getAllFood();

            model.setRowCount(0);

            for (FoodItem food : foods) {

                model.addRow(new Object[] {
                        food.getId(),
                        food.getName(),
                        food.getCategory(),
                        food.getPrice(),
                        food.getStock()
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load food items: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Clear input fields
    private void clearFields() {

        nameField.setText("");
        priceField.setText("");
        stockField.setText("");

        categoryBox.setSelectedIndex(0);

        table.clearSelection();
        nameField.requestFocus();
    }

    // Total food items for Dashboard
    public static int getTotalFoodItems() {

        try {

            return FoodDAO.getTotalFoodItems();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to load total food items.", e);
        }
    }

    // Total stock for Dashboard
    public static long getTotalStock() {

        try {

            return FoodDAO.getTotalStock();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to load total stock.", e);
        }
    }

    // Food list for Order Management
    public static ArrayList<FoodItem> getFoodList() {

        try {

            return FoodDAO.getAllFood();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to load food list.", e);
        }
    }
}

class FoodItem {

    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;

    // Constructor
    public FoodItem(int id, String name,
            String category, double price,
            int stock) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    // Getter methods
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    // Setter methods
    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}

class FoodDAO {

    // Add food item
    public static boolean addFood(FoodItem food)
            throws SQLException {

        String sql = "INSERT INTO food_items "
                + "(food_name, category, price, stock) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, food.getName());
            ps.setString(2, food.getCategory());
            ps.setBigDecimal(3,
                    BigDecimal.valueOf(food.getPrice()));
            ps.setInt(4, food.getStock());

            return ps.executeUpdate() > 0;
        }
    }

    // Get all food items
    public static ArrayList<FoodItem> getAllFood()
            throws SQLException {

        ArrayList<FoodItem> foodList = new ArrayList<>();

        String sql = "SELECT food_id, food_name, category, "
                + "price, stock FROM food_items ORDER BY food_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                FoodItem food = new FoodItem(
                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                );

                foodList.add(food);
            }
        }

        return foodList;
    }

    // Update food item
    public static boolean updateFood(FoodItem food)
            throws SQLException {

        String sql = "UPDATE food_items SET "
                + "food_name = ?, category = ?, "
                + "price = ?, stock = ? WHERE food_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, food.getName());
            ps.setString(2, food.getCategory());
            ps.setBigDecimal(3,
                    BigDecimal.valueOf(food.getPrice()));
            ps.setInt(4, food.getStock());
            ps.setInt(5, food.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete food item
    public static boolean deleteFood(int id)
            throws SQLException {

        String sql = "DELETE FROM food_items WHERE food_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Total food items for Dashboard
    public static int getTotalFoodItems()
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM food_items";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Total stock for Dashboard
    public static long getTotalStock()
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(stock), 0) "
                + "FROM food_items";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }
        }

        return 0;
    }
}
