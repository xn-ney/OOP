package inventory.ui;

// ---------- imports ----------
import inventory.design.ThemeManager;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// ---------- login screen UI ----------
public class LoginView {
    private final Stage stage;
    private final TextField userField;
    private final PasswordField passField;
    private final Button loginBtn;
    private final Button switchThemeBtn;
    private final Label errorLabel;

    public LoginView(Stage stage) {
        this.stage = stage;

        // --- header bar ---
        Label headerTitle = new Label("Inventory Manager");
        headerTitle.getStyleClass().add("page-title");

        switchThemeBtn = new Button("Theme", IconFactory.icon("theme"));
        switchThemeBtn.getStyleClass().add("header-btn");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(10, headerTitle, headerSpacer, switchThemeBtn);
        header.getStyleClass().add("workspace-header");

        // --- left brand panel ---
        StackPane iconArea = new StackPane(IconFactory.icon("inventory"));
        iconArea.getStyleClass().add("login-brand-icon");

        Label brandTitle = new Label("Inventory Manager");
        brandTitle.getStyleClass().add("login-brand-title");

        Label brandSub = new Label("A focused stock-control workspace for tracking inventory, value, reports, and roles.");
        brandSub.getStyleClass().add("login-brand-subtitle");

        VBox features = new VBox(10);
        features.getStyleClass().add("login-brand-features");
        String[][] featureRows = {
                {"box", "Live stock ledger"},
                {"shield", "Role-aware access"},
                {"report", "Printable reports"}
        };
        for (String[] rowData : featureRows) {
            Label ft = new Label(rowData[1]);
            HBox row = new HBox(10, IconFactory.icon(rowData[0]), ft);
            row.getStyleClass().add("login-brand-feature");
            features.getChildren().add(row);
        }

        VBox brandPanel = new VBox(16, iconArea, brandTitle, brandSub, features);
        brandPanel.getStyleClass().add("login-brand");
        brandPanel.setMinWidth(320);

        // --- right form panel ---
        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(460);
        card.setAlignment(Pos.CENTER);

        Region accentLine = new Region();
        accentLine.getStyleClass().add("card-accent");

        Label title = new Label("Welcome back");
        title.getStyleClass().add("card-header");

        Label subtitle = new Label("Sign in to continue managing inventory.");
        subtitle.getStyleClass().add("card-subtitle");

        Label hint = new Label("Demo: admin/admin123 or staff/staff123");
        hint.getStyleClass().add("card-hint");

        GridPane form = new GridPane();
        form.getStyleClass().add("form-grid");
        form.setAlignment(Pos.CENTER);
        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setHgrow(Priority.NEVER);
        labelCol.setMinWidth(70);
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        Label userLabel = new Label("Username");
        userField = new TextField();
        userField.setPromptText("Enter username");
        userField.setPrefWidth(260);

        Label passLabel = new Label("Password");
        passField = new PasswordField();
        passField.setPromptText("Enter password");
        passField.setPrefWidth(260);

        loginBtn = new Button("Sign In", IconFactory.icon("logout"));
        loginBtn.getStyleClass().addAll("btn", "btn-primary");
        loginBtn.setPrefWidth(260);
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        errorLabel = new Label();
        errorLabel.getStyleClass().addAll("error-label", "error-box");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(260);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        form.add(userLabel, 0, 0);
        form.add(userField, 1, 0);
        form.add(passLabel, 0, 1);
        form.add(passField, 1, 1);
        form.add(loginBtn, 1, 2);
        form.add(errorLabel, 1, 3);

        card.getChildren().addAll(accentLine, title, subtitle, hint, form);

        StackPane formPanel = new StackPane(card);
        formPanel.getStyleClass().add("login-form-panel");
        formPanel.setAlignment(Pos.CENTER);

        // --- root split layout ---
        HBox split = new HBox(brandPanel, formPanel);
        HBox.setHgrow(formPanel, Priority.ALWAYS);
        split.getStyleClass().addAll("root", "login-root");
        VBox.setVgrow(split, Priority.ALWAYS);

        VBox root = new VBox(header, split);

        Scene scene = new Scene(root, 1280, 720);
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            brandPanel.setPrefWidth(newVal.doubleValue() * 0.42);
        });
        brandPanel.setPrefWidth(scene.getWidth() * 0.42);
        ThemeManager.getInstance().registerScene(scene);
        stage.setTitle("Inventory Management System - Login");
        stage.setScene(scene);
    }

    public void show() { stage.show(); }

    // ---------- accessors ----------
    public TextField getUserField() { return userField; }
    public PasswordField getPassField() { return passField; }
    public Button getLoginBtn() { return loginBtn; }
    public Button getSwitchThemeBtn() { return switchThemeBtn; }
    public void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
