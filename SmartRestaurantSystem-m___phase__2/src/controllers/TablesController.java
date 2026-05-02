/*
 * Name: Abd Al-Rahman Moen Hemaid
 * ID: 120240672
 * Page: Tables Management Controller
 */

package controllers;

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
import models.RestaurantTable;
import utils.FileHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TablesController {


    @FXML private TableView<RestaurantTable>            tablesTableView;
    @FXML private TableColumn<RestaurantTable, Integer> idColumn;
    @FXML private TableColumn<RestaurantTable, Integer> tableNoColumn;
    @FXML private TableColumn<RestaurantTable, Integer> capacityColumn;
    @FXML private TableColumn<RestaurantTable, String>  statusColumn;

    @FXML private TextField        tableNumberField;
    @FXML private TextField        capacityField;
    @FXML private ComboBox<String> statusCombo;


    private static final String FILE_PATH        = "data/tables.txt";
    private static final String STATUS_AVAILABLE = "Available";
    private static final String STATUS_OCCUPIED  = "Occupied";


    private final ObservableList<RestaurantTable> tableList =
            FXCollections.observableArrayList();

    private final Map<Integer, String> tableStatusMap = new HashMap<>();


    @FXML
    public void initialize() {
        setupColumns();
        setupStatusCombo();
        loadFromFile();
        tablesTableView.setItems(tableList);
        listenForSelection();
    }

    private void setupColumns() {
        idColumn.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getId()).asObject());

        tableNoColumn.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getTableNumber()).asObject());

        capacityColumn.setCellValueFactory(cell ->
            new SimpleIntegerProperty(cell.getValue().getCapacity()).asObject());

        statusColumn.setCellValueFactory(cell ->
            new SimpleStringProperty(
                tableStatusMap.getOrDefault(cell.getValue().getId(), STATUS_AVAILABLE)
            ));
    }

    private void setupStatusCombo() {
        statusCombo.getItems().addAll(STATUS_AVAILABLE, STATUS_OCCUPIED);
        statusCombo.setValue(STATUS_AVAILABLE);
    }

    private void listenForSelection() {
        tablesTableView.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldVal, newVal) -> {
                if (newVal != null) fillForm(newVal);
            });
    }


    
    private void loadFromFile() {
        tableList.clear();
        tableStatusMap.clear();

        List<String> lines = FileHandler.readLines(FILE_PATH);
        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length < 3) continue;
            try {
                int id          = Integer.parseInt(parts[0].trim());
                int tableNumber = Integer.parseInt(parts[1].trim());
                int capacity    = Integer.parseInt(parts[2].trim());
                String status   = (parts.length >= 4) ? parts[3].trim() : STATUS_AVAILABLE;

                tableStatusMap.put(id, status);
                tableList.add(new RestaurantTable(id, tableNumber, capacity));
            } catch (NumberFormatException e) {
                System.err.println("Skipping malformed line: " + line);
            }
        }
    }

    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (RestaurantTable t : tableList) {
            String status = tableStatusMap.getOrDefault(t.getId(), STATUS_AVAILABLE);
            lines.add(t.getId() + "," + t.getTableNumber() + ","
                    + t.getCapacity() + "," + status);
        }
        FileHandler.writeLines(FILE_PATH, lines);
    }


    @FXML
    private void handleAdd() {
        if (!validateForm()) return;

        int tableNo  = Integer.parseInt(tableNumberField.getText().trim());
        int capacity = Integer.parseInt(capacityField.getText().trim());
        String status = statusCombo.getValue();

        if (isDuplicateTableNumber(tableNo, -1)) {
            showAlert(Alert.AlertType.ERROR, "Table number already exists.");
            return;
        }

        int newId = generateNextId();
        tableStatusMap.put(newId, status);
        tableList.add(new RestaurantTable(newId, tableNo, capacity));

        saveToFile();
        tablesTableView.refresh();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Table added successfully.");
    }

    @FXML
    private void handleUpdate() {
        RestaurantTable selected = tablesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a table to update.");
            return;
        }
        if (!validateForm()) return;

        int tableNo  = Integer.parseInt(tableNumberField.getText().trim());
        int capacity = Integer.parseInt(capacityField.getText().trim());
        String status = statusCombo.getValue();

        if (isDuplicateTableNumber(tableNo, selected.getId())) {
            showAlert(Alert.AlertType.ERROR, "Another table with this number already exists.");
            return;
        }

        selected.setTableNumber(tableNo);
        selected.setCapacity(capacity);
        tableStatusMap.put(selected.getId(), status);

        saveToFile();
        tablesTableView.refresh();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Table updated successfully.");
    }

    @FXML
    private void handleDelete() {
        RestaurantTable selected = tablesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a table to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete Table #"
                + selected.getTableNumber() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        tableStatusMap.remove(selected.getId());
        tableList.remove(selected);

        saveToFile();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Table deleted successfully.");
    }

    @FXML
    private void handleClear() {
        clearForm();
        tablesTableView.getSelectionModel().clearSelection();
    }


    @FXML
    private void goToDashboard() {
        navigateTo("/fxml/Dashboard.fxml");
    }

    @FXML
    private void goToMenu() {
        navigateTo("/fxml/Menu.fxml");
    }

    @FXML
    private void goToOrders() {
        navigateTo("/fxml/Orders.fxml");
    }

    private void navigateTo(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) tablesTableView.getScene().getWindow();
            stage.setScene(new Scene(root, 950, 620));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to load page.");
        }
    }


    private boolean validateForm() {
        String tableNoText  = tableNumberField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (tableNoText.isEmpty() || capacityText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all fields.");
            return false;
        }

        int tableNo, capacity;
        try {
            tableNo  = Integer.parseInt(tableNoText);
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Table Number and Capacity must be whole numbers.");
            return false;
        }

        if (tableNo <= 0) {
            showAlert(Alert.AlertType.ERROR, "Table Number must be greater than zero.");
            return false;
        }
        if (capacity <= 0) {
            showAlert(Alert.AlertType.ERROR, "Capacity must be greater than zero.");
            return false;
        }
        return true;
    }

    private boolean isDuplicateTableNumber(int tableNo, int excludeId) {
        return tableList.stream()
            .anyMatch(t -> t.getTableNumber() == tableNo && t.getId() != excludeId);
    }

    private int generateNextId() {
        return tableList.stream()
            .mapToInt(RestaurantTable::getId)
            .max().orElse(0) + 1;
    }

    private void fillForm(RestaurantTable table) {
        tableNumberField.setText(String.valueOf(table.getTableNumber()));
        capacityField.setText(String.valueOf(table.getCapacity()));
        statusCombo.setValue(tableStatusMap.getOrDefault(table.getId(), STATUS_AVAILABLE));
    }

    private void clearForm() {
        tableNumberField.clear();
        capacityField.clear();
        statusCombo.setValue(STATUS_AVAILABLE);
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
