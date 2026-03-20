package com.restaurant.view;

import com.restaurant.database.DatabaseManager;
import com.restaurant.model.Order;
import com.restaurant.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;

public class DeliveryView {
    private BorderPane root;
    private Stage primaryStage;
    private DatabaseManager db = DatabaseManager.getInstance();
    private VBox ordersContent;

    public DeliveryView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");
        root.setTop(buildTopBar());
        root.setCenter(buildContent());
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(15);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 20, 12, 20));

        Label logo = new Label("🚴 FoodExpress - Delivery Dashboard");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        logo.getStyleClass().add("logo-text");

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        String username = SessionManager.getInstance().getCurrentUser().getUsername();
        Label userLabel = new Label("👤 " + username + " (Delivery)");
        userLabel.getStyleClass().add("top-user-label");

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("btn-secondary-small");
        refreshBtn.setOnAction(e -> refreshOrders());

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("btn-danger-small");
        logoutBtn.setOnAction(e -> logout());

        topBar.getChildren().addAll(logo, spacer, userLabel, refreshBtn, logoutBtn);
        return topBar;
    }

    private ScrollPane buildContent() {
        VBox wrapper = new VBox(20);
        wrapper.getStyleClass().add("content-area");
        wrapper.setPadding(new Insets(25));

        Label title = new Label("📦 Orders Ready for Delivery");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.getStyleClass().add("section-title");

        ordersContent = new VBox(12);
        refreshOrders();

        wrapper.getChildren().addAll(title, ordersContent);
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private void refreshOrders() {
        ordersContent.getChildren().clear();
        List<Order> orders = db.getAllOrders();
        boolean any = false;

        for (Order order : orders) {
            if (order.getStatus().equals("CONFIRMED") || order.getStatus().equals("PREPARING")
                || order.getStatus().equals("OUT_FOR_DELIVERY")) {
                ordersContent.getChildren().add(buildDeliveryCard(order));
                any = true;
            }
        }

        if (!any) {
            Label noOrders = new Label("✅ No active deliveries at the moment.\nCheck back soon!");
            noOrders.getStyleClass().add("empty-cart-label");
            noOrders.setStyle("-fx-font-size: 15px;");
            ordersContent.getChildren().add(noOrders);
        }
    }

    private VBox buildDeliveryCard(Order order) {
        VBox card = new VBox(10);
        card.getStyleClass().add("order-card");
        card.setPadding(new Insets(16));

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label orderId = new Label("Order #" + order.getId());
        orderId.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label status = new Label(order.getStatusEmoji() + " " + order.getStatus());
        status.getStyleClass().add("status-tag-" + order.getStatus().toLowerCase());
        header.getChildren().addAll(orderId, spacer, status);

        // Details
        Label customer = new Label("👤 Customer: " + order.getCustomerName());
        customer.getStyleClass().add("card-desc");

        Label address = new Label("📍 Address: " + order.getCustomerAddress());
        address.getStyleClass().add("card-desc");
        address.setWrapText(true);

        Label amount = new Label("💰 Amount: Rs. " + String.format("%.2f", order.getTotalAmount())
            + "  |  Payment: " + order.getPaymentMethod() + " (" + order.getPaymentStatus() + ")");
        amount.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        amount.getStyleClass().add("price-label");

        // Items list
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            StringBuilder itemsList = new StringBuilder("🍴 Items: ");
            order.getItems().forEach(i -> itemsList.append(i.getMenuItemName()).append(" x").append(i.getQuantity()).append(", "));
            Label items = new Label(itemsList.toString().replaceAll(", $", ""));
            items.getStyleClass().add("card-desc");
            items.setWrapText(true);
            card.getChildren().addAll(header, customer, address, items, amount);
        } else {
            card.getChildren().addAll(header, customer, address, amount);
        }

        // Action buttons
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);

        if (order.getStatus().equals("CONFIRMED") || order.getStatus().equals("PREPARING")) {
            Button pickupBtn = new Button("🚴 Mark as Out for Delivery");
            pickupBtn.getStyleClass().add("btn-primary");
            pickupBtn.setOnAction(e -> {
                db.updateOrderStatus(order.getId(), "OUT_FOR_DELIVERY");
                refreshOrders();
            });
            actions.getChildren().add(pickupBtn);
        }

        if (order.getStatus().equals("OUT_FOR_DELIVERY")) {
            Button deliverBtn = new Button("✅ Mark as Delivered");
            deliverBtn.getStyleClass().add("btn-success");
            deliverBtn.setOnAction(e -> {
                db.updateOrderStatus(order.getId(), "DELIVERED");
                showDeliveredConfirmation(order);
                refreshOrders();
            });
            actions.getChildren().add(deliverBtn);
        }

        card.getChildren().add(actions);
        return card;
    }

    private void showDeliveredConfirmation(Order order) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Delivered! ✅");
        alert.setHeaderText("Order #" + order.getId() + " Delivered");
        alert.setContentText("Great job! Order delivered to " + order.getCustomerName() + "\nAddress: " + order.getCustomerAddress());
        alert.showAndWait();
    }

    private void logout() {
        SessionManager.getInstance().logout();
        LoginView loginView = new LoginView(primaryStage);
        Scene scene = new Scene(loginView.getRoot(), 900, 600);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("🍽️ FoodExpress - Login");
        primaryStage.setWidth(900);
        primaryStage.setHeight(600);
    }

    public BorderPane getRoot() { return root; }
}
