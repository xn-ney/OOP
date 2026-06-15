package inventory.controller;

import inventory.design.ThemeManager;
import inventory.model.Item;
import inventory.model.Role;
import inventory.model.User;
import inventory.model.ItemService;
import inventory.ui.MainView;
import inventory.ui.UIUtil;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class MainController {
    private final Stage stage;
    private final User currentUser;
    private final ItemService itemService;
    private MainView view;

    public MainController(Stage stage, User currentUser) {
        this.stage = stage;
        this.currentUser = currentUser;
        this.itemService = new ItemService();
    }

    public void show() {
        view = new MainView(stage);
        view.postInit();
        view.setWelcomeText("Welcome, " + currentUser.getUsername()
                + " (" + currentUser.getRole() + ")");

        if (currentUser.getRole() != Role.ADMIN) {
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

    private void refreshItems() {
        try {
            java.util.List<Item> items = itemService.findAll();
            view.setItems(items);
            long lowStock = itemService.countLowStock();
            long categories = itemService.countCategories();
            double totalValue = itemService.calculateTotalValue();
            view.setStats(items.size(), (int) lowStock, (int) categories, totalValue);
            view.setStatusText(items.size() + " item(s) loaded");
        } catch (Exception e) {
            view.setStatusText("Failed to load items: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleAdd() {
        try {
            ItemFormController form = new ItemFormController(null, this::refreshItems);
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
            ItemFormController form = new ItemFormController(selected, this::refreshItems);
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
                itemService.delete(selected.getId());
                refreshItems();
            }
        } catch (Exception e) {
            UIUtil.showWarning("Operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleReport() {
        try {
            new ReportController(currentUser).show(view::showOverlay, view::hideOverlay);
        } catch (Exception e) {
            UIUtil.showWarning("Report failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleLogout() {
        try {
            new LoginController(stage).show();
        } catch (Exception e) {
            UIUtil.showWarning("Logout failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
