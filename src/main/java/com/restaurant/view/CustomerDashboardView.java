package com.restaurant.view;

import com.restaurant.database.DatabaseManager;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.User;
import com.restaurant.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.*;

public class CustomerDashboardView {
    private BorderPane root;
    private Stage primaryStage;
    private List<OrderItem> cart = new ArrayList<>();
    private VBox cartItemsBox;
    private Label cartTotalLabel;
    private Label cartCountLabel;
    private FlowPane menuGrid;
    private String selectedCategory = "All";
    private DatabaseManager db = DatabaseManager.getInstance();
    private User currentUser = SessionManager.getInstance().getCurrentUser();

    public CustomerDashboardView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");

        root.setTop(buildTopBar());
        root.setLeft(buildSidebar());
        root.setCenter(buildCenterContent());
        root.setRight(buildCartPanel());
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(15);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 20, 12, 20));

        Label logo = new Label("🍽️ FoodExpress");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logo.getStyleClass().add("logo-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label greeting = new Label("👤 " + currentUser.getUsername());
        greeting.getStyleClass().add("top-user-label");

        cartCountLabel = new Label("🛒 0");
        cartCountLabel.getStyleClass().add("cart-badge");

        Button myOrdersBtn = new Button("📋 My Orders");
        myOrdersBtn.getStyleClass().add("btn-top");
        myOrdersBtn.setOnAction(e -> showMyOrders());

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("btn-danger-small");
        logoutBtn.setOnAction(e -> logout());

        topBar.getChildren().addAll(logo, spacer, greeting, cartCountLabel, myOrdersBtn, logoutBtn);
        return topBar;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setPrefWidth(160);

        Label catLabel = new Label("CATEGORIES");
        catLabel.getStyleClass().add("sidebar-section-label");

        sidebar.getChildren().add(catLabel);

        List<String> categories = db.getAllCategories();
        for (String cat : categories) {
            Button catBtn = new Button(getCategoryEmoji(cat) + " " + cat);
            catBtn.getStyleClass().add("sidebar-btn");
            catBtn.setMaxWidth(Double.MAX_VALUE);
            catBtn.setOnAction(e -> {
                selectedCategory = cat;
                refreshMenu(cat);
                // Reset styles
                sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button)
                    .forEach(n -> n.getStyleClass().remove("sidebar-btn-active"));
                catBtn.getStyleClass().add("sidebar-btn-active");
            });
            if (cat.equals("All")) catBtn.getStyleClass().add("sidebar-btn-active");
            sidebar.getChildren().add(catBtn);
        }

        return sidebar;
    }

    private String getCategoryEmoji(String cat) {
        return switch (cat) {
            case "All" -> "🍽️";
            case "Nepali" -> "🇳🇵";
            case "Chinese" -> "🥢";
            case "Tibetan" -> "🏔️";
            case "Fast Food" -> "🍔";
            case "Italian" -> "🍕";
            case "Snacks" -> "🥐";
            case "Beverages" -> "☕";
            case "Indian" -> "🍛";
            default -> "🍴";
        };
    }

    private VBox buildCenterContent() {
        VBox center = new VBox(15);
        center.getStyleClass().add("content-area");
        center.setPadding(new Insets(20));

        // Search bar
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Search menu items...");
        searchField.getStyleClass().add("search-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, old, val) -> filterMenu(val));

        Label menuTitle = new Label("Our Menu");
        menuTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        menuTitle.getStyleClass().add("section-title");

        searchBar.getChildren().add(searchField);

        menuGrid = new FlowPane();
        menuGrid.setHgap(15);
        menuGrid.setVgap(15);
        menuGrid.setPadding(new Insets(10, 0, 10, 0));

        ScrollPane scrollPane = new ScrollPane(menuGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("menu-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        center.getChildren().addAll(menuTitle, searchBar, scrollPane);
        refreshMenu("All");
        return center;
    }

    private void refreshMenu(String category) {
        menuGrid.getChildren().clear();
        List<MenuItem> items = category.equals("All") ?
            db.getAllMenuItems() : db.getMenuItemsByCategory(category);
        for (MenuItem item : items) {
            if (item.isAvailable()) menuGrid.getChildren().add(buildMenuCard(item));
        }
    }

    private void filterMenu(String query) {
        menuGrid.getChildren().clear();
        List<MenuItem> items = selectedCategory.equals("All") ?
            db.getAllMenuItems() : db.getMenuItemsByCategory(selectedCategory);
        for (MenuItem item : items) {
            if (item.isAvailable() &&
                (query.isBlank() || item.getName().toLowerCase().contains(query.toLowerCase()) ||
                 item.getDescription().toLowerCase().contains(query.toLowerCase()))) {
                menuGrid.getChildren().add(buildMenuCard(item));
            }
        }
    }

    private VBox buildMenuCard(MenuItem item) {
        VBox card = new VBox(8);
        card.getStyleClass().add("menu-card");
        card.setPrefWidth(200);
        card.setPadding(new Insets(15));

        Label emoji = new Label(item.getImageEmoji() != null ? item.getImageEmoji() : "🍴");
        emoji.setFont(Font.font(40));
        emoji.setAlignment(Pos.CENTER);

        Label name = new Label(item.getName());
        name.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        name.getStyleClass().add("card-title");
        name.setWrapText(true);

        Label desc = new Label(item.getDescription());
        desc.getStyleClass().add("card-desc");
        desc.setWrapText(true);
        desc.setMaxHeight(40);

        Label price = new Label("Rs. " + String.format("%.0f", item.getPrice()));
        price.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        price.getStyleClass().add("price-label");

        Label cat = new Label(item.getCategory());
        cat.getStyleClass().add("category-tag");

        HBox addRow = new HBox(8);
        addRow.setAlignment(Pos.CENTER);
        Button addBtn = new Button("+ Add to Cart");
        addBtn.getStyleClass().add("btn-add");
        addBtn.setOnAction(e -> addToCart(item));

        addRow.getChildren().add(addBtn);
        card.getChildren().addAll(emoji, name, cat, desc, price, addRow);
        return card;
    }

    private VBox buildCartPanel() {
        VBox cartPanel = new VBox(10);
        cartPanel.getStyleClass().add("cart-panel");
        cartPanel.setPrefWidth(280);
        cartPanel.setPadding(new Insets(20, 15, 15, 15));

        Label cartTitle = new Label("🛒 Your Cart");
        cartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        cartTitle.getStyleClass().add("section-title");

        cartItemsBox = new VBox(8);
        ScrollPane cartScroll = new ScrollPane(cartItemsBox);
        cartScroll.setFitToWidth(true);
        cartScroll.getStyleClass().add("cart-scroll");
        VBox.setVgrow(cartScroll, Priority.ALWAYS);

        Label emptyLabel = new Label("Your cart is empty.\nBrowse the menu and add items!");
        emptyLabel.getStyleClass().add("empty-cart-label");
        emptyLabel.setWrapText(true);
        cartItemsBox.getChildren().add(emptyLabel);

        Separator sep = new Separator();

        cartTotalLabel = new Label("Total: Rs. 0.00");
        cartTotalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        cartTotalLabel.getStyleClass().add("total-label");

        // Payment selection
        Label payLabel = new Label("Payment Method:");
        payLabel.getStyleClass().add("field-label");
        ToggleGroup payGroup = new ToggleGroup();
        RadioButton onlineBtn = new RadioButton("💳 Online Payment");
        RadioButton cashBtn = new RadioButton("💵 Cash on Delivery");
        onlineBtn.setToggleGroup(payGroup);
        cashBtn.setToggleGroup(payGroup);
        cashBtn.setSelected(true);
        onlineBtn.getStyleClass().add("radio-btn");
        cashBtn.getStyleClass().add("radio-btn");

        // Delivery address
        Label addrLabel = new Label("Delivery Address:");
        addrLabel.getStyleClass().add("field-label");
        TextField addrField = new TextField(currentUser.getAddress());
        addrField.setPromptText("Enter delivery address");
        addrField.getStyleClass().add("form-field");

        Button placeOrderBtn = new Button("🚀 Place Order");
        placeOrderBtn.getStyleClass().add("btn-primary");
        placeOrderBtn.setMaxWidth(Double.MAX_VALUE);
        placeOrderBtn.setOnAction(e -> {
            String payment = onlineBtn.isSelected() ? "ONLINE" : "CASH";
            placeOrder(payment, addrField.getText());
        });

        Button clearBtn = new Button("Clear Cart");
        clearBtn.getStyleClass().add("btn-danger-small");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setOnAction(e -> clearCart());

        cartPanel.getChildren().addAll(
            cartTitle, cartScroll, sep, cartTotalLabel,
            payLabel, onlineBtn, cashBtn,
            addrLabel, addrField,
            placeOrderBtn, clearBtn
        );
        return cartPanel;
    }

    private void addToCart(MenuItem item) {
        Optional<OrderItem> existing = cart.stream()
            .filter(ci -> ci.getMenuItemId() == item.getId())
            .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + 1);
        } else {
            cart.add(new OrderItem(item.getId(), item.getName(), 1, item.getPrice()));
        }
        refreshCartUI();
    }

    private void refreshCartUI() {
        cartItemsBox.getChildren().clear();
        if (cart.isEmpty()) {
            Label empty = new Label("Your cart is empty.\nBrowse the menu and add items!");
            empty.getStyleClass().add("empty-cart-label");
            empty.setWrapText(true);
            cartItemsBox.getChildren().add(empty);
        } else {
            for (OrderItem ci : cart) {
                cartItemsBox.getChildren().add(buildCartItemRow(ci));
            }
        }
        double total = cart.stream().mapToDouble(OrderItem::getSubtotal).sum();
        cartTotalLabel.setText("Total: Rs. " + String.format("%.2f", total));
        cartCountLabel.setText("🛒 " + cart.stream().mapToInt(OrderItem::getQuantity).sum());
    }

    private HBox buildCartItemRow(OrderItem item) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("cart-item-row");

        Label name = new Label(item.getMenuItemName());
        name.getStyleClass().add("cart-item-name");
        name.setMaxWidth(100);
        HBox.setHgrow(name, Priority.ALWAYS);

        Button minus = new Button("-");
        minus.getStyleClass().add("qty-btn");
        Label qty = new Label(String.valueOf(item.getQuantity()));
        qty.getStyleClass().add("qty-label");
        Button plus = new Button("+");
        plus.getStyleClass().add("qty-btn");

        minus.setOnAction(e -> {
            if (item.getQuantity() > 1) item.setQuantity(item.getQuantity() - 1);
            else cart.remove(item);
            refreshCartUI();
        });
        plus.setOnAction(e -> { item.setQuantity(item.getQuantity() + 1); refreshCartUI(); });

        Label subtotal = new Label("Rs." + String.format("%.0f", item.getSubtotal()));
        subtotal.getStyleClass().add("cart-item-price");

        row.getChildren().addAll(name, minus, qty, plus, subtotal);
        return row;
    }

    private void clearCart() {
        cart.clear();
        refreshCartUI();
    }

    private void placeOrder(String paymentMethod, String address) {
        if (cart.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Empty Cart", "Please add items to your cart first.");
            return;
        }
        if (address.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Address Required", "Please enter a delivery address.");
            return;
        }

        double total = cart.stream().mapToDouble(OrderItem::getSubtotal).sum();
        Order order = new Order(
            currentUser.getId(),
            currentUser.getUsername(),
            address,
            new ArrayList<>(cart),
            total,
            paymentMethod
        );

        if (paymentMethod.equals("ONLINE")) {
            showPaymentDialog(order);
        } else {
            confirmPlaceOrder(order);
        }
    }

    private void showPaymentDialog(Order order) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("💳 Online Payment");
        dialog.setHeaderText("Complete Your Payment");

        VBox content = new VBox(12);
        content.setPadding(new Insets(20));

        Label amountLabel = new Label("Amount to Pay: Rs. " + String.format("%.2f", order.getTotalAmount()));
        amountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        amountLabel.getStyleClass().add("price-label");

        TextField cardNumber = new TextField();
        cardNumber.setPromptText("Card Number (16 digits)");
        cardNumber.getStyleClass().add("form-field");

        TextField expiry = new TextField();
        expiry.setPromptText("Expiry (MM/YY)");
        expiry.getStyleClass().add("form-field");

        TextField cvv = new TextField();
        cvv.setPromptText("CVV");
        cvv.getStyleClass().add("form-field");

        Label simNote = new Label("💡 This is a simulation. Enter any values to proceed.");
        simNote.getStyleClass().add("demo-hint");

        content.getChildren().addAll(
            new Label("Card Number:") {{ getStyleClass().add("field-label"); }}, cardNumber,
            new Label("Expiry Date:") {{ getStyleClass().add("field-label"); }}, expiry,
            new Label("CVV:") {{ getStyleClass().add("field-label"); }}, cvv,
            amountLabel, simNote
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).setText("Pay Now");

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) confirmPlaceOrder(order);
        });
    }

    private void confirmPlaceOrder(Order order) {
        int orderId = db.placeOrder(order);
        if (orderId > 0) {
            cart.clear();
            refreshCartUI();
            showAlert(Alert.AlertType.INFORMATION, "Order Placed! 🎉",
                "Your order #" + orderId + " has been placed successfully!\n" +
                "Payment: " + order.getPaymentMethod() + "\n" +
                "Status: Pending confirmation\n\n" +
                "Track your order in 'My Orders' section.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to place order. Please try again.");
        }
    }

    private void showMyOrders() {
        List<Order> orders = db.getOrdersByCustomer(currentUser.getId());
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("📋 My Orders");
        dialog.setHeaderText("Your Order History");
        dialog.getDialogPane().setPrefSize(700, 500);

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        if (orders.isEmpty()) {
            content.getChildren().add(new Label("No orders yet. Start ordering!"));
        } else {
            for (Order order : orders) {
                content.getChildren().add(buildOrderCard(order));
            }
        }

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        dialog.getDialogPane().setContent(scroll);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private VBox buildOrderCard(Order order) {
        VBox card = new VBox(6);
        card.getStyleClass().add("order-card");
        card.setPadding(new Insets(12));

        HBox header = new HBox(10);
        Label orderId = new Label("Order #" + order.getId());
        orderId.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label status = new Label(order.getStatusEmoji() + " " + order.getStatus());
        status.getStyleClass().add("status-tag-" + order.getStatus().toLowerCase());
        header.getChildren().addAll(orderId, spacer, status);

        Label time = new Label("📅 " + (order.getOrderTime() != null ? order.getOrderTime().toString().substring(0, 16) : "N/A"));
        time.getStyleClass().add("card-desc");

        StringBuilder items = new StringBuilder("Items: ");
        if (order.getItems() != null) {
            order.getItems().forEach(i -> items.append(i.getMenuItemName()).append(" x").append(i.getQuantity()).append(", "));
        }

        Label itemsLabel = new Label(items.toString().replaceAll(", $", ""));
        itemsLabel.setWrapText(true);
        itemsLabel.getStyleClass().add("card-desc");

        Label total = new Label("💰 Total: Rs. " + String.format("%.2f", order.getTotalAmount()) +
            "  |  " + order.getPaymentMethod() + " (" + order.getPaymentStatus() + ")");
        total.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        total.getStyleClass().add("price-label");

        card.getChildren().addAll(header, time, itemsLabel, total);
        return card;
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

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public BorderPane getRoot() { return root; }
}
