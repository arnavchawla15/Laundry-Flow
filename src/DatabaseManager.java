import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    
    // SQLite connection string
    private static final String DB_URL = "jdbc:sqlite:laundryflow.db";

    /**
     * Boilerplate to connect to the DB
     */
    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
        } catch (Exception e) {
            System.out.println("Connection failed! " + e.getMessage());
        }
        return conn;
    }

    /**
     * Create the database tables if they do not exist
     */
    public static void initializeDatabase() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS Users ("
                + "enrollmentNumber TEXT PRIMARY KEY,"
                + "password TEXT NOT NULL,"
                + "role TEXT NOT NULL,"
                + "phoneNumber TEXT);";

        String createRecordsTable = "CREATE TABLE IF NOT EXISTS LaundryRecords ("
                + "bagNumber TEXT PRIMARY KEY,"
                + "enrollmentNumber TEXT,"
                + "dropDate TEXT,"
                + "pickupDate TEXT,"
                + "shirt INTEGER,"
                + "pant INTEGER,"
                + "tshirt INTEGER,"
                + "towel INTEGER,"
                + "socks INTEGER,"
                + "undergarments INTEGER,"
                + "totalItems INTEGER,"
                + "status TEXT"
                + ");";

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createRecordsTable);
            
            // Auto-inject a default Admin if it doesn't exist
            String insertAdmin = "INSERT OR IGNORE INTO Users(enrollmentNumber, password, role, phoneNumber) VALUES('admin', 'admin123', 'Admin', 'N/A')";
            stmt.execute(insertAdmin);
            
            System.out.println("Database Initialized!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- USER MANAGEMENT ---

    public static User authenticateUser(String enrollment, String password) {
        String query = "SELECT * FROM Users WHERE enrollmentNumber = ? AND password = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollment);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new User(
                    rs.getString("enrollmentNumber"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getString("phoneNumber")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // Login failed
    }

    public static List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String query = "SELECT * FROM Users";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(new User(
                    rs.getString("enrollmentNumber"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getString("phoneNumber")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addUser(User user) {
        String query = "INSERT INTO Users(enrollmentNumber, password, role, phoneNumber) VALUES(?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, user.getEnrollmentNumber());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole());
            pstmt.setString(4, user.getPhoneNumber());
            pstmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void deleteUser(String enrollment) {
        if (enrollment.equals("admin")) return; // Protect super admin!
        
        String query = "DELETE FROM Users WHERE enrollmentNumber = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollment);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean updateUser(String enrollment, String newRole, String newPhone) {
        if (enrollment.equals("admin")) return false; // Prevent modifying super admin!
        String query = "UPDATE Users SET role = ?, phoneNumber = ? WHERE enrollmentNumber = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, newRole);
            pstmt.setString(2, newPhone);
            pstmt.setString(3, enrollment);
            pstmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- LAUNDRY RECORD MANAGEMENT ---

    public static void saveRecord(LaundryRecord record) {
        String query = "REPLACE INTO LaundryRecords(bagNumber, enrollmentNumber, dropDate, pickupDate, shirt, pant, tshirt, towel, socks, undergarments, totalItems, status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, record.getBagNumber());
            pstmt.setString(2, record.getEnrollmentNumber());
            pstmt.setString(3, record.getDropDate());
            pstmt.setString(4, record.getPickupDate());
            pstmt.setInt(5, record.getShirt());
            pstmt.setInt(6, record.getPant());
            pstmt.setInt(7, record.getTshirt());
            pstmt.setInt(8, record.getTowel());
            pstmt.setInt(9, record.getSocks());
            pstmt.setInt(10, record.getUndergarments());
            pstmt.setInt(11, record.getTotalItems());
            pstmt.setString(12, record.getStatus());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static LaundryRecord findByBagNumber(String searchBagNumber) {
        String query = "SELECT * FROM LaundryRecords WHERE bagNumber = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, searchBagNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                LaundryRecord record = new LaundryRecord();
                record.setBagNumber(rs.getString("bagNumber"));
                record.setEnrollmentNumber(rs.getString("enrollmentNumber"));
                record.setDropDate(rs.getString("dropDate"));
                record.setPickupDate(rs.getString("pickupDate"));
                record.setShirt(rs.getInt("shirt"));
                record.setPant(rs.getInt("pant"));
                record.setTshirt(rs.getInt("tshirt"));
                record.setTowel(rs.getInt("towel"));
                record.setSocks(rs.getInt("socks"));
                record.setUndergarments(rs.getInt("undergarments"));
                record.setTotalItems(rs.getInt("totalItems"));
                record.setStatus(rs.getString("status"));
                return record;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<LaundryRecord> getBagsForStudent(String enrollment) {
        List<LaundryRecord> list = new ArrayList<>();
        String query = "SELECT * FROM LaundryRecords WHERE enrollmentNumber = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollment);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                LaundryRecord record = new LaundryRecord();
                record.setBagNumber(rs.getString("bagNumber"));
                record.setEnrollmentNumber(rs.getString("enrollmentNumber"));
                record.setDropDate(rs.getString("dropDate"));
                record.setPickupDate(rs.getString("pickupDate"));
                record.setTotalItems(rs.getInt("totalItems"));
                record.setStatus(rs.getString("status"));
                list.add(record);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
