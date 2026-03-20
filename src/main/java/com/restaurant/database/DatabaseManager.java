package com.restaurant.database;

import com.restaurant.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:food_ordering.db");
            createTables();
            seedData();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                email TEXT,
                phone TEXT,
                address TEXT,
                role TEXT NOT NULL
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS menu_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                price REAL NOT NULL,
                category TEXT,
                available INTEGER DEFAULT 1,
                image_emoji TEXT
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER,
                customer_name TEXT,
                customer_address TEXT,
                total_amount REAL,
                status TEXT DEFAULT 'PENDING',
                payment_method TEXT,
                payment_status TEXT,
                order_time TEXT,
                delivery_time TEXT,
                delivery_person_name TEXT,
                FOREIGN KEY (customer_id) REFERENCES users(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS order_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER,
                menu_item_id INTEGER,
                menu_item_name TEXT,
                quantity INTEGER,
                unit_price REAL,
                FOREIGN KEY (order_id) REFERENCES orders(id)
            )
        """);

        stmt.close();
    }

    private void seedData() throws SQLException {
        // Check if already seeded
        PreparedStatement check = connection.prepareStatement("SELECT COUNT(*) FROM users");
        ResultSet rs = check.executeQuery();
        if (rs.getInt(1) > 0) {
            rs.close(); check.close();
            return;
        }
        rs.close(); check.close();

        // Seed users
        String insertUser = "INSERT INTO users (username, password, email, phone, address, role) VALUES (?,?,?,?,?,?)";
        PreparedStatement ps = connection.prepareStatement(insertUser);

        Object[][] users = {
            {"admin", "admin123", "admin@restaurant.com", "9800000001", "Restaurant Address", "OWNER"},
            {"samir", "samir123", "samir@email.com", "9800000002", "Kathmandu, Nepal", "CUSTOMER"},
            {"delivery1", "del123", "delivery@email.com", "9800000003", "Kathmandu", "DELIVERY"},
            {"customer1", "cust123", "cust1@email.com", "9800000004", "Lalitpur, Nepal", "CUSTOMER"},
        };

        for (Object[] u : users) {
            ps.setString(1, (String) u[0]);
            ps.setString(2, (String) u[1]);
            ps.setString(3, (String) u[2]);
            ps.setString(4, (String) u[3]);
            ps.setString(5, (String) u[4]);
            ps.setString(6, (String) u[5]);
            ps.executeUpdate();
        }
        ps.close();

        // Seed menu items
        String insertItem = "INSERT INTO menu_items (name, description, price, category, available, image_emoji) VALUES (?,?,?,?,1,?)";
        ps = connection.prepareStatement(insertItem);

        Object[][] items = {
            {"Momo (Steamed)", "Juicy steamed dumplings with spicy sauce", 150.0, "Nepali", "🥟"},
            {"Momo (Fried)", "Crispy fried dumplings with tomato chutney", 170.0, "Nepali", "🥟"},
            {"Dal Bhat Set", "Traditional dal bhat with vegetables and pickle", 250.0, "Nepali", "🍚"},
            {"Chowmein", "Stir-fried noodles with vegetables and egg", 180.0, "Chinese", "🍜"},
            {"Thukpa", "Warm Tibetan noodle soup", 200.0, "Tibetan", "🍲"},
            {"Burger", "Beef burger with lettuce, tomato & cheese", 220.0, "Fast Food", "🍔"},
            {"Pizza Margherita", "Classic pizza with tomato sauce & mozzarella", 350.0, "Italian", "🍕"},
            {"Spring Roll", "Crispy vegetable spring rolls", 120.0, "Chinese", "🌯"},
            {"Fried Rice", "Egg fried rice with vegetables", 200.0, "Chinese", "🍳"},
            {"Samosa", "Crispy pastry with spiced potato filling", 80.0, "Snacks", "🥐"},
            {"Lassi", "Sweet or salted yogurt drink", 100.0, "Beverages", "🥛"},
            {"Cold Coffee", "Chilled coffee with milk and ice cream", 150.0, "Beverages", "☕"},
            {"Masala Tea", "Spiced Nepali milk tea", 60.0, "Beverages", "🍵"},
            {"Chicken Curry", "Rich chicken curry served with rice", 300.0, "Nepali", "🍗"},
            {"Paneer Tikka", "Grilled cottage cheese with spices", 280.0, "Indian", "🧀"},
        };

        for (Object[] item : items) {
            ps.setString(1, (String) item[0]);
            ps.setString(2, (String) item[1]);
            ps.setDouble(3, (Double) item[2]);
            ps.setString(4, (String) item[3]);
            ps.setString(5, (String) item[4]);
            ps.executeUpdate();
        }
        ps.close();
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== USER OPERATIONS ====================

    public User authenticate(String username, String password) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = mapUser(rs);
                rs.close(); ps.close();
                return user;
            }
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean registerUser(User user) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO users (username, password, email, phone, address, role) VALUES (?,?,?,?,?,?)");
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddress());
            ps.setString(6, user.getRole());
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean usernameExists(String username) {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT id FROM users WHERE username=?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();
            rs.close(); ps.close();
            return exists;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setRole(rs.getString("role"));
        return user;
    }

    // ==================== MENU OPERATIONS ====================

    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM menu_items ORDER BY category, name");
            while (rs.next()) items.add(mapMenuItem(rs));
            rs.close(); stmt.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    public List<MenuItem> getMenuItemsByCategory(String category) {
        List<MenuItem> items = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM menu_items WHERE category=? ORDER BY name");
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) items.add(mapMenuItem(rs));
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("All");
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DISTINCT category FROM menu_items ORDER BY category");
            while (rs.next()) categories.add(rs.getString("category"));
            rs.close(); stmt.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return categories;
    }

    public boolean addMenuItem(MenuItem item) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO menu_items (name, description, price, category, available, image_emoji) VALUES (?,?,?,?,?,?)");
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, item.getCategory());
            ps.setInt(5, item.isAvailable() ? 1 : 0);
            ps.setString(6, item.getImageEmoji());
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateMenuItem(MenuItem item) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "UPDATE menu_items SET name=?, description=?, price=?, category=?, available=?, image_emoji=? WHERE id=?");
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, item.getCategory());
            ps.setInt(5, item.isAvailable() ? 1 : 0);
            ps.setString(6, item.getImageEmoji());
            ps.setInt(7, item.getId());
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteMenuItem(int id) {
        try {
            PreparedStatement ps = connection.prepareStatement("DELETE FROM menu_items WHERE id=?");
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private MenuItem mapMenuItem(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setCategory(rs.getString("category"));
        item.setAvailable(rs.getInt("available") == 1);
        item.setImageEmoji(rs.getString("image_emoji"));
        return item;
    }

    // ==================== ORDER OPERATIONS ====================

    public int placeOrder(Order order) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO orders (customer_id, customer_name, customer_address, total_amount, status, payment_method, payment_status, order_time) VALUES (?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, order.getCustomerId());
            ps.setString(2, order.getCustomerName());
            ps.setString(3, order.getCustomerAddress());
            ps.setDouble(4, order.getTotalAmount());
            ps.setString(5, order.getStatus());
            ps.setString(6, order.getPaymentMethod());
            ps.setString(7, order.getPaymentStatus());
            ps.setString(8, LocalDateTime.now().toString());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int orderId = -1;
            if (keys.next()) orderId = keys.getInt(1);
            keys.close(); ps.close();

            // Insert order items
            if (orderId > 0) {
                for (OrderItem item : order.getItems()) {
                    PreparedStatement ips = connection.prepareStatement(
                        "INSERT INTO order_items (order_id, menu_item_id, menu_item_name, quantity, unit_price) VALUES (?,?,?,?,?)");
                    ips.setInt(1, orderId);
                    ips.setInt(2, item.getMenuItemId());
                    ips.setString(3, item.getMenuItemName());
                    ips.setInt(4, item.getQuantity());
                    ips.setDouble(5, item.getUnitPrice());
                    ips.executeUpdate();
                    ips.close();
                }
            }
            return orderId;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM orders WHERE customer_id=? ORDER BY order_time DESC");
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Order order = mapOrder(rs);
                order.setItems(getOrderItems(order.getId()));
                orders.add(order);
            }
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM orders ORDER BY order_time DESC");
            while (rs.next()) {
                Order order = mapOrder(rs);
                order.setItems(getOrderItems(order.getId()));
                orders.add(order);
            }
            rs.close(); stmt.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "UPDATE orders SET status=? WHERE id=?");
            ps.setString(1, status);
            ps.setInt(2, orderId);
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM order_items WHERE order_id=?");
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getInt("id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setMenuItemId(rs.getInt("menu_item_id"));
                item.setMenuItemName(rs.getString("menu_item_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                items.add(item);
            }
            rs.close(); ps.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setCustomerAddress(rs.getString("customer_address"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setPaymentStatus(rs.getString("payment_status"));
        String ot = rs.getString("order_time");
        if (ot != null) order.setOrderTime(LocalDateTime.parse(ot));
        order.setDeliveryPersonName(rs.getString("delivery_person_name"));
        return order;
    }

    // ==================== STATS ====================

    public int getTotalOrders() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM orders");
            int count = rs.getInt(1);
            rs.close(); stmt.close();
            return count;
        } catch (SQLException e) { return 0; }
    }

    public double getTotalRevenue() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT SUM(total_amount) FROM orders WHERE status != 'CANCELLED'");
            double total = rs.getDouble(1);
            rs.close(); stmt.close();
            return total;
        } catch (SQLException e) { return 0; }
    }

    public int getPendingOrders() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM orders WHERE status='PENDING' OR status='CONFIRMED' OR status='PREPARING'");
            int count = rs.getInt(1);
            rs.close(); stmt.close();
            return count;
        } catch (SQLException e) { return 0; }
    }

    public int getTotalMenuItems() {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM menu_items");
            int count = rs.getInt(1);
            rs.close(); stmt.close();
            return count;
        } catch (SQLException e) { return 0; }
    }
}
