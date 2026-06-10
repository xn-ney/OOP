package inventory;

// ---------- imports ----------
import inventory.controller.LoginController;
import inventory.design.ThemeManager;
import inventory.service.AuthService;
import javafx.application.Application;
import javafx.stage.Stage;

// ---------- app entry point ----------
public class App extends Application {

    private final AuthService authService = new AuthService();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        ThemeManager.getInstance().setTheme("light");
        new LoginController(stage, authService).show();
    }
}
