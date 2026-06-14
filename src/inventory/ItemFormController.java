package inventory;

// ---------- imports ----------
import inventory.ui.ItemFormView;
import javafx.scene.Node;
import java.util.function.Consumer;

// ---------- handles add/edit form logic ----------
public class ItemFormController {
    private final Item existing;
    private final Runnable onSaved;

    public ItemFormController(Item existing, Runnable onSaved) {
        this.existing = existing;
        this.onSaved = onSaved;
    }

    // ---------- show form overlay ----------
    public void show(Consumer<Node> showOverlay, Runnable hideOverlay) {
        ItemFormView view = new ItemFormView(existing, hideOverlay,
                existing == null ? (sku -> Item.findBySku(sku) != null) : null);
        view.setOnSaveHandler(item -> {
            if (existing != null) item.setId(existing.getId());
            if (existing == null) {
                Item.insert(item);
            } else {
                Item.update(item);
            }
            onSaved.run();
            hideOverlay.run();
        });
        if (existing == null) {
            String maxSku = Item.findMaxSku();
            view.setInitialSku(maxSku == null ? "SKU-001"
                    : String.format("SKU-%03d", Integer.parseInt(maxSku.substring(4)) + 1));
        }
        showOverlay.accept(view.getContent());
    }
}
