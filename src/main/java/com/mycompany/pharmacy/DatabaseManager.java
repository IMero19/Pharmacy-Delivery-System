package com.mycompany.pharmacy;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class DatabaseManager {
    private static final String URL = "jdbc:derby:PharmacyDB;create=true";

    private DatabaseManager() {}

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = connect()) {
            createTables(conn);
            seedData(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();

        if (!tableExists(meta, "CUSTOMERS")) {
            executeUpdate(conn, "CREATE TABLE customers (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "name VARCHAR(100), email VARCHAR(100) UNIQUE, password VARCHAR(100), address VARCHAR(200))");
        }
        if (!tableExists(meta, "PHARMACISTS")) {
            executeUpdate(conn, "CREATE TABLE pharmacists (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "name VARCHAR(100), email VARCHAR(100) UNIQUE, password VARCHAR(100), address VARCHAR(200))");
        }
        if (!tableExists(meta, "MEDICINES")) {
            executeUpdate(conn, "CREATE TABLE medicines (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "name VARCHAR(100), description VARCHAR(200), quantity INT, price DOUBLE, requires_prescription BOOLEAN)");
        }
        if (!tableExists(meta, "PHARMACIES")) {
            executeUpdate(conn, "CREATE TABLE pharmacies (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "name VARCHAR(100), location VARCHAR(100))");
        }
        if (!tableExists(meta, "INVENTORY")) {
            executeUpdate(conn, "CREATE TABLE inventory (" +
                    "pharmacy_id INT, medicine_id INT, quantity INT, " +
                    "PRIMARY KEY(pharmacy_id, medicine_id))");
        }
        if (!tableExists(meta, "ORDERS")) {
            executeUpdate(conn, "CREATE TABLE orders (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "customer_id INT, pharmacy_id INT, status VARCHAR(50), total DOUBLE)");
        }
        if (!tableExists(meta, "ORDER_ITEMS")) {
            executeUpdate(conn, "CREATE TABLE order_items (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "order_id INT, medicine_id INT, quantity INT, price DOUBLE)");
        }
        if (!tableExists(meta, "PRESCRIPTIONS")) {
            executeUpdate(conn, "CREATE TABLE prescriptions (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "order_id INT, customer_id INT, status VARCHAR(50), details VARCHAR(500), image VARCHAR(200))");
        }
        if (!tableExists(meta, "PAYMENTS")) {
            executeUpdate(conn, "CREATE TABLE payments (" +
                    "id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "order_id INT, amount DOUBLE, status VARCHAR(50), card_number VARCHAR(25), expiry VARCHAR(10), cvv VARCHAR(5))");
        }
    }

    private static boolean tableExists(DatabaseMetaData meta, String tableName) throws SQLException {
        try (ResultSet rs = meta.getTables(null, null, tableName, null)) {
            return rs.next();
        }
    }

    public static ResultSet executeQuery(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement ps = prepare(conn, sql, params);
        return ps.executeQuery();
    }

    public static int executeUpdate(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = prepare(conn, sql, params)) {
            return ps.executeUpdate();
        }
    }

    private static PreparedStatement prepare(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    private static void seedData(Connection conn) throws SQLException {
        if (count(conn, "customers") == 0) {
            executeUpdate(conn, "INSERT INTO customers(name, email, password, address) VALUES (?, ?, ?, ?)",
                    "Omar Customer", "customer@pharmacy.com", "1234", "Cairo");
        }
        if (count(conn, "pharmacists") == 0) {
            executeUpdate(conn, "INSERT INTO pharmacists(name, email, password, address) VALUES (?, ?, ?, ?)",
                    "Sara Pharmacist", "pharmacist@pharmacy.com", "1234", "Giza");
        }
        if (count(conn, "medicines") == 0) {
            executeUpdate(conn, "INSERT INTO medicines(name, description, quantity, price, requires_prescription) VALUES (?, ?, ?, ?, ?)",
                    "Panadol", "Pain reliever", 100, 25.0, false);
            executeUpdate(conn, "INSERT INTO medicines(name, description, quantity, price, requires_prescription) VALUES (?, ?, ?, ?, ?)",
                    "Amoxicillin", "Antibiotic", 50, 60.0, true);
            executeUpdate(conn, "INSERT INTO medicines(name, description, quantity, price, requires_prescription) VALUES (?, ?, ?, ?, ?)",
                    "Vitamin C", "Supplement", 80, 40.0, false);
            executeUpdate(conn, "INSERT INTO medicines(name, description, quantity, price, requires_prescription) VALUES (?, ?, ?, ?, ?)",
                    "Insulin", "Diabetes medicine", 30, 150.0, true);
        }
        if (count(conn, "pharmacies") == 0) {
            executeUpdate(conn, "INSERT INTO pharmacies(name, location) VALUES (?, ?)", "Green Pharmacy", "Cairo");
            executeUpdate(conn, "INSERT INTO pharmacies(name, location) VALUES (?, ?)", "Family Pharmacy", "Nasr City");
            executeUpdate(conn, "INSERT INTO pharmacies(name, location) VALUES (?, ?)", "Quick Pharmacy", "Giza");
        }
        if (count(conn, "inventory") == 0) {
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (1,1,40)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (1,2,10)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (1,3,20)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (2,1,20)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (2,3,40)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (2,4,15)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (3,1,15)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (3,2,20)");
            executeUpdate(conn, "INSERT INTO inventory(pharmacy_id, medicine_id, quantity) VALUES (3,4,10)");
        }
    }

    private static int count(Connection conn, String tableName) throws SQLException {
        try (ResultSet rs = executeQuery(conn, "SELECT COUNT(*) FROM " + tableName)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static AuthResult authenticate(String role, String email, String password) {
        String table = "customer".equalsIgnoreCase(role) ? "customers" : "pharmacists";
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, "SELECT id, name, address FROM " + table + " WHERE email=? AND password=?",
                     email, password)) {
            if (rs.next()) {
                return new AuthResult(true, role, rs.getInt("id"), rs.getString("name"),
                        rs.getString("address"), "Login successful");
            }
            return new AuthResult(false, role, -1, "", "", "Invalid email or password.");
        } catch (SQLException e) {
            return new AuthResult(false, role, -1, "", "", "Database error: " + e.getMessage());
        }
    }

    public static List<Medicine> searchMedicines(String keyword) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT m.id, m.name, m.description, COALESCE(SUM(i.quantity),0) AS quantity, m.price, m.requires_prescription " +
                "FROM medicines m LEFT JOIN inventory i ON m.id = i.medicine_id " +
                "WHERE LOWER(m.name) LIKE ? OR LOWER(m.description) LIKE ? " +
                "GROUP BY m.id, m.name, m.description, m.price, m.requires_prescription ORDER BY m.name";
        String pattern = "%" + keyword.toLowerCase() + "%";
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, sql, pattern, pattern)) {
            while (rs.next()) {
                list.add(mapMedicine(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT m.id, m.name, m.description, COALESCE(SUM(i.quantity),0) AS quantity, m.price, m.requires_prescription " +
                "FROM medicines m LEFT JOIN inventory i ON m.id = i.medicine_id " +
                "GROUP BY m.id, m.name, m.description, m.price, m.requires_prescription ORDER BY m.id";
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, sql)) {
            while (rs.next()) {
                list.add(mapMedicine(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addMedicine(String name, String description, int quantity, double price, boolean requiresPrescription) {
        try (Connection conn = connect()) {
            return executeUpdate(conn,
                    "INSERT INTO medicines(name, description, quantity, price, requires_prescription) VALUES (?, ?, ?, ?, ?)",
                    name, description, quantity, price, requiresPrescription) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean updateMedicine(int id, String name, String description, int quantity, double price, boolean requiresPrescription) {
        try (Connection conn = connect()) {
            return executeUpdate(conn,
                    "UPDATE medicines SET name=?, description=?, quantity=?, price=?, requires_prescription=? WHERE id=?",
                    name, description, quantity, price, requiresPrescription, id) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean deleteMedicine(int id) {
        try (Connection conn = connect()) {
            return executeUpdate(conn, "DELETE FROM medicines WHERE id=?", id) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static List<Prescription> getPendingPrescriptions() {
        List<Prescription> list = new ArrayList<>();
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, "SELECT * FROM prescriptions WHERE status IN ('PENDING','RESUBMISSION_REQUESTED') ORDER BY id")) {
            while (rs.next()) {
                list.add(new Prescription(
                        rs.getInt("id"),
                        rs.getString("status"),
                        rs.getString("details"),
                        rs.getString("image")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean updatePrescriptionStatus(int prescriptionId, String status) {
        try (Connection conn = connect()) {
            int updated = executeUpdate(conn, "UPDATE prescriptions SET status=? WHERE id=?", status, prescriptionId);
            int orderId = -1;
            try (ResultSet rs = executeQuery(conn, "SELECT order_id FROM prescriptions WHERE id=?", prescriptionId)) {
                if (rs.next()) orderId = rs.getInt(1);
            }
            if (orderId != -1) {
                if ("APPROVED".equalsIgnoreCase(status)) {
                    executeUpdate(conn, "UPDATE orders SET status='PENDING_PHARMACIST' WHERE id=?", orderId);
                } else if ("REJECTED".equalsIgnoreCase(status)) {
                    executeUpdate(conn, "UPDATE orders SET status='REJECTED' WHERE id=?", orderId);
                } else if ("RESUBMISSION_REQUESTED".equalsIgnoreCase(status)) {
                    executeUpdate(conn, "UPDATE orders SET status='RESUBMISSION_REQUESTED' WHERE id=?", orderId);
                }
            }
            return updated > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static List<OrderSummary> getOrdersForCustomer(int customerId) {
        List<OrderSummary> list = new ArrayList<>();
        String sql = "SELECT o.id, o.status, o.total, COALESCE(p.name, 'Not assigned') AS pharmacy_name " +
                "FROM orders o LEFT JOIN pharmacies p ON o.pharmacy_id = p.id WHERE o.customer_id=? ORDER BY o.id DESC";
        try (Connection conn = connect(); ResultSet rs = executeQuery(conn, sql, customerId)) {
            while (rs.next()) {
                list.add(new OrderSummary(rs.getInt("id"), rs.getString("status"), rs.getString("pharmacy_name"), rs.getDouble("total")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Pharmacy> getPharmacies() {
        List<Pharmacy> list = new ArrayList<>();
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, "SELECT * FROM pharmacies ORDER BY id")) {
            while (rs.next()) {
                list.add(new Pharmacy(rs.getInt("id"), rs.getString("name"), rs.getString("location")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Medicine> getInventoryData(int pharmacyId) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT m.id, m.name, m.description, i.quantity, m.price, m.requires_prescription FROM inventory i JOIN medicines m ON i.medicine_id = m.id WHERE i.pharmacy_id = ? ORDER BY m.name";
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, sql, pharmacyId)) {
            while (rs.next()) {
                list.add(new Medicine(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getBoolean("requires_prescription")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean pharmacyHasStock(int pharmacyId, List<OrderItem> items) {
        String sql = "SELECT quantity FROM inventory WHERE pharmacy_id=? AND medicine_id=?";
        try (Connection conn = connect()) {
            for (OrderItem item : items) {
                try (ResultSet rs = executeQuery(conn, sql, pharmacyId, item.getMedicine().getMedicineId())) {
                    if (!rs.next() || rs.getInt(1) < item.getQuantity()) {
                        return false;
                    }
                }
            }
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static int createOrder(int customerId, String status, double total) throws SQLException {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO orders(customer_id, pharmacy_id, status, total) VALUES (?, NULL, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setString(2, status);
            ps.setDouble(3, total);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static void addOrderItem(int orderId, OrderItem item) throws SQLException {
        try (Connection conn = connect()) {
            executeUpdate(conn,
                    "INSERT INTO order_items(order_id, medicine_id, quantity, price) VALUES (?, ?, ?, ?)",
                    orderId, item.getMedicine().getMedicineId(), item.getQuantity(), item.getMedicine().getPrice());
        }
    }

    public static int createPrescription(int orderId, int customerId, String status, String details, String image) throws SQLException {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO prescriptions(order_id, customer_id, status, details, image) VALUES (?, ?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, orderId);
            ps.setInt(2, customerId);
            ps.setString(3, status);
            ps.setString(4, details);
            ps.setString(5, image);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int createPayment(int orderId, double amount, String status, Card card) throws SQLException {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO payments(order_id, amount, status, card_number, expiry, cvv) VALUES (?, ?, ?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, orderId);
            ps.setDouble(2, amount);
            ps.setString(3, status);
            ps.setString(4, mask(card.getCardNumber()));
            ps.setString(5, card.getExpiryDate());
            ps.setString(6, "***");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static String mask(String number) {
        if (number == null || number.length() < 4) return "****";
        return "**** **** **** " + number.substring(number.length() - 4);
    }

    public static void assignOrderPharmacy(int orderId, int pharmacyId) throws SQLException {
        try (Connection conn = connect()) {
            executeUpdate(conn, "UPDATE orders SET pharmacy_id=? WHERE id=?", pharmacyId, orderId);
        }
    }

    public static void updateOrderStatus(int orderId, String status) throws SQLException {
        try (Connection conn = connect()) {
            executeUpdate(conn, "UPDATE orders SET status=? WHERE id=?", status, orderId);
        }
    }

    public static void reduceInventory(int pharmacyId, List<OrderItem> items) throws SQLException {
        try (Connection conn = connect()) {
            for (OrderItem item : items) {
                executeUpdate(conn,
                        "UPDATE inventory SET quantity = quantity - ? WHERE pharmacy_id=? AND medicine_id=?",
                        item.getQuantity(), pharmacyId, item.getMedicine().getMedicineId());
            }
        }
    }


    public static Prescription getPrescriptionByOrderId(int orderId) {
        try (Connection conn = connect();
             ResultSet rs = executeQuery(conn, "SELECT * FROM prescriptions WHERE order_id=?", orderId)) {
            if (rs.next()) {
                return new Prescription(rs.getInt("id"), rs.getString("status"), rs.getString("details"), rs.getString("image"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean resubmitPrescription(int orderId, String details, String image) {
        try (Connection conn = connect()) {
            int updated = executeUpdate(conn,
                    "UPDATE prescriptions SET status='PENDING', details=?, image=? WHERE order_id=?",
                    details, image, orderId);
            if (updated > 0) {
                executeUpdate(conn, "UPDATE orders SET status='PENDING_PRESCRIPTION' WHERE id=?", orderId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            return false;
        }
    }

    public static java.util.List<PharmacistOrderSummary> getAllOrdersForPharmacist() {
        java.util.List<PharmacistOrderSummary> list = new java.util.ArrayList<>();
        String sql = "SELECT o.id, o.customer_id, c.name AS customer_name, o.status, o.total, " +
                "COALESCE(p.name, 'Not assigned') AS pharmacy_name, COALESCE(pr.status, 'N/A') AS prescription_status " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.id " +
                "LEFT JOIN pharmacies p ON o.pharmacy_id = p.id " +
                "LEFT JOIN prescriptions pr ON pr.order_id = o.id " +
                "ORDER BY o.id DESC";
        try (Connection conn = connect(); ResultSet rs = executeQuery(conn, sql)) {
            while (rs.next()) {
                list.add(new PharmacistOrderSummary(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("status"),
                        rs.getString("pharmacy_name"),
                        rs.getDouble("total"),
                        rs.getString("prescription_status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private static java.util.List<OrderItem> getOrderItems(int orderId) throws SQLException {
        java.util.List<OrderItem> items = new java.util.ArrayList<>();
        String sql = "SELECT oi.quantity, m.id, m.name, m.description, m.quantity AS stock_qty, m.price, m.requires_prescription " +
                "FROM order_items oi JOIN medicines m ON oi.medicine_id = m.id WHERE oi.order_id=?";
        try (Connection conn = connect(); ResultSet rs = executeQuery(conn, sql, orderId)) {
            while (rs.next()) {
                Medicine m = new Medicine(rs.getInt("id"), rs.getString("name"), rs.getString("description"),
                        rs.getInt("stock_qty"), rs.getDouble("price"), rs.getBoolean("requires_prescription"));
                items.add(new OrderItem(m, rs.getInt("quantity")));
            }
        }
        return items;
    }

    public static boolean pharmacistAcceptOrder(int orderId) {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            String status = null;
            Integer pharmacyId = null;
            try (ResultSet rs = executeQuery(conn, "SELECT status, pharmacy_id FROM orders WHERE id=?", orderId)) {
                if (rs.next()) {
                    status = rs.getString("status");
                    pharmacyId = (Integer) rs.getObject("pharmacy_id");
                }
            }
            if (status == null || !"PENDING_PHARMACIST".equalsIgnoreCase(status) || pharmacyId == null) {
                conn.rollback();
                return false;
            }
            java.util.List<OrderItem> items = getOrderItems(orderId);
            if (!pharmacyHasStock(pharmacyId, items)) {
                conn.rollback();
                return false;
            }
            for (OrderItem item : items) {
                executeUpdate(conn,
                        "UPDATE inventory SET quantity = quantity - ? WHERE pharmacy_id=? AND medicine_id=? AND quantity >= ?",
                        item.getQuantity(), pharmacyId, item.getMedicine().getMedicineId(), item.getQuantity());
            }
            executeUpdate(conn, "UPDATE orders SET status='CONFIRMED' WHERE id=?", orderId);
            conn.commit();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean pharmacistRejectOrder(int orderId) {
        try (Connection conn = connect()) {
            String status = null;
            try (ResultSet rs = executeQuery(conn, "SELECT status FROM orders WHERE id=?", orderId)) {
                if (rs.next()) status = rs.getString("status");
            }
            if (status == null || !"PENDING_PHARMACIST".equalsIgnoreCase(status)) return false;
            return executeUpdate(conn, "UPDATE orders SET status='REJECTED' WHERE id=?", orderId) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private static Medicine mapMedicine(ResultSet rs) throws SQLException {
        return new Medicine(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getInt("quantity"),
                rs.getDouble("price"),
                rs.getBoolean("requires_prescription"));
    }
}
