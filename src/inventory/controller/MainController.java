package inventory.controller;

// ---------- imports ----------
import inventory.design.ThemeManager;
import inventory.model.Item;
import inventory.service.AuthService;
import inventory.service.InventoryService;
import inventory.ui.MainView;
import inventory.ui.UIUtil;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

// ---------- handles dashboard logic ----------
public class MainController {
    private final Stage stage;
    private final AuthService authService;
    private final InventoryService inventoryService;
    private MainView view;

    public MainController(Stage stage, AuthService authService) {
        this.stage = stage;
        this.authService = authService;
        this.inventoryService = new InventoryService();
    }

    // ---------- show dashboard ----------
    public void show() {
        view = new MainView(stage);
        view.setWelcomeText("Welcome, " + authService.getCurrentUsername()
                + " (" + authService.getCurrentRole() + ")");

        if (!authService.isAdmin()) {
            view.getAddBtn().setVisible(false);
            view.getEditBtn().setVisible(false);
            view.getDeleteBtn().setVisible(false);
        }

        view.getAddBtn().setOnAction(e -> handleAdd());
        view.getEditBtn().setOnAction(e -> handleEdit());
        view.getDeleteBtn().setOnAction(e -> handleDelete());
        view.getReportBtn().setOnAction(e -> handleReport());

        view.getLogoutBtn().setOnAction(e -> handleLogout());
        view.getSwitchThemeBtn().setOnAction(e -> ThemeManager.getInstance().toggle());

        refreshItems();
        view.show();
    }

    // ---------- refresh table and stats ----------
    private void refreshItems() {
        try {
            java.util.List<Item> items = inventoryService.getAllItems();
            view.setItems(items);
            long lowStock = items.stream().filter(i -> i.getQuantity() < 10).count();
            long categories = items.stream().map(Item::getCategory).filter(c -> c != null && !c.isBlank()).distinct().count();
            double totalValue = items.stream().mapToDouble(i -> i.getQuantity() * i.getPrice()).sum();
            view.setStats(items.size(), (int) lowStock, (int) categories, totalValue);
            view.setStatusText(items.size() + " item(s) loaded");
        } catch (Exception e) {
            view.setStatusText("Failed to load items: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ---------- CRUD handlers ----------
    private void handleAdd() {
        try {
            ItemFormController form = new ItemFormController(null, inventoryService, this::refreshItems);
            form.show(view::showOverlay, view::hideOverlay);
        } catch (Exception e) {
            UIUtil.showWarning("Operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleEdit() {
        try {
            Item selected = view.getTable().getSelectionModel().getSelectedItem();
            if (selected == null) {
                UIUtil.showWarning("Please select an item to edit");
                return;
            }
            ItemFormController form = new ItemFormController(selected, inventoryService, this::refreshItems);
            form.show(view::showOverlay, view::hideOverlay);
        } catch (Exception e) {
            UIUtil.showWarning("Operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleDelete() {
        try {
            Item selected = view.getTable().getSelectionModel().getSelectedItem();
            if (selected == null) {
                UIUtil.showWarning("Please select an item to delete");
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + selected.getName() + "\"?", ButtonType.YES, ButtonType.NO);
            if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                inventoryService.deleteItem(selected.getId());
                refreshItems();
            }
        } catch (Exception e) {
            UIUtil.showWarning("Operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ---------- report and logout ----------
    private void handleReport() {
        try {
            new ReportController(inventoryService, authService).show(view::showOverlay, view::hideOverlay);
        } catch (Exception e) {
            UIUtil.showWarning("Report failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleLogout() {
        try {
            authService.logout();
            new LoginController(stage, authService).show();
        } catch (Exception e) {
            UIUtil.showWarning("Logout failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
