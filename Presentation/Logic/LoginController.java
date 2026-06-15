package inventory.controller;

import inventory.design.ThemeManager;
import inventory.model.User;
import inventory.model.AuthService;
import inventory.ui.LoginView;
import javafx.stage.Stage;

public class LoginController {
    private final Stage stage;
    private final AuthService authService;

    public LoginController(Stage stage) {
        this.stage = stage;
        this.authService = new AuthService();
    }

    public void show() {
        LoginView view = new LoginView(stage);

        Runnable performLogin = () -> {
            String username = view.getUserField().getText().trim();
            String password = view.getPassField().getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                view.showError("Please enter both username and password");
                return;
            }
            try {
                User user = authService.authenticate(username, password);
                if (user != null) {
                    view.clearError();
                    new MainController(stage, user).show();
                } else {
                    view.showError("Invalid username or password");
                    view.getPassField().clear();
                }
            } catch (Exception e) {
                view.showError("Login error: " + e.getMessage());
                e.printStackTrace();
            }
        };

        view.getSwitchThemeBtn().setOnAction(e -> ThemeManager.getInstance().toggle());
        view.getLoginBtn().setOnAction(e -> performLogin.run());
        view.getPassField().setOnAction(e -> performLogin.run());
        view.getUserField().setOnAction(e -> view.getPassField().requestFocus());

        view.show();
    }
}
