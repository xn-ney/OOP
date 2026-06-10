package inventory.dao;

// ---------- imports ----------
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

// ---------- sqlite connection + schema ----------
public class Database {
    private static final String URL = "jdbc:sqlite:inventory.db";
    private static Database instance;

    private Database() {
        initSchema();
    }

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    // ---------- create tables and seed data ----------
    private void initSchema() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "role TEXT NOT NULL CHECK(role IN ('ADMIN', 'STAFF')))");

            stmt.execute("CREATE TABLE IF NOT EXISTS items (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "sku TEXT UNIQUE NOT NULL," +
                    "name TEXT NOT NULL," +
                    "description TEXT," +
                    "quantity INTEGER NOT NULL DEFAULT 0," +
                    "price REAL NOT NULL DEFAULT 0.0," +
                    "category TEXT," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("INSERT OR IGNORE INTO users (username, password, role) VALUES " +
                    "('admin', 'admin123', 'ADMIN')");
            stmt.execute("INSERT OR IGNORE INTO users (username, password, role) VALUES " +
                    "('staff', 'staff123', 'STAFF')");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize schema", e);
        }
    }
}
