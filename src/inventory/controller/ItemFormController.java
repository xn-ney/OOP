package inventory.controller;

import inventory.model.Item;
import inventory.model.ItemService;
import inventory.ui.ItemFormView;
import javafx.scene.Node;
import java.util.function.Consumer;

public class ItemFormController {
    private final Item existing;
    private final Runnable onSaved;
    private final ItemService itemService;

    public ItemFormController(Item existing, Runnable onSaved) {
        this.existing = existing;
        this.onSaved = onSaved;
        this.itemService = new ItemService();
    }

    public void show(Consumer<Node> showOverlay, Runnable hideOverlay) {
        ItemFormView view = new ItemFormView(existing, hideOverlay,
                existing == null ? (sku -> itemService.isSkuTaken(sku)) : null);
        view.setOnSaveHandler(item -> {
            if (existing != null) item.setId(existing.getId());
            itemService.save(item);
            onSaved.run();
            hideOverlay.run();
        });
        if (existing == null) {
            view.setInitialSku(itemService.generateNextSku());
        }
        showOverlay.accept(view.getContent());
    }
}
