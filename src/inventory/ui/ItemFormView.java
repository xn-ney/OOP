package inventory.ui;

// ---------- imports ----------
import inventory.model.Item;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

// ---------- add/edit form UI ----------
public class ItemFormView {
    private final TextField skuField, nameField, descField, qtyField, priceField, catField;
    private final Label errorLabel;
    private final VBox content;
    private final Predicate<String> isSkuTaken;
    private final Button saveBtn;

    public ItemFormView(Item existing, Runnable onClose, Predicate<String> isSkuTaken) {
        Label title = new Label(existing == null ? "Add New Item" : "Edit Item");
        title.getStyleClass().add("overlay-title");

        Label subtitle = new Label(existing == null
                ? "Create a new SKU entry in the stock ledger."
                : "Update item details while preserving the SKU record.");
        subtitle.getStyleClass().add("overlay-subtitle");

        VBox titleBlock = new VBox(3, title, subtitle);
        titleBlock.getStyleClass().add("overlay-title-block");

        Button closeBtn = new Button("", IconFactory.icon("close"));
        closeBtn.getStyleClass().add("overlay-close-btn");
        closeBtn.setOnAction(e -> onClose.run());

        HBox header = new HBox(10);
        header.getStyleClass().add("overlay-header");
        HBox.setHgrow(titleBlock, Priority.ALWAYS);
        header.getChildren().addAll(IconFactory.badge(existing == null ? "plus" : "edit"), titleBlock, closeBtn);

        // --- form grid ---
        GridPane grid = new GridPane();
        grid.getStyleClass().add("form-grid");

        Label skuLabel = new Label("SKU");
        skuField = new TextField();
        skuField.setPromptText("e.g. SKU-001");

        Label nameLabel = new Label("Name");
        nameField = new TextField();
        nameField.setPromptText("Item name");

        Label descLabel = new Label("Description");
        descField = new TextField();
        descField.setPromptText("Brief description");

        Label qtyLabel = new Label("Quantity");
        qtyField = new TextField("0");
        qtyField.setPromptText("0");

        Label priceLabel = new Label("Price");
        priceField = new TextField("0.0");
        priceField.setPromptText("0.00");

        Label catLabel = new Label("Category");
        catField = new TextField();
        catField.setPromptText("e.g. Electronics");

        this.isSkuTaken = isSkuTaken;

        if (existing != null) {
            skuField.setText(existing.getSku());
            skuField.setDisable(true);
            nameField.setText(existing.getName());
            descField.setText(existing.getDescription());
            qtyField.setText(String.valueOf(existing.getQuantity()));
            priceField.setText(String.valueOf(existing.getPrice()));
            catField.setText(existing.getCategory());
        }

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setMinWidth(94);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col0, col1);

        grid.add(skuLabel, 0, 0);
        grid.add(skuField, 1, 0);
        grid.add(nameLabel, 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(descLabel, 0, 2);
        grid.add(descField, 1, 2);
        grid.add(qtyLabel, 0, 3);
        grid.add(qtyField, 1, 3);
        grid.add(priceLabel, 0, 4);
        grid.add(priceField, 1, 4);
        grid.add(catLabel, 0, 5);
        grid.add(catField, 1, 5);

        saveBtn = new Button("Save", IconFactory.icon("save"));
        saveBtn.getStyleClass().addAll("btn", "btn-primary");
        Button cancelBtn = new Button("Cancel", IconFactory.icon("close"));
        cancelBtn.getStyleClass().addAll("btn", "btn-ghost");
        errorLabel = new Label();
        errorLabel.getStyleClass().add("error-box");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        grid.add(errorLabel, 0, 6, 2, 1);

        cancelBtn.setOnAction(e -> onClose.run());

        VBox body = new VBox();
        body.getStyleClass().add("overlay-body");
        body.getChildren().add(grid);

        HBox footer = new HBox();
        footer.getStyleClass().add("overlay-footer");
        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        footer.getChildren().addAll(footerSpacer, cancelBtn, saveBtn);

        content = new VBox();
        content.getChildren().addAll(header, body, footer);
    }

    public VBox getContent() { return content; }
    public void setInitialSku(String sku) {
        if (skuField.getText().isEmpty()) {
            skuField.setText(sku);
        }
    }

    public void setOnSaveHandler(Consumer<Item> onSave) {
        saveBtn.setOnAction(e -> {
            if (handleSave()) {
                if (onSave != null) onSave.accept(getFormData());
            }
        });
    }

    // ---------- helpers ----------
    public Item getFormData() {
        Item item = new Item();
        item.setSku(skuField.getText().trim());
        item.setName(nameField.getText().trim());
        item.setDescription(descField.getText().trim());
        item.setQuantity(Integer.parseInt(qtyField.getText().trim()));
        item.setPrice(Double.parseDouble(priceField.getText().trim()));
        item.setCategory(catField.getText().trim());
        return item;
    }

    private boolean handleSave() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        if (skuField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
            showError("SKU and Name are required");
            return false;
        }
        if (catField.getText().trim().isEmpty()) {
            showError("Category is required");
            return false;
        }
        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            if (qty < 0) {
                showError("Quantity cannot be negative");
                return false;
            }
            if (price < 0) {
                showError("Price cannot be negative");
                return false;
            }
        } catch (NumberFormatException ex) {
            showError("Quantity and Price must be valid numbers");
            return false;
        }
        if (!skuField.getText().trim().matches("SKU-\\d{3}")) {
            showError("SKU must be in format SKU-000 (3 digits)");
            return false;
        }
        if (isSkuTaken != null && isSkuTaken.test(skuField.getText().trim())) {
            showError("SKU already exists");
            return false;
        }
        return true;
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
