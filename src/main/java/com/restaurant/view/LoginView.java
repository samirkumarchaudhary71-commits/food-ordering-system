package com.restaurant.view;

import com.restaurant.database.DatabaseManager;
import com.restaurant.model.User;
import com.restaurant.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class LoginView {
    private VBox root;
    private Stage primaryStage;

    public LoginView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        buildUI();
    }

    private void buildUI() {
        root = new VBox(0);
        root.getStyleClass().add("login-root");

        // Left panel - branding
        VBox leftPanel = new VBox(20);
        leftPanel.getStyleClass().add("login-left");
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(380);

        Label brandEmoji = new Label("🍽️");
        brandEmoji.setFont(Font.font(80));

        Label brandTitle = new Label("FoodExpress");
        brandTitle.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        brandTitle.getStyleClass().add("brand-title");

        Label brandSub = new Label("Online Food Ordering System\nfor Small Restaurants");
        brandSub.getStyleClass().add("brand-subtitle");
        brandSub.setAlignment(Pos.CENTER);

        Label features = new Label("✅ Order 24/7\n✅ Track Your Delivery\n✅ Online & Cash Payment\n✅ Browse Full Menu");
        features.getStyleClass().add("brand-features");

        leftPanel.getChildren().addAll(brandEmoji, brandTitle, brandSub, features);

        // Right panel - login form
        VBox rightPanel = new VBox(16);
        rightPanel.getStyleClass().add("login-right");
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPrefWidth(520);
        rightPanel.setPadding(new Insets(50, 60, 50, 60));

        Label loginTitle = new Label("Welcome Back! 👋");
        loginTitle.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        loginTitle.getStyleClass().add("form-title");

        Label loginSub = new Label("Sign in to continue");
        loginSub.getStyleClass().add("form-subtitle");

        // Username
        Label userLabel = new Label("Username");
        userLabel.getStyleClass().add("field-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.getStyleClass().add("form-field");

        // Password
        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.getStyleClass().add("form-field");

        // Error label
        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        // Login button
        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), errorLabel));

        // Enter key support
        passwordField.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), errorLabel));

        // Divider
        HBox divider = new HBox(10);
        divider.setAlignment(Pos.CENTER);
        Separator sep1 = new Separator(); sep1.setPrefWidth(80);
        Separator sep2 = new Separator(); sep2.setPrefWidth(80);
        Label orLabel = new Label("or");
        orLabel.getStyleClass().add("or-label");
        divider.getChildren().addAll(sep1, orLabel, sep2);

        // Register button
        Button registerBtn = new Button("Create New Account");
        registerBtn.getStyleClass().add("btn-secondary");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setOnAction(e -> showRegisterView());

        // Demo hint
        Label demoHint = new Label("Demo: admin/admin123 (Owner)  |  samir/samir123 (Customer)");
        demoHint.getStyleClass().add("demo-hint");
        demoHint.setWrapText(true);
        demoHint.setAlignment(Pos.CENTER);

        rightPanel.getChildren().addAll(
            loginTitle, loginSub,
            userLabel, usernameField,
            passLabel, passwordField,
            errorLabel, loginBtn,
            divider, registerBtn,
            demoHint
        );

        HBox main = new HBox();
        main.setAlignment(Pos.CENTER);
        main.getChildren().addAll(leftPanel, rightPanel);
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        root.getChildren().add(main);
        VBox.setVgrow(main, Priority.ALWAYS);
    }

    private void handleLogin(String username, String password, Label errorLabel) {
        if (username.isBlank() || password.isBlank()) {
            errorLabel.setText("⚠️ Please enter username and password.");
            return;
        }

        User user = DatabaseManager.getInstance().authenticate(username.trim(), password.trim());
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            navigateToDashboard(user);
        } else {
            errorLabel.setText("❌ Invalid username or password.");
        }
    }

    private void navigateToDashboard(User user) {
        switch (user.getRole()) {
            case "OWNER" -> showView(new OwnerDashboardView(primaryStage).getRoot(), "Restaurant Owner Dashboard");
            case "CUSTOMER" -> showView(new CustomerDashboardView(primaryStage).getRoot(), "Order Food");
            case "DELIVERY" -> showView(new DeliveryView(primaryStage).getRoot(), "Delivery Dashboard");
        }
    }

    private void showView(javafx.scene.Parent root, String title) {
        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("🍽️ FoodExpress - " + title);
        primaryStage.setWidth(1100);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();
    }

    private void showRegisterView() {
        RegisterView registerView = new RegisterView(primaryStage);
        Scene scene = new Scene(registerView.getRoot(), 900, 650);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("🍽️ FoodExpress - Register");
    }

    public VBox getRoot() { return root; }
}
