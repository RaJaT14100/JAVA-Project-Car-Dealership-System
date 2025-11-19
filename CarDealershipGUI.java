import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

// Car Class
class Car {
    private String id;
    private String name;
    private int year;
    private double price;

    public Car(String id, String name, int year, double price) {
        this.id = id;
        this.name = name;
        this.year = year;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getYear() { return year; }
    public double getPrice() { return price; }

    public void setName(String name) { this.name = name; }
    public void setYear(int year) { this.year = year; }
    public void setPrice(double price) { this.price = price; }

    public String toFileString() {
        return id + "," + name + "," + year + "," + price;
    }
}

// Car Manager Class
class CarManager {
    private final String filePath = "cars.txt";

    public List<Car> loadCars() {
        List<Car> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] d = line.split(",");
                list.add(new Car(d[0], d[1], Integer.parseInt(d[2]), Double.parseDouble(d[3])));
            }
        } catch (Exception e) {
            // File doesn't exist or empty
        }
        return list;
    }

    public void saveCars(List<Car> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            for (Car c : list) pw.println(c.toFileString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// Main Swing Application
class CarManagementSwing extends JFrame {

    private CarManager carManager = new CarManager();
    private String userType;
    private JTable table;
    private DefaultTableModel tableModel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CarManagementSwing app = new CarManagementSwing();
            app.showLoginScreen();
        });
    }

    // Login Screen
    public void showLoginScreen() {
        JFrame loginFrame = new JFrame("Login - Car Management System");
        loginFrame.setSize(400, 350);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLabel = new JLabel("🚗 Car Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(79, 70, 229));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(userLabel, gbc);

        gbc.gridx = 1;
        JTextField userField = new JTextField(15);
        panel.add(userField, gbc);

        // Password
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(passLabel, gbc);

        gbc.gridx = 1;
        JPasswordField passField = new JPasswordField(15);
        panel.add(passField, gbc);

        // Error Label
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(errorLabel, gbc);

        // Login Button
        gbc.gridy = 4;
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(79, 70, 229));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(loginButton, gbc);

        // Info
        gbc.gridy = 5;
        JLabel infoLabel = new JLabel("<html><center>Demo Credentials:<br>Seller: admin / admin123<br>Buyer: buyer / buyer123</center></html>");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        infoLabel.setForeground(new Color(107, 114, 128));
        panel.add(infoLabel, gbc);

        loginButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            try {
                Properties p = new Properties();
                p.load(new FileInputStream("config.properties"));

                if (username.equals(p.getProperty("admin.username")) &&
                        password.equals(p.getProperty("admin.password"))) {
                    userType = "seller";
                    loginFrame.dispose();
                    showMainScreen();
                } else if (username.equals(p.getProperty("buyer.username")) &&
                        password.equals(p.getProperty("buyer.password"))) {
                    userType = "buyer";
                    loginFrame.dispose();
                    showMainScreen();
                } else {
                    errorLabel.setText("Invalid credentials!");
                }
            } catch (Exception ex) {
                // Use hardcoded credentials if config file doesn't exist
                if (username.equals("admin") && password.equals("admin123")) {
                    userType = "seller";
                    loginFrame.dispose();
                    showMainScreen();
                } else if (username.equals("buyer") && password.equals("buyer123")) {
                    userType = "buyer";
                    loginFrame.dispose();
                    showMainScreen();
                } else {
                    errorLabel.setText("Invalid credentials!");
                }
            }
        });

        // Allow Enter key to login
        passField.addActionListener(e -> loginButton.doClick());

        loginFrame.add(panel);
        loginFrame.setVisible(true);
    }

    // Main Screen
    public void showMainScreen() {
        setTitle("Car Management System - " + (userType.equals("seller") ? "Seller" : "Buyer"));
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(79, 70, 229));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("🚗 Car Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("User: " + (userType.equals("seller") ? "Seller" : "Buyer"));
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(239, 68, 68));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            dispose();
            showLoginScreen();
        });

        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftTop.setBackground(new Color(79, 70, 229));
        leftTop.add(titleLabel);
        leftTop.add(Box.createHorizontalStrut(20));
        leftTop.add(userLabel);

        topPanel.add(leftTop, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Car Name", "Year", "Price ($)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(243, 244, 246));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));

        refreshTable();

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        if (userType.equals("seller")) {
            JButton addButton = createButton("Add Car", new Color(16, 185, 129));
            JButton updateButton = createButton("Update Car", new Color(59, 130, 246));
            JButton deleteButton = createButton("Delete Car", new Color(239, 68, 68));
            JButton refreshButton = createButton("Refresh", new Color(107, 114, 128));

            addButton.addActionListener(e -> showAddCarDialog());
            updateButton.addActionListener(e -> showUpdateCarDialog());
            deleteButton.addActionListener(e -> deleteCar());
            refreshButton.addActionListener(e -> refreshTable());

            buttonPanel.add(addButton);
            buttonPanel.add(updateButton);
            buttonPanel.add(deleteButton);
            buttonPanel.add(refreshButton);
        } else {
            JButton refreshButton = createButton("Refresh", new Color(107, 114, 128));
            refreshButton.addActionListener(e -> refreshTable());
            buttonPanel.add(refreshButton);
        }

        // Add components
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // Create Styled Button
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }

    // Refresh Table
    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Car> cars = carManager.loadCars();
        for (Car car : cars) {
            tableModel.addRow(new Object[]{car.getId(), car.getName(), car.getYear(), car.getPrice()});
        }
    }

    // Add Car Dialog
    private void showAddCarDialog() {
        JDialog dialog = new JDialog(this, "Add New Car", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField yearField = new JTextField(20);
        JTextField priceField = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Car ID:"), gbc);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Car Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        panel.add(yearField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        panel.add(priceField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addButton = createButton("Add", new Color(16, 185, 129));
        JButton cancelButton = createButton("Cancel", new Color(107, 114, 128));

        addButton.addActionListener(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());

                if (id.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                List<Car> cars = carManager.loadCars();
                cars.add(new Car(id, name, year, price));
                carManager.saveCars(cars);
                refreshTable();
                JOptionPane.showMessageDialog(dialog, "Car added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for Year and Price!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // Update Car Dialog
    private void showUpdateCarDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car to update!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(selectedRow, 0);
        List<Car> cars = carManager.loadCars();
        Car selectedCar = cars.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);

        if (selectedCar == null) return;

        JDialog dialog = new JDialog(this, "Update Car", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(selectedCar.getName(), 20);
        JTextField yearField = new JTextField(String.valueOf(selectedCar.getYear()), 20);
        JTextField priceField = new JTextField(String.valueOf(selectedCar.getPrice()), 20);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Car Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        panel.add(yearField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        panel.add(priceField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton updateButton = createButton("Update", new Color(59, 130, 246));
        JButton cancelButton = createButton("Cancel", new Color(107, 114, 128));

        updateButton.addActionListener(e -> {
            try {
                selectedCar.setName(nameField.getText().trim());
                selectedCar.setYear(Integer.parseInt(yearField.getText().trim()));
                selectedCar.setPrice(Double.parseDouble(priceField.getText().trim()));

                carManager.saveCars(cars);
                refreshTable();
                JOptionPane.showMessageDialog(dialog, "Car updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // Delete Car
    private void deleteCar() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car to delete!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete: " + name + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            List<Car> cars = carManager.loadCars();
            cars.removeIf(c -> c.getId().equals(id));
            carManager.saveCars(cars);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Car deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
 }
}
}