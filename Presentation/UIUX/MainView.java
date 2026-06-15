package inventory.ui;

// ---------- imports ----------
import inventory.design.ThemeManager;
import inventory.model.Item;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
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

        addBtn = new Button("Add Item", IconFactory.icon("plus"));
        addBtn.getStyleClass().addAll("btn", "btn-add", "btn-sm");
        editBtn = new Button("Edit Item", IconFactory.icon("edit"));
        editBtn.getStyleClass().addAll("btn", "btn-edit", "btn-sm");
        deleteBtn = new Button("Delete", IconFactory.icon("delete"));
        deleteBtn.getStyleClass().addAll("btn", "btn-delete", "btn-sm");
        reportBtn = new Button("Report", IconFactory.icon("report"));
        reportBtn.getStyleClass().addAll("btn", "btn-ghost", "btn-sm");

        switchThemeBtn = new Button("Theme", IconFactory.icon("theme"));
        switchThemeBtn.getStyleClass().add("header-btn");
        logoutBtn = new Button("Logout", IconFactory.icon("logout"));
        logoutBtn.getStyleClass().add("header-btn");

        // --- stats cards ---
        totalItemsLabel = new Label("0");
        VBox totalCard = createStatCard(totalItemsLabel, "Total Items", "Tracked inventory", "TI", "stat-total");

        lowStockLabel = new Label("0");
        VBox lowCard = createStatCard(lowStockLabel, "Low Stock", "Needs attention", "LS", "stat-alert");

        categoriesLabel = new Label("0");
        VBox catCard = createStatCard(categoriesLabel, "Categories", "Active groups", "CA", "stat-category");

        totalValueLabel = new Label("$0.00");
        VBox valueCard = createStatCard(totalValueLabel, "Total Value", "Stock capital", "TV", "stat-value-card");

        HBox statsRow = new HBox(16, totalCard, lowCard, catCard, valueCard);
        statsRow.getStyleClass().add("stats-row");
        for (Node card : statsRow.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        // --- item table ---
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No items in inventory"));
        table.getStyleClass().add("inventory-table");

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

        table.getColumns().add(skuCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(descCol);
        table.getColumns().add(qtyCol);
        table.getColumns().add(priceCol);
        table.getColumns().add(catCol);
        table.setItems(items);
        table.getSortOrder().add(skuCol);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // --- workspace header and toolbar ---
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Region divider = new Region();
        divider.getStyleClass().add("toolbar-divider");

        HBox toolbar = new HBox(10);
        toolbar.getStyleClass().add("toolbar");
        toolbar.getChildren().addAll(welcomeLabel, spacer, addBtn, editBtn, deleteBtn, divider, reportBtn);

        Label sectionKicker = new Label("LIVE OVERVIEW");
        sectionKicker.getStyleClass().add("section-kicker");

        Label pageTitle = new Label("Inventory Control");
        pageTitle.getStyleClass().add("page-title");

        Label pageSubtitle = new Label("Monitor stock levels, item value, and category coverage from one workspace.");
        pageSubtitle.getStyleClass().add("page-subtitle");

        VBox titleBlock = new VBox(4, sectionKicker, pageTitle, pageSubtitle);
        titleBlock.getStyleClass().add("workspace-title-block");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        HBox topBar = new HBox(10, titleBlock, topSpacer, switchThemeBtn, logoutBtn);
        topBar.getStyleClass().add("workspace-header");

        Label tableTitle = new Label("Stock Ledger");
        tableTitle.getStyleClass().add("panel-title");

        Label tableHint = new Label("Select a row to edit or remove an item.");
        tableHint.getStyleClass().add("panel-hint");

        VBox tableHeading = new VBox(2, tableTitle, tableHint);
        tableHeading.getStyleClass().add("panel-heading");

        VBox tablePanel = new VBox(12, tableHeading, table);
        tablePanel.getStyleClass().add("table-panel");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setMargin(tablePanel, new Insets(0, 24, 18, 24));

        // --- status bar ---
        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        statusBar.getChildren().addAll(IconFactory.icon("inventory"), statusLabel);

        // --- main content (behind overlay) ---
        VBox mainContent = new VBox();
        mainContent.getStyleClass().add("main-content");
        mainContent.getChildren().addAll(topBar, statsRow, toolbar, tablePanel);
        VBox.setVgrow(tablePanel, Priority.ALWAYS);
        mainContent.getChildren().add(statusBar);

        // --- overlay backdrop ---
        backdrop = new Region();
        backdrop.getStyleClass().add("overlay-backdrop");
        backdrop.setVisible(false);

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

        Scene scene = new Scene(overlayLayer, 1280, 720);
        ThemeManager.getInstance().registerScene(scene);
        stage.setTitle("Inventory Management System");
        stage.setScene(scene);
    }

    private VBox createStatCard(Label valueLabel, String title, String caption, String badgeText, String variantClass) {
        Label badge = new Label(badgeText);
        badge.getStyleClass().add("stat-badge-text");
        StackPane badgeFrame = new StackPane(badge);
        badgeFrame.getStyleClass().add("stat-badge");

        Label titleLabel = new Label(title.toUpperCase());
        titleLabel.getStyleClass().add("stat-label");

        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);

        HBox titleRow = new HBox(8, titleLabel, titleSpacer, badgeFrame);
        titleRow.getStyleClass().add("stat-title-row");

        valueLabel.getStyleClass().add("stat-value");
        valueLabel.setMaxWidth(Double.MAX_VALUE);

        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-caption");

        Region accent = new Region();
        accent.getStyleClass().add("stat-accent");

        VBox card = new VBox(7, titleRow, valueLabel, captionLabel, accent);
        card.getStyleClass().addAll("stat-card", variantClass);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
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

    public void postInit() {
        backdrop.setOnMouseClicked(e -> hideOverlay());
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
