package inventory;

// ---------- imports ----------
import inventory.design.ThemeManager;
import inventory.ui.LoginView;
import javafx.stage.Stage;

// ---------- handles login flow ----------
public class LoginController {
    private final Stage stage;
    private User currentUser;

    public LoginController(Stage stage) {
        this.stage = stage;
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
                User user = User.findByUsername(username);
                if (user != null && user.getPassword().equals(password)) {
                    view.clearError();
                    currentUser = user;
                    new MainController(stage, currentUser).show();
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
