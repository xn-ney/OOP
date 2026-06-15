package inventory;

import inventory.controller.LoginController;
import inventory.design.ThemeManager;
import inventory.ui.IconFactory;
import javafx.application.Application;
import javafx.stage.Stage;

// ---------- app entry point ----------
public class App extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setMinWidth(1280);
        stage.setMinHeight(720);
        stage.getIcons().add(IconFactory.stageIcon());
        ThemeManager.getInstance().setTheme("light");
        new LoginController(stage).show();
    }
}
