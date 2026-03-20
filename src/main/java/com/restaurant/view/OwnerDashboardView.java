package com.restaurant.view;

import com.restaurant.database.DatabaseManager;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.User;
import com.restaurant.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;

public class OwnerDashboardView {
    private BorderPane root;
    private Stage primaryStage;
    private DatabaseManager db = DatabaseManager.getInstance();
    private TableView<Order> ordersTable;
    private TableView<MenuItem> menuTable;
    private VBox centerContent;
    private String currentTab = "dashboard";

    public OwnerDashboardView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");
        root.setTop(buildTopBar());
        root.setLeft(buildSidebar());
        showDashboard();
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(15);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 20, 12, 20));

        Label logo = new Label("🍽️ FoodExpress - Owner Dashboard");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        logo.getStyleClass().add("logo-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        User u = SessionManager.getInstance().getCurrentUser();
        Label userLabel = new Label("👤 " + u.getUsername() + " (Owner)");
        userLabel.getStyleClass().add("top-user-label");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("btn-danger-small");
        logoutBtn.setOnAction(e -> logout());

        topBar.getChildren().addAll(logo, spacer, userLabel, logoutBtn);
        return topBar;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setPrefWidth(190);

        Label navLabel = new Label("NAVIGATION");
        navLabel.getStyleClass().add("sidebar-section-label");
        sidebar.getChildren().add(navLabel);

        String[][] navItems = {
            {"📊", "Dashboard", "dashboard"},
            {"📋", "Manage Orders", "orders"},
            {"🍴", "Manage Menu", "menu"},
        };

        for (String[] item : navItems) {
            Button btn = new Button(item[0] + "  " + item[1]);
            btn.getStyleClass().add("sidebar-btn");
            btn.setMaxWidth(Double.MAX_VALUE);
            String tab = item[2];
            btn.setOnAction(e -> {
                currentTab = tab;
                sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button)
                    .forEach(n -> n.getStyleClass().remove("sidebar-btn-active"));
                btn.getStyleClass().add("sidebar-btn-active");
                switch (tab) {
                    case "dashboard" -> showDashboard();
                    case "orders" -> showOrdersManagement();
                    case "menu" -> showMenuManagement();
                }
            });
            if (tab.equals("dashboard")) btn.getStyleClass().add("sidebar-btn-active");
            sidebar.getChildren().add(btn);
        }

        return sidebar;
    }

    // ====================== DASHBOARD ==========================

    private void showDashboard() {
        VBox content = new VBox(20);
        content.getStyleClass().add("content-area");
        content.setPadding(new Insets(25));

        Label title = new Label("📊 Dashboard Overview");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.getStyleClass().add("section-title");

        // Stats cards
        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        int totalOrders = db.getTotalOrders();
        double revenue = db.getTotalRevenue();
        int pendingOrders = db.getPendingOrders();
        int menuItems = db.getTotalMenuItems();

        statsRow.getChildren().addAll(
            buildStatCard("📦", "Total Orders", String.valueOf(totalOrders), "#3498db"),
            buildStatCard("💰", "Revenue", "Rs. " + String.format("%.0f", revenue), "#2ecc71"),
            buildStatCard("⏳", "Pending", String.valueOf(pendingOrders), "#e67e22"),
            buildStatCard("🍴", "Menu Items", String.valueOf(menuItems), "#9b59b6")
        );

        // Recent orders
        Label recentTitle = new Label("🕐 Recent Orders");
        recentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        recentTitle.getStyleClass().add("section-title");

        VBox recentOrders = new VBox(10);
        List<Order> orders = db.getAllOrders();
        int count = 0;
        for (Order order : orders) {
            if (count++ >= 5) break;
            recentOrders.getChildren().add(buildRecentOrderRow(order));
        }
        if (orders.isEmpty()) {
            recentOrders.getChildren().add(new Label("No orders yet."));
        }

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        content.getChildren().addAll(title, statsRow, recentTitle, recentOrders);
        root.setCenter(scroll);
    }

    private HBox buildRecentOrderRow(Order order) {
        HBox row = new HBox(15);
        row.getStyleClass().add("order-card");
        row.setPadding(new Insets(10, 15, 10, 15));
        row.setAlignment(Pos.CENTER_LEFT);

        Label id = new Label("#" + order.getId());
        id.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        id.setMinWidth(50);

        Label customer = new Label("👤 " + order.getCustomerName());
        customer.getStyleClass().add("card-desc");
        customer.setMinWidth(120);

        Label amount = new Label("Rs. " + String.format("%.0f", order.getTotalAmount()));
        amount.getStyleClass().add("price-label");

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Label status = new Label(order.getStatusEmoji() + " " + order.getStatus());
        status.getStyleClass().add("status-tag-" + order.getStatus().toLowerCase());

        row.getChildren().addAll(id, customer, amount, spacer, status);
        return row;
    }

    private VBox buildStatCard(String emoji, String title, String value, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(20));
        card.setPrefWidth(180);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-border-color: " + color + "; -fx-border-width: 0 0 0 4;");

        Label emojiLabel = new Label(emoji);
        emojiLabel.setFont(Font.font(28));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");

        card.getChildren().addAll(emojiLabel, titleLabel, valueLabel);
        return card;
    }

    // ====================== ORDERS MANAGEMENT ==========================

    private void showOrdersManagement() {
        VBox content = new VBox(15);
        content.getStyleClass().add("content-area");
        content.setPadding(new Insets(25));

        Label title = new Label("📋 Order Management");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.getStyleClass().add("section-title");

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("btn-secondary-small");
        refreshBtn.setOnAction(e -> showOrdersManagement());

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().addAll(title, refreshBtn);

        // Filter
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        Label filterLabel = new Label("Filter by Status:");
        filterLabel.getStyleClass().add("field-label");
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "PENDING", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED");
        statusFilter.setValue("All");
        statusFilter.getStyleClass().add("form-field");
        filterRow.getChildren().addAll(filterLabel, statusFilter);

        // Orders table
        ordersTable = new TableView<>();
        ordersTable.getStyleClass().add("data-table");
        VBox.setVgrow(ordersTable, Priority.ALWAYS);

        TableColumn<Order, Integer> idCol = new TableColumn<>("Order #");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(70);

        TableColumn<Order, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        customerCol.setPrefWidth(120);

        TableColumn<Order, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amountCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "Rs. " + String.format("%.2f", item));
            }
        });
        amountCol.setPrefWidth(100);

        TableColumn<Order, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(130);

        TableColumn<Order, String> paymentCol = new TableColumn<>("Payment");
        paymentCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        paymentCol.setPrefWidth(100);

        TableColumn<Order, Void> actionCol = new TableColumn<>("Update Status");
        actionCol.setPrefWidth(180);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<String> combo = new ComboBox<>();
            private final Button btn = new Button("Update");
            private final HBox box = new HBox(5, combo, btn);
            {
                combo.getItems().addAll("PENDING", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED");
                btn.getStyleClass().add("btn-secondary-small");
                box.setAlignment(Pos.CENTER);
                btn.setOnAction(e -> {
                    Order order = getTableView().getItems().get(getIndex());
                    if (combo.getValue() != null) {
                        db.updateOrderStatus(order.getId(), combo.getValue());
                        showOrdersManagement();
                    }
                });
            }
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Order order = getTableView().getItems().get(getIndex());
                combo.setValue(order.getStatus());
                setGraphic(box);
            }
        });

        ordersTable.getColumns().addAll(idCol, customerCol, amountCol, statusCol, paymentCol, actionCol);

        List<Order> allOrders = db.getAllOrders();
        ordersTable.setItems(FXCollections.observableArrayList(allOrders));

        statusFilter.setOnAction(e -> {
            String filter = statusFilter.getValue();
            List<Order> filtered = filter.equals("All") ? allOrders :
                allOrders.stream().filter(o -> o.getStatus().equals(filter)).toList();
            ordersTable.setItems(FXCollections.observableArrayList(filtered));
        });

        content.getChildren().addAll(headerRow, filterRow, ordersTable);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        root.setCenter(scroll);
    }

    // ====================== MENU MANAGEMENT ==========================

    private void showMenuManagement() {
        VBox content = new VBox(15);
        content.getStyleClass().add("content-area");
        content.setPadding(new Insets(25));

        Label title = new Label("🍴 Menu Management");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.getStyleClass().add("section-title");

        Button addBtn = new Button("➕ Add New Item");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> showAddMenuItemDialog(null));

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        headerRow.getChildren().addAll(title, spacer, addBtn);

        // Menu table
        menuTable = new TableView<>();
        menuTable.getStyleClass().add("data-table");
        VBox.setVgrow(menuTable, Priority.ALWAYS);

        TableColumn<MenuItem, String> emojiCol = new TableColumn<>("Icon");
        emojiCol.setCellValueFactory(new PropertyValueFactory<>("imageEmoji"));
        emojiCol.setPrefWidth(50);

        TableColumn<MenuItem, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(160);

        TableColumn<MenuItem, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setPrefWidth(100);

        TableColumn<MenuItem, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Double p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : "Rs. " + String.format("%.2f", p));
            }
        });
        priceCol.setPrefWidth(90);

        TableColumn<MenuItem, Boolean> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(new PropertyValueFactory<>("available"));
        availCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v ? "✅ Yes" : "❌ No");
            }
        });
        availCol.setPrefWidth(80);

        TableColumn<MenuItem, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(160);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏️ Edit");
            private final Button delBtn = new Button("🗑️ Delete");
            private final HBox box = new HBox(6, editBtn, delBtn);
            {
                editBtn.getStyleClass().add("btn-secondary-small");
                delBtn.getStyleClass().add("btn-danger-small");
                box.setAlignment(Pos.CENTER);
                editBtn.setOnAction(e -> {
                    MenuItem item = getTableView().getItems().get(getIndex());
                    showAddMenuItemDialog(item);
                });
                delBtn.setOnAction(e -> {
                    MenuItem item = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete \"" + item.getName() + "\"?", ButtonType.YES, ButtonType.NO);
                    confirm.showAndWait().filter(r -> r == ButtonType.YES)
                        .ifPresent(r -> { db.deleteMenuItem(item.getId()); showMenuManagement(); });
                });
            }
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        menuTable.getColumns().addAll(emojiCol, nameCol, catCol, priceCol, availCol, actionsCol);
        menuTable.setItems(FXCollections.observableArrayList(db.getAllMenuItems()));

        content.getChildren().addAll(headerRow, menuTable);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        root.setCenter(scroll);
    }

    private void showAddMenuItemDialog(MenuItem existingItem) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existingItem == null ? "➕ Add Menu Item" : "✏️ Edit Menu Item");
        dialog.setHeaderText(existingItem == null ? "Add a new item to the menu" : "Edit: " + existingItem.getName());
        dialog.getDialogPane().setPrefWidth(420);

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        TextField nameField = new TextField(existingItem != null ? existingItem.getName() : "");
        nameField.setPromptText("Item name");
        nameField.getStyleClass().add("form-field");

        TextArea descField = new TextArea(existingItem != null ? existingItem.getDescription() : "");
        descField.setPromptText("Description");
        descField.setPrefRowCount(2);
        descField.getStyleClass().add("form-field");

        TextField priceField = new TextField(existingItem != null ? String.valueOf(existingItem.getPrice()) : "");
        priceField.setPromptText("Price (Rs.)");
        priceField.getStyleClass().add("form-field");

        TextField categoryField = new TextField(existingItem != null ? existingItem.getCategory() : "");
        categoryField.setPromptText("Category (e.g. Nepali, Chinese)");
        categoryField.getStyleClass().add("form-field");

        TextField emojiField = new TextField(existingItem != null ? existingItem.getImageEmoji() : "🍴");
        emojiField.setPromptText("Emoji icon");
        emojiField.getStyleClass().add("form-field");

        CheckBox availableCheck = new CheckBox("Available");
        availableCheck.setSelected(existingItem == null || existingItem.isAvailable());

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        content.getChildren().addAll(
            new Label("Name *") {{ getStyleClass().add("field-label"); }}, nameField,
            new Label("Description") {{ getStyleClass().add("field-label"); }}, descField,
            new Label("Price (Rs.) *") {{ getStyleClass().add("field-label"); }}, priceField,
            new Label("Category *") {{ getStyleClass().add("field-label"); }}, categoryField,
            new Label("Emoji Icon") {{ getStyleClass().add("field-label"); }}, emojiField,
            availableCheck, errorLabel
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText(existingItem == null ? "Add Item" : "Save Changes");

        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (nameField.getText().isBlank() || priceField.getText().isBlank() || categoryField.getText().isBlank()) {
                errorLabel.setText("⚠️ Name, price and category are required.");
                e.consume();
                return;
            }
            try { Double.parseDouble(priceField.getText()); }
            catch (NumberFormatException ex) {
                errorLabel.setText("⚠️ Price must be a valid number.");
                e.consume();
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                MenuItem item = existingItem != null ? existingItem : new MenuItem();
                item.setName(nameField.getText().trim());
                item.setDescription(descField.getText().trim());
                item.setPrice(Double.parseDouble(priceField.getText().trim()));
                item.setCategory(categoryField.getText().trim());
                item.setImageEmoji(emojiField.getText().trim());
                item.setAvailable(availableCheck.isSelected());

                boolean success = existingItem == null ? db.addMenuItem(item) : db.updateMenuItem(item);
                if (success) showMenuManagement();
                else showAlert(Alert.AlertType.ERROR, "Error", "Operation failed.");
            }
        });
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
