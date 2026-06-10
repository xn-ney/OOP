package inventory.service;

// ---------- imports ----------
import inventory.dao.ItemDAO;
import inventory.model.Item;
import java.util.List;

// ---------- business logic facade ----------
public class InventoryService {
    private final ItemDAO itemDAO = new ItemDAO();

    public List<Item> getAllItems() {
        return itemDAO.findAll();
    }

    public Item getItem(int id) {
        return itemDAO.findById(id);
    }

    public boolean isSkuTaken(String sku) {
        return itemDAO.findBySku(sku) != null;
    }

    public String generateNextSku() {
        String max = itemDAO.findMaxSku();
        if (max == null) return "SKU-001";
        int num = Integer.parseInt(max.substring(4));
        return String.format("SKU-%03d", num + 1);
    }

    public void addItem(Item item) {
        itemDAO.insert(item);
    }

    public void updateItem(Item item) {
        itemDAO.update(item);
    }

    public void deleteItem(int id) {
        itemDAO.delete(id);
    }
}
