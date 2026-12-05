package db;

import model.*;
import java.sql.*;
import java.util.ArrayList;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:rental_system.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initDatabase() {
        String createVehicles = """
                CREATE TABLE IF NOT EXISTS vehicles (
                    reg_no TEXT PRIMARY KEY,
                    type TEXT NOT NULL,
                    brand TEXT NOT NULL,
                    daily_rate REAL NOT NULL,
                    status TEXT NOT NULL
                );
                """;

        String createCustomers = """
                CREATE TABLE IF NOT EXISTS customers (
                    cust_id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    nic TEXT UNIQUE NOT NULL,
                    phone TEXT NOT NULL,
                    email TEXT NOT NULL
                );
                """;

        String createRentals = """
                CREATE TABLE IF NOT EXISTS rentals (
                    rental_id TEXT PRIMARY KEY,
                    cust_id TEXT NOT NULL,
                    reg_no TEXT NOT NULL,
                    days INTEGER NOT NULL,
                    total_fee REAL NOT NULL,
                    status TEXT NOT NULL
                );
                """;

        boolean isNewDb = false;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(createVehicles);
            stmt.execute(createCustomers);
            stmt.execute(createRentals);

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM vehicles")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    isNewDb = true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (isNewDb) {
            addVehicle(new Car("CAR-101", "Toyota Axio", 6500.0));
            addVehicle(new Van("VAN-202", "Toyota HiAce", 11000.0));
            addCustomer(new Customer("CST-001", "Kasun Perera", "991234567V", "0771234567", "kasun@gmail.com"));
            addCustomer(new Customer("CST-002", "Nimali Silva", "200156789123", "0719876543", "nimali@gmail.com"));
        }
    }

    // ==================== VEHICLES CRUD ====================
    public static ArrayList<Vehicle> getAllVehicles() {
        ArrayList<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String regNo = rs.getString("reg_no");
                String type = rs.getString("type");
                String brand = rs.getString("brand");
                double rate = rs.getDouble("daily_rate");
                String status = rs.getString("status");

                Vehicle v = switch (type) {
                    case "Van" -> new Van(regNo, brand, rate);
                    case "SUV" -> new SUV(regNo, brand, rate);
                    case "Bus" -> new Bus(regNo, brand, rate);
                    case "Motorbike" -> new Motorbike(regNo, brand, rate);
                    case "ThreeWheeler" -> new ThreeWheeler(regNo, brand, rate);
                    default -> new Car(regNo, brand, rate);
                };
                v.setStatus(status);
                list.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addVehicle(Vehicle v) {
        String sql = "INSERT INTO vehicles(reg_no, type, brand, daily_rate, status) VALUES(?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getRegNo());
            ps.setString(2, v.getType());
            ps.setString(3, v.getBrand());
            ps.setDouble(4, v.getDailyRate());
            ps.setString(5, v.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateVehicle(Vehicle v) {
        String sql = "UPDATE vehicles SET brand = ?, daily_rate = ? WHERE reg_no = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getBrand());
            ps.setDouble(2, v.getDailyRate());
            ps.setString(3, v.getRegNo());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateVehicleStatus(String regNo, String status) {
        String sql = "UPDATE vehicles SET status = ? WHERE reg_no = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, regNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteVehicle(String regNo) {
        String sql = "DELETE FROM vehicles WHERE reg_no = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, regNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== CUSTOMERS CRUD ====================
    public static ArrayList<Customer> getAllCustomers() {
        ArrayList<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(
                        rs.getString("cust_id"),
                        rs.getString("name"),
                        rs.getString("nic"),
                        rs.getString("phone"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addCustomer(Customer c) {
        String sql = "INSERT INTO customers(cust_id, name, nic, phone, email) VALUES(?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCustId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getNic());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateCustomer(Customer c) {
        String sql = "UPDATE customers SET name = ?, nic = ?, phone = ?, email = ? WHERE cust_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getNic());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getCustId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteCustomer(String custId) {
        String sql = "DELETE FROM customers WHERE cust_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, custId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== RENTALS CRUD & ANALYTICS ====================
    public static ArrayList<Rental> getAllRentals(ArrayList<Customer> customers, ArrayList<Vehicle> vehicles) {
        ArrayList<Rental> list = new ArrayList<>();
        String sql = "SELECT * FROM rentals";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String rentalId = rs.getString("rental_id");
                String custId = rs.getString("cust_id");
                String regNo = rs.getString("reg_no");
                int days = rs.getInt("days");
                double totalFee = rs.getDouble("total_fee");
                String status = rs.getString("status");

                Customer matchedCust = customers.stream()
                        .filter(c -> c.getCustId().equals(custId))
                        .findFirst()
                        .orElse(new Customer(custId, "Deleted Customer", "000000000V", "0000000000", "na@mail.com"));

                Vehicle matchedVeh = vehicles.stream()
                        .filter(v -> v.getRegNo().equals(regNo))
                        .findFirst()
                        .orElse(new Car(regNo, "Archived Vehicle", 0));

                list.add(new Rental(rentalId, matchedCust, matchedVeh, days, totalFee, status));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static double getTotalIncome() {
        String sql = "SELECT COALESCE(SUM(total_fee), 0) FROM rentals";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public static void addRental(Rental r) {
        String sql = "INSERT INTO rentals(rental_id, cust_id, reg_no, days, total_fee, status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRentalId());
            ps.setString(2, r.getCustomer().getCustId());
            ps.setString(3, r.getVehicle().getRegNo());
            ps.setInt(4, r.getDays());
            ps.setDouble(5, r.getTotalFee());
            ps.setString(6, r.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        updateVehicleStatus(r.getVehicle().getRegNo(), "Rented");
    }

    public static void markRentalReturned(Rental r) {
        String sql = "UPDATE rentals SET status = 'Returned' WHERE rental_id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRentalId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        updateVehicleStatus(r.getVehicle().getRegNo(), "Available");
    }
}