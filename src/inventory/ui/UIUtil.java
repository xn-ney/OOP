package inventory.ui;

// ---------- imports ----------
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

// ---------- reusable alert dialogs ----------
public class UIUtil {

    public static void showWarning(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.showAndWait();
    }

    public static void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.showAndWait();
    }

    public static void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }
}
