package com.grocery.app;

import com.grocery.controller.AuthenticationController;
import com.grocery.controller.DeliveryController;
import com.grocery.controller.InventoryController;
import com.grocery.model.DeliveryRequest;
import com.grocery.model.InventoryItem;
import com.grocery.model.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AuthenticationController authenticationController = new AuthenticationController();
    private final InventoryController inventoryController = new InventoryController();
    private final DeliveryController deliveryController = new DeliveryController();

    private final ObservableList<InventoryItem> inventoryData = FXCollections.observableArrayList();
    private final ObservableList<DeliveryRequest> pendingDeliveries = FXCollections.observableArrayList();
    private final ObservableList<DeliveryRequest> processedDeliveries = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        seedData();
        refreshInventoryData();
        refreshDeliveryData();
        Scene loginScene = new Scene(buildLoginView(stage), 440, 320);
        stage.setTitle("Grocery Shop Manager");
        stage.setScene(loginScene);
        stage.show();
    }

    private Parent buildLoginView(Stage stage) {
        BorderPane wrapper = new BorderPane();
        wrapper.setPadding(new Insets(24));

        Label title = new Label("Sign in to continue");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20, 0, 0, 0));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label feedback = new Label();
        feedback.setStyle("-fx-text-fill: firebrick;");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> {
            Optional<User> result = authenticationController.login(
                    usernameField.getText().trim(),
                    passwordField.getText());
            if (result.isPresent()) {
                Scene dashboard = new Scene(buildDashboard(stage, result.get()), 1100, 680);
                stage.setScene(dashboard);
                stage.centerOnScreen();
            } else {
                feedback.setText("Invalid username or password. Try again.");
            }
        });

        form.addRow(0, new Label("Username"), usernameField);
        form.addRow(1, new Label("Password"), passwordField);
        form.add(loginButton, 0, 2, 2, 1);
        GridPane.setMargin(loginButton, new Insets(10, 0, 0, 0));
        form.add(feedback, 0, 3, 2, 1);

        wrapper.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER_LEFT);
        wrapper.setCenter(form);

        return wrapper;
    }

    private Parent buildDashboard(Stage stage, User user) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));

        Label welcome = new Label("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        welcome.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(event -> {
            Scene loginScene = new Scene(buildLoginView(stage), 440, 320);
            stage.setScene(loginScene);
            stage.centerOnScreen();
        });
        Region spacer = new Region();
        HBox header = new HBox(welcome, spacer, logoutButton);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(12);
        root.setTop(header);

        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(buildInventoryTab(), buildDeliveryTab());
        root.setCenter(tabs);
        return root;
    }

    private Tab buildInventoryTab() {
        TableView<InventoryItem> table = new TableView<>(inventoryData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No inventory items found"));

        TableColumn<InventoryItem, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<InventoryItem, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<InventoryItem, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        TableColumn<InventoryItem, Integer> quantityColumn = new TableColumn<>("Quantity");
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        TableColumn<InventoryItem, Double> priceColumn = new TableColumn<>("Price ($)");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("pricePerUnit"));

        table.getColumns().addAll(idColumn, nameColumn, categoryColumn, quantityColumn, priceColumn);

        Button addButton = new Button("Add Item");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> showInventoryDialog().ifPresent(item -> {
            inventoryController.addItem(item);
            refreshInventoryData();
        }));

        Button adjustButton = new Button("Adjust Quantity");
        adjustButton.setMaxWidth(Double.MAX_VALUE);
        adjustButton.setOnAction(e -> {
            InventoryItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(AlertType.WARNING, "Select item", "Choose an inventory item first.");
                return;
            }
            TextInputDialog dialog = new TextInputDialog("5");
            dialog.setTitle("Adjust Quantity");
            dialog.setHeaderText("Positive values restock, negative values consume.");
            dialog.setContentText("Adjust by:");
            dialog.showAndWait().ifPresent(value -> {
                try {
                    int delta = Integer.parseInt(value.trim());
                    inventoryController.updateItem(selected.getId(), item -> {
                        item.adjustQuantity(delta);
                        return true;
                    });
                    refreshInventoryData();
                } catch (NumberFormatException ex) {
                    showAlert(AlertType.ERROR, "Invalid number", "Provide a whole number (e.g. 5 or -3).");
                }
            });
        });

        Button removeButton = new Button("Remove Item");
        removeButton.setMaxWidth(Double.MAX_VALUE);
        removeButton.setOnAction(e -> {
            InventoryItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(AlertType.WARNING, "Select item", "Choose an inventory item first.");
                return;
            }
            inventoryController.removeItem(selected.getId());
            refreshInventoryData();
        });

        Button refreshButton = new Button("Refresh Table");
        refreshButton.setMaxWidth(Double.MAX_VALUE);
        refreshButton.setOnAction(e -> refreshInventoryData());

        ListView<String> lowStockList = new ListView<>();
        lowStockList.setPrefHeight(120);
        lowStockList.setPlaceholder(new Label("No low stock alerts"));
        Button lowStockButton = new Button("Check Low Stock");
        lowStockButton.setMaxWidth(Double.MAX_VALUE);
        lowStockButton.setOnAction(e -> {
            List<String> alerts = inventoryController.lowStockItems()
                    .stream()
                    .map(item -> String.format("%s (qty %d / threshold %d)",
                            item.getName(), item.getQuantity(), item.getReorderThreshold()))
                    .collect(Collectors.toList());
            lowStockList.getItems().setAll(alerts);
        });

        VBox actions = new VBox(10, addButton, adjustButton, removeButton, refreshButton, lowStockButton);
        actions.setPadding(new Insets(0, 0, 0, 16));
        actions.setPrefWidth(180);

        BorderPane content = new BorderPane();
        content.setCenter(table);
        content.setRight(actions);

        VBox lowStockBox = new VBox(6, new Label("Low Stock Alerts"), lowStockList);
        lowStockBox.setPadding(new Insets(12, 0, 0, 0));
        content.setBottom(lowStockBox);

        Tab tab = new Tab("Inventory");
        tab.setClosable(false);
        tab.setContent(content);
        return tab;
    }

    private Tab buildDeliveryTab() {
        TableView<DeliveryRequest> pendingTable = new TableView<>(pendingDeliveries);
        pendingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        pendingTable.setPlaceholder(new Label("No pending deliveries"));

        TableColumn<DeliveryRequest, String> pendingId = new TableColumn<>("Request ID");
        pendingId.setCellValueFactory(new PropertyValueFactory<>("requestId"));
        TableColumn<DeliveryRequest, String> pendingCustomer = new TableColumn<>("Customer");
        pendingCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        TableColumn<DeliveryRequest, String> pendingAddress = new TableColumn<>("Address");
        pendingAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        TableColumn<DeliveryRequest, String> pendingItems = new TableColumn<>("Items");
        pendingItems.setCellValueFactory(data -> Bindings.createStringBinding(
                () -> String.join(", ", data.getValue().getItems())));
        TableColumn<DeliveryRequest, String> pendingTotal = new TableColumn<>("Total ($)");
        pendingTotal.setCellValueFactory(data -> Bindings.createStringBinding(
                () -> String.format("%.2f", data.getValue().getTotalAmount())));
        TableColumn<DeliveryRequest, String> pendingCreated = new TableColumn<>("Created");
        pendingCreated.setCellValueFactory(data -> Bindings.createStringBinding(
                () -> data.getValue().getCreatedAt().format(DATE_TIME_FORMATTER)));

        pendingTable.getColumns().addAll(pendingId, pendingCustomer, pendingAddress, pendingItems, pendingTotal,
                pendingCreated);

        TableView<DeliveryRequest> processedTable = new TableView<>(processedDeliveries);
        processedTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        processedTable.setPlaceholder(new Label("No processed deliveries yet"));

        TableColumn<DeliveryRequest, String> processedId = new TableColumn<>("Request ID");
        processedId.setCellValueFactory(new PropertyValueFactory<>("requestId"));
        TableColumn<DeliveryRequest, String> processedCustomer = new TableColumn<>("Customer");
        processedCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        TableColumn<DeliveryRequest, String> processedTimestamp = new TableColumn<>("Processed");
        processedTimestamp.setCellValueFactory(data -> Bindings.createStringBinding(
                () -> data.getValue().getCreatedAt().format(DATE_TIME_FORMATTER)));
        processedTable.getColumns().addAll(processedId, processedCustomer, processedTimestamp);
        processedTable.setPrefHeight(180);

        Button addDeliveryButton = new Button("Add Delivery Request");
        addDeliveryButton.setOnAction(e -> showDeliveryDialog().ifPresent(request -> {
            deliveryController.addDeliveryRequest(request);
            refreshDeliveryData();
        }));

        Button processButton = new Button("Process Next (FIFO)");
        processButton.setOnAction(e -> deliveryController.processNext().ifPresentOrElse(request -> {
            refreshDeliveryData();
            showAlert(AlertType.INFORMATION, "Delivery processed",
                    "Processing request " + request.getRequestId() + " for " + request.getCustomerName());
        }, () -> showAlert(AlertType.INFORMATION, "No pending deliveries", "Queue is empty.")));

        Button undoButton = new Button("Undo Last Processed");
        undoButton.setOnAction(e -> deliveryController.undoLastProcessed().ifPresentOrElse(request -> {
            refreshDeliveryData();
            showAlert(AlertType.INFORMATION, "Delivery re-queued",
                    "Returned request " + request.getRequestId() + " to the pending queue.");
        }, () -> showAlert(AlertType.INFORMATION, "Nothing to undo", "No deliveries have been processed yet.")));

        HBox actions = new HBox(10, addDeliveryButton, processButton, undoButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(10, 0, 10, 0));

        VBox layout = new VBox(10,
                new Label("Pending Deliveries"),
                pendingTable,
                actions,
                new Label("Recently Processed"),
                processedTable);
        layout.setPadding(new Insets(0, 0, 10, 0));

        Tab tab = new Tab("Deliveries");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    private Optional<InventoryItem> showInventoryDialog() {
        Dialog<InventoryItem> dialog = new Dialog<>();
        dialog.setTitle("Add Inventory Item");
        dialog.setHeaderText("Provide details for the new inventory item");
        ButtonType saveButtonType = new ButtonType("Save", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField categoryField = new TextField();
        TextField quantityField = new TextField();
        TextField priceField = new TextField();
        TextField thresholdField = new TextField();
        TextField vendorField = new TextField();

        grid.addRow(0, new Label("Item ID"), idField);
        grid.addRow(1, new Label("Name"), nameField);
        grid.addRow(2, new Label("Category"), categoryField);
        grid.addRow(3, new Label("Quantity"), quantityField);
        grid.addRow(4, new Label("Price per unit"), priceField);
        grid.addRow(5, new Label("Reorder threshold"), thresholdField);
        grid.addRow(6, new Label("Vendor ID"), vendorField);

        Label validation = new Label();
        validation.setStyle("-fx-text-fill: firebrick;");
        grid.add(validation, 0, 7, 2, 1);

        dialog.getDialogPane().setContent(grid);
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                if (idField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()
                        || categoryField.getText().trim().isEmpty() || vendorField.getText().trim().isEmpty()) {
                    validation.setText("All text fields are required.");
                    event.consume();
                    return;
                }
                Integer.parseInt(quantityField.getText().trim());
                Integer.parseInt(thresholdField.getText().trim());
                Double.parseDouble(priceField.getText().trim());
                validation.setText("");
            } catch (NumberFormatException ex) {
                validation.setText("Quantity, price, and threshold must be numeric.");
                event.consume();
            }
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new InventoryItem(
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        categoryField.getText().trim(),
                        Integer.parseInt(quantityField.getText().trim()),
                        Double.parseDouble(priceField.getText().trim()),
                        Integer.parseInt(thresholdField.getText().trim()),
                        vendorField.getText().trim());
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private Optional<DeliveryRequest> showDeliveryDialog() {
        Dialog<DeliveryRequest> dialog = new Dialog<>();
        dialog.setTitle("New Delivery Request");
        dialog.setHeaderText("Enter customer and delivery details");
        ButtonType saveButtonType = new ButtonType("Queue Delivery", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField idField = new TextField();
        TextField customerField = new TextField();
        TextField addressField = new TextField();
        TextArea itemsArea = new TextArea();
        itemsArea.setPromptText("Comma separated list (Milk, Eggs, ...)");
        itemsArea.setPrefRowCount(3);
        TextField totalField = new TextField();

        grid.addRow(0, new Label("Request ID"), idField);
        grid.addRow(1, new Label("Customer name"), customerField);
        grid.addRow(2, new Label("Address/Area"), addressField);
        grid.addRow(3, new Label("Items"), itemsArea);
        grid.addRow(4, new Label("Total amount"), totalField);

        Label validation = new Label();
        validation.setStyle("-fx-text-fill: firebrick;");
        grid.add(validation, 0, 5, 2, 1);

        dialog.getDialogPane().setContent(grid);
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                if (idField.getText().trim().isEmpty() || customerField.getText().trim().isEmpty()
                        || addressField.getText().trim().isEmpty() || itemsArea.getText().trim().isEmpty()) {
                    validation.setText("All fields are required.");
                    event.consume();
                    return;
                }
                Double.parseDouble(totalField.getText().trim());
                validation.setText("");
            } catch (NumberFormatException ex) {
                validation.setText("Total must be a decimal number.");
                event.consume();
            }
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                List<String> items = Arrays.stream(itemsArea.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
                return new DeliveryRequest(
                        idField.getText().trim(),
                        customerField.getText().trim(),
                        addressField.getText().trim(),
                        items,
                        Double.parseDouble(totalField.getText().trim()),
                        LocalDateTime.now());
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private void refreshInventoryData() {
        inventoryData.setAll(inventoryController.listItems());
    }

    private void refreshDeliveryData() {
        pendingDeliveries.setAll(deliveryController.getPendingRequests());
        processedDeliveries.setAll(deliveryController.getProcessedHistory());
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void seedData() {
        inventoryController.addItem(new InventoryItem("ITM-100", "Red Apples", "FRUIT", 120, 0.75, 40, "V-001"));
        inventoryController.addItem(new InventoryItem("ITM-200", "Basmati Rice 1kg", "GRAINS", 80, 3.45, 30, "V-002"));
        inventoryController.addItem(new InventoryItem("ITM-300", "Whole Milk", "DAIRY", 45, 1.80, 25, "V-003"));
        inventoryController.addItem(new InventoryItem("ITM-400", "Brown Bread", "BAKERY", 18, 2.10, 20, "V-004"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}

