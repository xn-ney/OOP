package inventory.ui;

// ---------- imports ----------
import inventory.design.ThemeManager;
import inventory.model.Item;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// ---------- dashboard UI ----------
public class MainView {
    private final Stage stage;
    private final TableView<Item> table;
    private final ObservableList<Item> items;
    private final Button addBtn, editBtn, deleteBtn, reportBtn, switchThemeBtn, logoutBtn;
    private final Label statusLabel;
    private final Label welcomeLabel;
    private final Label totalValueLabel, totalItemsLabel, lowStockLabel, categoriesLabel;
    private final StackPane overlayLayer;
    private final Region backdrop;
    private final BorderPane overlayWrapper;
    private final VBox overlayPanel;

    public MainView(Stage stage) {
        this.stage = stage;
        this.table = new TableView<>();
        this.items = FXCollections.observableArrayList();
        this.statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        welcomeLabel = new Label();
        welcomeLabel.getStyleClass().add("welcome-label");

        addBtn = new Button("Add Item");
        addBtn.getStyleClass().addAll("btn", "btn-add", "btn-sm");
        editBtn = new Button("Edit Item");
        editBtn.getStyleClass().addAll("btn", "btn-edit", "btn-sm");
        deleteBtn = new Button("Delete Item");
        deleteBtn.getStyleClass().addAll("btn", "btn-delete", "btn-sm");
        reportBtn = new Button("Inventory Report");
        reportBtn.getStyleClass().addAll("btn", "btn-ghost", "btn-sm");

        switchThemeBtn = new Button("Switch theme");
        switchThemeBtn.getStyleClass().add("header-btn");
        logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("header-btn");

        // --- top brand bar ---
        Label appName = new Label("Inventory Manager");
        Label appVer = new Label("v1.0");
        appVer.getStyleClass().add("top-bar-brand-small");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox topBar = new HBox(8, appName, appVer, headerSpacer, switchThemeBtn, logoutBtn);
        topBar.getStyleClass().addAll("top-bar-brand", "top-bar");

        // --- stats cards ---
        totalItemsLabel = new Label("0");
        totalItemsLabel.getStyleClass().add("stat-value");
        Label totalItemsTitle = new Label("Total Items");
        totalItemsTitle.getStyleClass().add("stat-label");
        VBox totalCard = new VBox(2, totalItemsLabel, totalItemsTitle);
        totalCard.getStyleClass().add("stat-card");

        lowStockLabel = new Label("0");
        lowStockLabel.getStyleClass().add("stat-value");
        Label lowStockTitle = new Label("Low Stock");
        lowStockTitle.getStyleClass().add("stat-label");
        VBox lowCard = new VBox(2, lowStockLabel, lowStockTitle);
        lowCard.getStyleClass().add("stat-card");

        categoriesLabel = new Label("0");
        categoriesLabel.getStyleClass().add("stat-value");
        Label categoriesTitle = new Label("Categories");
        categoriesTitle.getStyleClass().add("stat-label");
        VBox catCard = new VBox(2, categoriesLabel, categoriesTitle);
        catCard.getStyleClass().add("stat-card");

        totalValueLabel = new Label("$0.00");
        totalValueLabel.getStyleClass().add("stat-value");
        Label totalValueTitle = new Label("Total Value");
        totalValueTitle.getStyleClass().add("stat-label");
        VBox valueCard = new VBox(2, totalValueLabel, totalValueTitle);
        valueCard.getStyleClass().add("stat-card");

        HBox statsRow = new HBox(16, totalCard, lowCard, catCard, valueCard);
        statsRow.getStyleClass().add("stats-row");

        // --- item table ---
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No items in inventory"));

        TableColumn<Item, String> skuCol = new TableColumn<>("SKU");
        skuCol.setPrefWidth(100);
        skuCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSku()));

        TableColumn<Item, String> nameCol = new TableColumn<>("Name");
        nameCol.setPrefWidth(200);
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Item, String> descCol = new TableColumn<>("Description");
        descCol.setPrefWidth(200);
        descCol.setCellValueFactory(d -> {
            String desc = d.getValue().getDescription();
            return new SimpleStringProperty(desc == null || desc.isBlank() ? "N/A" : desc);
        });

        TableColumn<Item, Number> qtyCol = new TableColumn<>("Qty");
        qtyCol.setPrefWidth(60);
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));

        TableColumn<Item, Number> priceCol = new TableColumn<>("Price");
        priceCol.setPrefWidth(80);
        priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrice()));

        TableColumn<Item, String> catCol = new TableColumn<>("Category");
        catCol.setPrefWidth(100);
        catCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory()));

        table.getColumns().addAll(skuCol, nameCol, descCol, qtyCol, priceCol, catCol);
        table.setItems(items);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // --- toolbar ---
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Region divider = new Region();
        divider.getStyleClass().add("toolbar-divider");

        HBox toolbar = new HBox(10);
        toolbar.getStyleClass().add("toolbar");
        toolbar.getChildren().addAll(welcomeLabel, spacer, addBtn, editBtn, deleteBtn, divider, reportBtn);

        // --- status bar ---
        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        statusBar.getChildren().add(statusLabel);

        // --- main content (behind overlay) ---
        VBox mainContent = new VBox();
        mainContent.getChildren().addAll(topBar, statsRow, toolbar, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        mainContent.getChildren().add(statusBar);

        // --- overlay backdrop ---
        backdrop = new Region();
        backdrop.getStyleClass().add("overlay-backdrop");
        backdrop.setVisible(false);
        backdrop.setOnMouseClicked(e -> hideOverlay());

        // --- overlay panel (right slide-in) ---
        overlayPanel = new VBox();
        overlayPanel.getStyleClass().add("overlay-panel");
        overlayPanel.setVisible(false);

        overlayWrapper = new BorderPane();
        overlayWrapper.setRight(overlayPanel);
        overlayWrapper.setPickOnBounds(false);
        overlayWrapper.setVisible(false);

        // --- stack pane root with layers ---
        overlayLayer = new StackPane();
        overlayLayer.getStyleClass().add("root");
        overlayLayer.getChildren().addAll(mainContent, backdrop, overlayWrapper);

        Scene scene = new Scene(overlayLayer, 1100, 720);
        ThemeManager.getInstance().registerScene(scene);
        stage.setTitle("Inventory Management System");
        stage.setScene(scene);
    }

    // ---------- overlay control ----------
    public void showOverlay(Node content) {
        overlayPanel.getChildren().setAll(content);
        backdrop.setVisible(true);
        overlayPanel.setVisible(true);
        overlayWrapper.setVisible(true);
    }

    public void hideOverlay() {
        overlayPanel.getChildren().clear();
        backdrop.setVisible(false);
        overlayPanel.setVisible(false);
        overlayWrapper.setVisible(false);
    }

    // ---------- setters ----------
    public void setWelcomeText(String text) {
        welcomeLabel.setText(text);
    }

    public void setStats(int totalItems, int lowStock, int categories, double totalValue) {
        totalItemsLabel.setText(String.valueOf(totalItems));
        lowStockLabel.setText(String.valueOf(lowStock));
        categoriesLabel.setText(String.valueOf(categories));
        totalValueLabel.setText(String.format("$%.2f", totalValue));
    }

    public void show() { stage.show(); }

    public void setItems(java.util.List<Item> items) {
        this.items.setAll(items);
    }

    public void setStatusText(String text) {
        statusLabel.setText(text);
    }

    // ---------- accessors ----------
    public TableView<Item> getTable() { return table; }
    public ObservableList<Item> getItemsList() { return items; }
    public Button getAddBtn() { return addBtn; }
    public Button getEditBtn() { return editBtn; }
    public Button getDeleteBtn() { return deleteBtn; }
    public Button getReportBtn() { return reportBtn; }
    public Button getSwitchThemeBtn() { return switchThemeBtn; }
    public Button getLogoutBtn() { return logoutBtn; }
}
