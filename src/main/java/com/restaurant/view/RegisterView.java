package com.restaurant.view;

import com.restaurant.database.DatabaseManager;
import com.restaurant.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class RegisterView {
    private VBox root;
    private Stage primaryStage;

    public RegisterView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        buildUI();
    }

    private void buildUI() {
        root = new VBox(0);
        root.getStyleClass().add("login-root");

        HBox main = new HBox();
        main.setAlignment(Pos.CENTER);
        VBox.setVgrow(main, Priority.ALWAYS);

        // Left brand panel
        VBox leftPanel = new VBox(20);
        leftPanel.getStyleClass().add("login-left");
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(350);
        Label emoji = new Label("🍽️");
        emoji.setFont(Font.font(70));
        Label title = new Label("FoodExpress");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.getStyleClass().add("brand-title");
        Label sub = new Label("Join thousands of food lovers\nordering delicious meals daily!");
        sub.getStyleClass().add("brand-subtitle");
        sub.setAlignment(Pos.CENTER);
        leftPanel.getChildren().addAll(emoji, title, sub);

        // Right form panel
        VBox rightPanel = new VBox(12);
        rightPanel.getStyleClass().add("login-right");
        rightPanel.setAlignment(Pos.CENTER_LEFT);
        rightPanel.setPrefWidth(550);
        rightPanel.setPadding(new Insets(40, 60, 40, 60));

        Label regTitle = new Label("Create Account");
        regTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        regTitle.getStyleClass().add("form-title");

        Label regSub = new Label("Fill in the details below to get started");
        regSub.getStyleClass().add("form-subtitle");

        // Form fields
        TextField usernameField = createField("Username *", "Choose a username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create a password");
        passwordField.getStyleClass().add("form-field");

        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirm your password");
        confirmPassField.getStyleClass().add("form-field");

        TextField emailField = createField("Email", "your@email.com");
        TextField phoneField = createField("Phone", "98XXXXXXXX");
        TextField addressField = createField("Address", "Your delivery address");

        // Role
        Label roleLabel = new Label("Account Type");
        roleLabel.getStyleClass().add("field-label");
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("CUSTOMER", "DELIVERY");
        roleCombo.setValue("CUSTOMER");
        roleCombo.getStyleClass().add("form-field");
        roleCombo.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        Button registerBtn = new Button("Create Account");
        registerBtn.getStyleClass().add("btn-primary");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setOnAction(e -> handleRegister(
            usernameField.getText(), passwordField.getText(), confirmPassField.getText(),
            emailField.getText(), phoneField.getText(), addressField.getText(),
            roleCombo.getValue(), errorLabel
        ));

        Button backBtn = new Button("← Back to Login");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setOnAction(e -> goToLogin());

        rightPanel.getChildren().addAll(
            regTitle, regSub,
            new Label("Username *") {{ getStyleClass().add("field-label"); }},
            usernameField,
            new Label("Password *") {{ getStyleClass().add("field-label"); }},
            passwordField,
            new Label("Confirm Password *") {{ getStyleClass().add("field-label"); }},
            confirmPassField,
            new Label("Email") {{ getStyleClass().add("field-label"); }},
            emailField,
            new Label("Phone") {{ getStyleClass().add("field-label"); }},
            phoneField,
            new Label("Address") {{ getStyleClass().add("field-label"); }},
            addressField,
            roleLabel, roleCombo,
            errorLabel, registerBtn, backBtn
        );

        main.getChildren().addAll(leftPanel, rightPanel);
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        root.getChildren().add(main);
    }

    private TextField createField(String label, String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-field");
        return tf;
    }

    private void handleRegister(String username, String password, String confirmPass,
                                 String email, String phone, String address,
                                 String role, Label errorLabel) {
        if (username.isBlank() || password.isBlank()) {
            errorLabel.setText("⚠️ Username and password are required.");
            return;
        }
        if (!password.equals(confirmPass)) {
            errorLabel.setText("⚠️ Passwords do not match.");
            return;
        }
        if (password.length() < 4) {
            errorLabel.setText("⚠️ Password must be at least 4 characters.");
            return;
        }
        if (DatabaseManager.getInstance().usernameExists(username.trim())) {
            errorLabel.setText("⚠️ Username already taken. Choose another.");
            return;
        }

        User user = new User(username.trim(), password, email.trim(), phone.trim(), address.trim(), role);
        if (DatabaseManager.getInstance().registerUser(user)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Account Created!");
            alert.setContentText("Your account has been created successfully. Please login.");
            alert.showAndWait();
            goToLogin();
        } else {
            errorLabel.setText("❌ Registration failed. Please try again.");
        }
    }

    private void goToLogin() {
        LoginView loginView = new LoginView(primaryStage);
        Scene scene = new Scene(loginView.getRoot(), 900, 600);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("🍽️ FoodExpress - Login");
    }

    public VBox getRoot() { return root; }
}
