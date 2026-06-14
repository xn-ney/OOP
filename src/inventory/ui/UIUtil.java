package inventory.ui;

// ---------- imports ----------
import inventory.design.ThemeManager;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

// ---------- reusable alert dialogs ----------
public class UIUtil {

    public static void showWarning(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        styleAlert(a);
        a.showAndWait();
    }

    public static void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        styleAlert(a);
        a.showAndWait();
    }

    public static void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        styleAlert(a);
        a.showAndWait();
    }

    private static void styleAlert(Alert alert) {
        alert.getDialogPane().getStyleClass().add("app-dialog");
        alert.getDialogPane().getStylesheets().add(
                ThemeManager.class.getResource("base.css").toExternalForm()
        );
        alert.getDialogPane().getStylesheets().add(
                ThemeManager.class.getResource(ThemeManager.getInstance().getCurrentTheme() + ".css").toExternalForm()
        );
    }
}
