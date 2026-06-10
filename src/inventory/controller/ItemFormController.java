package inventory.controller;

// ---------- imports ----------
import inventory.model.Item;
import inventory.service.InventoryService;
import inventory.ui.ItemFormView;
import javafx.scene.Node;
import java.util.function.Consumer;

// ---------- handles add/edit form logic ----------
public class ItemFormController {
    private final Item existing;
    private final InventoryService inventoryService;
    private final Runnable onSaved;

    public ItemFormController(Item existing, InventoryService inventoryService, Runnable onSaved) {
        this.existing = existing;
        this.inventoryService = inventoryService;
        this.onSaved = onSaved;
    }

    // ---------- show form overlay ----------
    public void show(Consumer<Node> showOverlay, Runnable hideOverlay) {
        ItemFormView view = new ItemFormView(existing, item -> {
            if (existing != null) item.setId(existing.getId());
            if (existing == null) {
                inventoryService.addItem(item);
            } else {
                inventoryService.updateItem(item);
            }
            onSaved.run();
            hideOverlay.run();
        }, hideOverlay, existing == null ? inventoryService::isSkuTaken : null);
        if (existing == null) {
            view.setInitialSku(inventoryService.generateNextSku());
        }
        showOverlay.accept(view.getContent());
    }
}
