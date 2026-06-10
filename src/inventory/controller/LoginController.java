package inventory.controller;

// ---------- imports ----------
import inventory.service.AuthService;
import inventory.ui.LoginView;
import javafx.stage.Stage;

// ---------- handles login flow ----------
public class LoginController {
    private final Stage stage;
    private final AuthService authService;

    public LoginController(Stage stage, AuthService authService) {
        this.stage = stage;
        this.authService = authService;
    }

    // ---------- show login screen ----------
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
                if (authService.login(username, password)) {
                    view.clearError();
                    new MainController(stage, authService).show();
                } else {
                    view.showError("Invalid username or password");
                    view.getPassField().clear();
                }
            } catch (Exception e) {
                view.showError("Login error: " + e.getMessage());
                e.printStackTrace();
            }
        };

        view.getLoginBtn().setOnAction(e -> performLogin.run());
        view.getPassField().setOnAction(e -> performLogin.run());
        view.getUserField().setOnAction(e -> view.getPassField().requestFocus());

        view.show();
    }
}
