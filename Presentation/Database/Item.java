package inventory;

// ---------- imports ----------
import java.time.LocalDateTime;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// ---------- inventory item POJO ----------
public class Item {
    private int id;
    private String sku;
    private String name;
    private String description;
    private int quantity;
    private double price;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Item() {}

    public Item(int id, String sku, String name, String description, int quantity,
                double price, String category, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.quantity = quantity;
        this.price = price;
        this.category = category;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ---------- accessors ----------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ---------- static CRUD methods ----------

    public static List<Item> findAll() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items ORDER BY name";
        try (Connection conn = Database.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) items.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return items;
    }

    public static Item findById(int id) {
        String sql = "SELECT * FROM items WHERE id = ?";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public static Item findBySku(String sku) {
        String sql = "SELECT * FROM items WHERE sku = ?";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sku);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public static String findMaxSku() {
        String sql = "SELECT sku FROM items ORDER BY CAST(SUBSTR(sku, 5) AS INTEGER) DESC LIMIT 1";
        try (Connection conn = Database.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getString("sku");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public static void insert(Item item) {
        String sql = "INSERT INTO items (sku, name, description, quantity, price, category) VALUES (?,?,?,?,?,?)";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getSku());
            ps.setString(2, item.getName());
            ps.setString(3, item.getDescription());
            ps.setInt(4, item.getQuantity());
            ps.setDouble(5, item.getPrice());
            ps.setString(6, item.getCategory());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void update(Item item) {
        String sql = "UPDATE items SET sku=?, name=?, description=?, quantity=?, price=?, category=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getSku());
            ps.setString(2, item.getName());
            ps.setString(3, item.getDescription());
            ps.setInt(4, item.getQuantity());
            ps.setDouble(5, item.getPrice());
            ps.setString(6, item.getCategory());
            ps.setInt(7, item.getId());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void delete(int id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static Item map(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setId(rs.getInt("id"));
        item.setSku(rs.getString("sku"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getDouble("price"));
        item.setCategory(rs.getString("category"));
        if (rs.getTimestamp("created_at") != null)
            item.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null)
            item.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return item;
    }
}
