package inventory.model;

import java.util.List;

public class ItemService {
    private final ItemDAO itemDAO;

    public ItemService() {
        this.itemDAO = new ItemDAO();
    }

    public List<Item> findAll() {
        return itemDAO.findAll();
    }

    public Item findById(int id) {
        return itemDAO.findById(id);
    }

    public Item findBySku(String sku) {
        return itemDAO.findBySku(sku);
    }

    public void save(Item item) {
        if (item.getId() > 0) {
            itemDAO.update(item);
        } else {
            itemDAO.insert(item);
        }
    }

    public void delete(int id) {
        itemDAO.delete(id);
    }

    public String generateNextSku() {
        String maxSku = itemDAO.findMaxSku();
        if (maxSku == null) return "SKU-001";
        return String.format("SKU-%03d", Integer.parseInt(maxSku.substring(4)) + 1);
    }

    public long countLowStock() {
        return findAll().stream().filter(i -> i.getQuantity() < 10).count();
    }

    public long countCategories() {
        return findAll().stream()
                .map(Item::getCategory)
                .filter(c -> c != null && !c.isBlank())
                .distinct().count();
    }

    public double calculateTotalValue() {
        return findAll().stream().mapToDouble(i -> i.getQuantity() * i.getPrice()).sum();
    }

    public boolean isSkuTaken(String sku) {
        return findBySku(sku) != null;
    }
}
