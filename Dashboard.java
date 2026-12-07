import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Dashboard extends JFrame {

    private JPanel contentPanel;

    private final Color NAVY = new Color(25, 55, 85);
    private final Color BACKGROUND = new Color(240, 244, 248);

    public Dashboard() {

        setTitle("College Canteen Management System");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(
                sidebar, BoxLayout.Y_AXIS));

        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("COLLEGE CANTEEN");
        logo.setFont(new Font("Arial", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(35));

        // Navigation buttons
        addMenuButton(sidebar, "Dashboard");
        addMenuButton(sidebar, "Food Menu");
        addMenuButton(sidebar, "New Order");
        addMenuButton(sidebar, "Billing");
        addMenuButton(sidebar, "Inventory");
        addMenuButton(sidebar, "Sales Report");

        sidebar.add(Box.createVerticalGlue());

        addMenuButton(sidebar, "Logout");

        // Main content area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND);

        // Footer
        JLabel footer = new JLabel(
                "College Canteen Management System | Version 1.0",
                SwingConstants.CENTER);

        footer.setFont(new Font("Arial", Font.PLAIN, 12));
        footer.setBorder(new EmptyBorder(10, 10, 10, 10));
        footer.setOpaque(true);
        footer.setBackground(new Color(226, 232, 240));

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);

        showDashboard();
    }

    // Create sidebar buttons
    private void addMenuButton(JPanel sidebar, String name) {

        JButton button = new JButton(name);

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(40, 75, 105));
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45));

        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {

            switch (name) {

                case "Dashboard":
                    showDashboard();
                    break;

                case "Food Menu":
                    contentPanel.removeAll();
                    contentPanel.add(
                            new FoodMenu(), BorderLayout.CENTER);
                    contentPanel.revalidate();
                    contentPanel.repaint();
                    break;
                case "New Order":
                    contentPanel.removeAll();
                    contentPanel.add(
                            new OrderManagement(), BorderLayout.CENTER);
                    contentPanel.revalidate();
                    contentPanel.repaint();
                    break;
                case "Billing":
                    contentPanel.removeAll();
                    contentPanel.add(
                            new Billing(), BorderLayout.CENTER);
                    contentPanel.revalidate();
                    contentPanel.repaint();
                    break;
                case "Inventory":
                    contentPanel.removeAll();
                    contentPanel.add(new Inventory(), BorderLayout.CENTER);
                    contentPanel.revalidate();
                    contentPanel.repaint();
                    break;
                case "Sales Report":
                    contentPanel.removeAll();
                    contentPanel.add(new SalesReport(), BorderLayout.CENTER);
                    contentPanel.revalidate();
                    contentPanel.repaint();
                    break;
                case "Logout":
                    logout();
                    break;

                default:
                    showModule(name);
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(12));
    }

    // Dashboard content
    private void showDashboard() {

        contentPanel.removeAll();

        JPanel dashboard = new JPanel(new BorderLayout(15, 20));
        dashboard.setBackground(BACKGROUND);
        dashboard.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(
                header, BoxLayout.Y_AXIS));

        header.setBackground(BACKGROUND);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(NAVY);

        JLabel welcome = new JLabel(
                "Welcome, Admin | Manage your canteen operations");

        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(welcome);

        // Statistics cards
        JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
        cards.setBackground(BACKGROUND);

        cards.add(createCard(
                "Total Food Items",
                String.valueOf(FoodMenu.getTotalFoodItems())));
        cards.add(createCard(
                "Today's Orders",
                String.valueOf(OrderManagement.getTotalOrders())));
        cards.add(createCard(
                "Today's Sales",
                String.format(
                        "Rs. %.2f", OrderManagement.getTotalSales())));
        cards.add(createCard(
                "Available Stock",
                String.valueOf(FoodMenu.getTotalStock())));

        // Recent orders section
        JPanel ordersPanel = new JPanel(new BorderLayout(10, 10));
        ordersPanel.setBackground(Color.WHITE);
        ordersPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel ordersHeading = new JLabel("Recent Orders");
        ordersHeading.setFont(new Font("Arial", Font.BOLD, 19));
        ordersHeading.setForeground(NAVY);

        String[] columns = {
                "Order ID", "Food Item", "Quantity", "Amount"
        };

        DefaultTableModel model = new DefaultTableModel(
                columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Object[] order : OrderManagement.getOrderHistory()) {
            model.addRow(order);
        }
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(600, 150));

        ordersPanel.add(ordersHeading, BorderLayout.NORTH);
        ordersPanel.add(scrollPane, BorderLayout.CENTER);

        dashboard.add(header, BorderLayout.NORTH);
        dashboard.add(cards, BorderLayout.CENTER);
        dashboard.add(ordersPanel, BorderLayout.SOUTH);

        contentPanel.add(dashboard, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // Create statistics card
    private JPanel createCard(String title, String value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(
                card, BoxLayout.Y_AXIS));

        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(NAVY);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(valueLabel);

        return card;
    }

    // Temporary module screen
    private void showModule(String moduleName) {

        contentPanel.removeAll();

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel(moduleName);
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(NAVY);

        JLabel message = new JLabel(
                moduleName + " module will be developed soon.",
                SwingConstants.CENTER);

        message.setFont(new Font("Arial", Font.PLAIN, 18));

        panel.add(heading, BorderLayout.NORTH);
        panel.add(message, BorderLayout.CENTER);

        contentPanel.add(panel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // Logout functionality
    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            Login login = new Login();
            login.setVisible(true);
        }
    }
}
