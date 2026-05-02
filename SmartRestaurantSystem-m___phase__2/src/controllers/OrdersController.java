/*
 * Name: Mohammed Kareem Kohail
 * ID: 120230957
 * Page: Orders Management Controller
 */

package controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.MenuItem;
import models.Order;
import models.RestaurantTable;
import utils.FileHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdersController {

    // ─── FXML Bindings ──────────────────────────────────────────────────────

    @FXML private ComboBox<String>              tableCombo;
    @FXML private ComboBox<String>              menuCombo;
    @FXML private TextField                     quantityField;
    @FXML private ComboBox<String>              statusCombo;
    @FXML private Label                         billLabel;

    @FXML private TableView<Order>              ordersTable;
    @FXML private TableColumn<Order, Integer>   colId;
    @FXML private TableColumn<Order, String>    colTable;
    @FXML private TableColumn<Order, String>    colItem;
    @FXML private TableColumn<Order, Integer>   colQuantity;
    @FXML private TableColumn<Order, Double>    colPrice;
    @FXML private TableColumn<Order, String>    colStatus;

    // ─── Constants ──────────────────────────────────────────────────────────

    private static final String TABLES_FILE = "data/tables.txt";
    private static final String MENU_FILE   = "data/menuitems.txt";
    private static final String ORDERS_FILE = "data/orders.txt";

    private static final String STATUS_PENDING   = "Pending";
    private static final String STATUS_PREPARING = "Preparing";
    private static final String STATUS_SERVED    = "Served";
    private static final String STATUS_CANCELLED = "Cancelled";

    // ─── Data ────────────────────────────────────────────────────────────────

    private final ObservableList<Order> ordersList = FXCollections.observableArrayList();

    // Maps for displaying human-readable names in the TableView
    // tableId  → "Table X"
    // itemId   → item name
    // itemId   → item price (for bill calculation)
    private final Map<Integer, String>  tableDisplayMap = new HashMap<>();
    private final Map<Integer, String>  itemNameMap     = new HashMap<>();
    private final Map<Integer, Double>  itemPriceMap    = new HashMap<>();

    // Maps for resolving ComboBox selections back to IDs
    // "Table X"  → tableId
    // "Name - $P" → itemId
    private final Map<String, Integer> tableKeyMap = new HashMap<>();
    private final Map<String, Integer> itemKeyMap  = new HashMap<>();

    // Background thread for real-time order refresh
    private Thread refreshThread;
    private volatile boolean running = true;

    // ─── Initialization ──────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupColumns();
        setupStatusCombo();
        loadTablesIntoCombo();
        loadMenuIntoCombo();
        loadOrdersFromFile();
        ordersTable.setItems(ordersList);
        listenForSelection();
        startRefreshThread();
    }

    private void setupColumns() {
        colId.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getId()).asObject());

        colTable.setCellValueFactory(cell ->
            new SimpleStringProperty(
                tableDisplayMap.getOrDefault(cell.getValue().getTableId(), "Table ?")
            ));

        colItem.setCellValueFactory(cell ->
            new SimpleStringProperty(
                itemNameMap.getOrDefault(cell.getValue().getItemId(), "Unknown")
            ));

        colQuantity.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getQuantity()).asObject());

        colPrice.setCellValueFactory(cell -> {
            double price = itemPriceMap.getOrDefault(cell.getValue().getItemId(), 0.0);
            double total = price * cell.getValue().getQuantity();
            return new SimpleDoubleProperty(total).asObject();
        });

        colStatus.setCellValueFactory(cell ->
            new SimpleStringProperty(cell.getValue().getStatus()));
    }

    private void setupStatusCombo() {
        statusCombo.getItems().addAll(
            STATUS_PENDING, STATUS_PREPARING, STATUS_SERVED, STATUS_CANCELLED
        );
        statusCombo.setValue(STATUS_PENDING);
    }

    /** Auto-fills the form fields when a row is selected in the TableView. */
    private void listenForSelection() {
        ordersTable.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldVal, newVal) -> {
                if (newVal != null) fillFormFromOrder(newVal);
            });
    }

    // ─── Real-Time Thread ────────────────────────────────────────────────────

    /**
     * Starts a background thread that refreshes the orders list every 5 seconds.
     * Uses Platform.runLater() to safely update the JavaFX UI from the thread.
     * Thread stops automatically when the Orders page is unloaded.
     */
    private void startRefreshThread() {
        running = true;
        refreshThread = new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(5000); // refresh every 5 seconds
                    if (running) {
                        Platform.runLater(this::refreshOrders);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        refreshThread.setDaemon(true); // stops automatically when app closes
        refreshThread.setName("OrdersRefreshThread");
        refreshThread.start();
    }

    /** Stops the refresh thread when navigating away from Orders page. */
    private void stopRefreshThread() {
        running = false;
        if (refreshThread != null) {
            refreshThread.interrupt();
        }
    }

    /** Reloads orders from file and refreshes the TableView. */
    private void refreshOrders() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        loadOrdersFromFile();
        ordersTable.refresh();
        // Re-select the same row if still present
        if (selected != null) {
            ordersList.stream()
                .filter(o -> o.getId() == selected.getId())
                .findFirst()
                .ifPresent(o -> ordersTable.getSelectionModel().select(o));
        }
    }

    // ─── File I/O ────────────────────────────────────────────────────────────

    /**
     * Loads tables from data/tables.txt using FileHandler (Person 1's utility).
     * Builds display map and ComboBox items.
     * File format: id,tableNumber,capacity,status
     */
    private void loadTablesIntoCombo() {
        tableCombo.getItems().clear();
        tableDisplayMap.clear();
        tableKeyMap.clear();

        List<String> lines = FileHandler.readLines(TABLES_FILE);
        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length < 2) continue;
            try {
                int id     = Integer.parseInt(parts[0].trim());
                int number = Integer.parseInt(parts[1].trim());
                String display = "Table " + number;

                tableDisplayMap.put(id, display);
                tableKeyMap.put(display, id);
                tableCombo.getItems().add(display);
            } catch (NumberFormatException e) {
                System.err.println("Skipping malformed table line: " + line);
            }
        }
    }

    /**
     * Loads menu items from data/menuitems.txt using FileHandler (Person 1's utility).
     * Builds display map, price map, and ComboBox items.
     * File format: id,name,price,category
     */
    private void loadMenuIntoCombo() {
        menuCombo.getItems().clear();
        itemNameMap.clear();
        itemPriceMap.clear();
        itemKeyMap.clear();

        List<String> lines = FileHandler.readLines(MENU_FILE);
        for (String line : lines) {
            try {
                MenuItem item = MenuItem.fromFileString(line);
                String display = item.getName() + " - $" + item.getPrice();

                itemNameMap.put(item.getId(), item.getName());
                itemPriceMap.put(item.getId(), item.getPrice());
                itemKeyMap.put(display, item.getId());
                menuCombo.getItems().add(display);
            } catch (Exception e) {
                System.err.println("Skipping malformed menu line: " + line);
            }
        }
    }

    /**
     * Loads orders from data/orders.txt using FileHandler (Person 1's utility).
     * Uses Order.fromFileString() from Person 1's model.
     * File format: id,tableId,itemId,quantity,status
     */
    private void loadOrdersFromFile() {
        ordersList.clear();
        List<String> lines = FileHandler.readLines(ORDERS_FILE);
        for (String line : lines) {
            try {
                ordersList.add(Order.fromFileString(line));
            } catch (Exception e) {
                System.err.println("Skipping malformed order line: " + line);
            }
        }
    }

    /** Writes all orders back to data/orders.txt using FileHandler (Person 1's utility). */
    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (Order o : ordersList) {
            lines.add(o.toFileString());
        }
        FileHandler.writeLines(ORDERS_FILE, lines);
    }

    // ─── CRUD Handlers ───────────────────────────────────────────────────────

    /** Adds a new order after validating all fields. */
    @FXML
    private void addOrder() {
        if (!validateForm()) return;

        String tableKey    = tableCombo.getValue();
        String menuKey     = menuCombo.getValue();
        int    quantity    = Integer.parseInt(quantityField.getText().trim());
        String status      = statusCombo.getValue();

        int tableId = tableKeyMap.get(tableKey);
        int itemId  = itemKeyMap.get(menuKey);
        int newId   = generateNextId();

        Order newOrder = new Order(newId, tableId, itemId, quantity, status);
        ordersList.add(newOrder);

        saveToFile();
        ordersTable.refresh();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Order added successfully.");
    }

    /** Updates the status of the selected order. */
    @FXML
    private void updateOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an order to update.");
            return;
        }
        if (!validateForm()) return;

        String tableKey = tableCombo.getValue();
        String menuKey  = menuCombo.getValue();
        int quantity    = Integer.parseInt(quantityField.getText().trim());
        String status   = statusCombo.getValue();

        // Find the actual object in the master list and update it
        for (Order o : ordersList) {
            if (o.getId() == selected.getId()) {
                o.setStatus(status);
                // Update quantity requires replacing the object (Order model has no setters for these)
                ordersList.set(ordersList.indexOf(o),
                    new Order(o.getId(), tableKeyMap.get(tableKey),
                              itemKeyMap.get(menuKey), quantity, status));
                break;
            }
        }

        saveToFile();
        ordersTable.refresh();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Order updated successfully.");
    }

    /** Deletes the selected order after confirmation. */
    @FXML
    private void deleteOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an order to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete Order #"
                + selected.getId() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        ordersList.remove(selected);
        saveToFile();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Order deleted successfully.");
    }

    /** Clears all form fields and deselects the table row. */
    @FXML
    private void clearForm() {
        tableCombo.setValue(null);
        menuCombo.setValue(null);
        quantityField.clear();
        statusCombo.setValue(STATUS_PENDING);
        billLabel.setText("Bill: $0.00");
        ordersTable.getSelectionModel().clearSelection();
    }

    // ─── Bill Calculation ────────────────────────────────────────────────────

    /**
     * Calculates the total bill for the selected table.
     * Sums: quantity × item_price for all non-cancelled orders on that table.
     */
    @FXML
    private void calculateBill() {
        String tableKey = tableCombo.getValue();
        if (tableKey == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a table first.");
            return;
        }

        int tableId = tableKeyMap.get(tableKey);

        double total = ordersList.stream()
            .filter(o -> o.getTableId() == tableId
                      && !o.getStatus().equals(STATUS_CANCELLED))
            .mapToDouble(o -> {
                double price = itemPriceMap.getOrDefault(o.getItemId(), 0.0);
                return price * o.getQuantity();
            })
            .sum();

        billLabel.setText(String.format("Bill: $%.2f", total));
    }

    // ─── Navigation ──────────────────────────────────────────────────────────

    @FXML
    private void goDashboard() {
        stopRefreshThread();
        navigateTo("/fxml/Dashboard.fxml");
    }

    @FXML
    private void goTables() {
        stopRefreshThread();
        navigateTo("/fxml/Tables.fxml");
    }

    @FXML
    private void goMenu() {
        stopRefreshThread();
        navigateTo("/fxml/Menu.fxml");
    }

    /** Generic navigation helper — same pattern used across all controllers. */
    private void navigateTo(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ordersTable.getScene().getWindow();
            stage.setScene(new Scene(root, 950, 620));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to load page.");
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /**
     * Validates all form fields before Add / Update.
     * @return true if all fields are valid, false otherwise.
     */
    private boolean validateForm() {
        String tableKey    = tableCombo.getValue();
        String menuKey     = menuCombo.getValue();
        String quantityTxt = quantityField.getText().trim();

        if (tableKey == null || menuKey == null || quantityTxt.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all fields.");
            return false;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityTxt);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Quantity must be a whole number.");
            return false;
        }

        if (quantity <= 0) {
            showAlert(Alert.AlertType.ERROR, "Quantity must be greater than zero.");
            return false;
        }
        return true;
    }

    /** Returns the next available order ID (max existing ID + 1). */
    private int generateNextId() {
        return ordersList.stream()
            .mapToInt(Order::getId)
            .max().orElse(0) + 1;
    }

    /** Fills the form fields from a selected Order row. */
    private void fillFormFromOrder(Order order) {
        // Reverse-lookup display string from tableId
        String tableDisplay = tableDisplayMap.getOrDefault(order.getTableId(), null);
        if (tableDisplay != null) tableCombo.setValue(tableDisplay);

        // Reverse-lookup display string from itemId
        String itemName = itemNameMap.getOrDefault(order.getItemId(), null);
        if (itemName != null) {
            double price = itemPriceMap.getOrDefault(order.getItemId(), 0.0);
            menuCombo.setValue(itemName + " - $" + price);
        }

        quantityField.setText(String.valueOf(order.getQuantity()));
        statusCombo.setValue(order.getStatus());

        // Auto-update bill label for the selected order's table
        if (tableDisplay != null) {
            tableCombo.setValue(tableDisplay);
            calculateBill();
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
