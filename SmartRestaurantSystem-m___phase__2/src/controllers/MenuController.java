/*
 * Name: Abd Al-Rahman Moen Hemaid
 * ID: 120240672
 * Page: Menu Management Controller
 */
package controllers;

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
import utils.FileHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MenuController {

    @FXML
    private TableView<MenuItem> menuTableView;
    @FXML
    private TableColumn<MenuItem, Integer> idColumn;
    @FXML
    private TableColumn<MenuItem, String> nameColumn;
    @FXML
    private TableColumn<MenuItem, Double> priceColumn;
    @FXML
    private TableColumn<MenuItem, String> categoryColumn;

    @FXML
    private TextField nameField;
    @FXML
    private TextField priceField;
    @FXML
    private ComboBox<String> categoryCombo;
    @FXML
    private ComboBox<String> filterCombo;

    private static final String FILE_PATH = "data/menuitems.txt";
    private static final String ALL_CATEGORY = "All";
 private static final List<String> CATEGORIES = Arrays.asList("Drinks", "Meals", "Desserts");
    //private static final List<String> CATEGORIES = List.of("Drinks", "Meals", "Desserts");

    private final ObservableList<MenuItem> menuList
            = FXCollections.observableArrayList();

    private final ObservableList<MenuItem> filteredList
            = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        setupCombos();
        loadFromFile();
        menuTableView.setItems(filteredList);
        listenForSelection();
    }

    private void setupColumns() {
        idColumn.setCellValueFactory(cell
                -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());

        nameColumn.setCellValueFactory(cell
                -> new SimpleStringProperty(cell.getValue().getName()));

        priceColumn.setCellValueFactory(cell
                -> new SimpleDoubleProperty(cell.getValue().getPrice()).asObject());

        categoryColumn.setCellValueFactory(cell
                -> new SimpleStringProperty(cell.getValue().getCategory()));
    }

    private void setupCombos() {
        categoryCombo.getItems().addAll(CATEGORIES);
        categoryCombo.setValue("Meals");

        filterCombo.getItems().add(ALL_CATEGORY);
        filterCombo.getItems().addAll(CATEGORIES);
        filterCombo.setValue(ALL_CATEGORY);
    }

    private void listenForSelection() {
        menuTableView.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        fillForm(newVal);
                    }
                });
    }

    private void loadFromFile() {
        menuList.clear();
        List<String> lines = FileHandler.readLines(FILE_PATH);
        for (String line : lines) {
            try {
                menuList.add(MenuItem.fromFileString(line));
            } catch (Exception e) {
                System.err.println("Skipping malformed line: " + line);
            }
        }
        applyFilter();
    }

    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (MenuItem item : menuList) {
            lines.add(item.toFileString());
        }
        FileHandler.writeLines(FILE_PATH, lines);
    }

    @FXML
    public void applyFilter() {
        String selected = filterCombo.getValue();
        filteredList.clear();

        if (selected == null || selected.equals(ALL_CATEGORY)) {
            filteredList.addAll(menuList);
        } else {
            menuList.stream()
                    .filter(item -> item.getCategory().equalsIgnoreCase(selected))
                    .forEach(filteredList::add);
        }
    }

    @FXML
    private void handleAdd() {
        if (!validateForm()) {
            return;
        }

        String name = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        String category = categoryCombo.getValue();

        menuList.add(new MenuItem(generateNextId(), name, price, category));

        saveToFile();
        applyFilter();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Menu item added successfully.");
    }

    @FXML
    private void handleUpdate() {
        MenuItem selected = menuTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an item to update.");
            return;
        }
        if (!validateForm()) {
            return;
        }

        MenuItem actual = findById(selected.getId());
        if (actual == null) {
            return;
        }

        actual.setName(nameField.getText().trim());
        actual.setPrice(Double.parseDouble(priceField.getText().trim()));
        actual.setCategory(categoryCombo.getValue());

        saveToFile();
        applyFilter();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Menu item updated successfully.");
    }

    @FXML
    private void handleDelete() {
        MenuItem selected = menuTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Please select an item to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete \""
                + selected.getName() + "\"?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        menuList.removeIf(item -> item.getId() == selected.getId());

        saveToFile();
        applyFilter();
        clearForm();
        showAlert(Alert.AlertType.INFORMATION, "Menu item deleted successfully.");
    }

    @FXML
    private void handleClear() {
        clearForm();
        menuTableView.getSelectionModel().clearSelection();
    }

    @FXML
    private void goToDashboard() {
        navigateTo("/fxml/Dashboard.fxml");
    }

    @FXML
    private void goToTables() {
        navigateTo("/fxml/Tables.fxml");
    }

    @FXML
    private void goToOrders() {
        navigateTo("/fxml/Orders.fxml");
    }

    private void navigateTo(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) menuTableView.getScene().getWindow();
            stage.setScene(new Scene(root, 950, 620));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to load page.");
        }
    }

    private boolean validateForm() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String category = categoryCombo.getValue();

        if (name.isEmpty() || priceText.isEmpty() || category == null) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all fields.");
            return false;
        }
        if (name.length() < 2) {
            showAlert(Alert.AlertType.ERROR, "Item name must be at least 2 characters.");
            return false;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Price must be a valid number (e.g. 12.50).");
            return false;
        }

        if (price <= 0) {
            showAlert(Alert.AlertType.ERROR, "Price must be greater than zero.");
            return false;
        }
        return true;
    }

    private int generateNextId() {
        return menuList.stream()
                .mapToInt(MenuItem::getId)
                .max().orElse(0) + 1;
    }

    private MenuItem findById(int id) {
        return menuList.stream()
                .filter(item -> item.getId() == id)
                .findFirst().orElse(null);
    }

    private void fillForm(MenuItem item) {
        nameField.setText(item.getName());
        priceField.setText(String.valueOf(item.getPrice()));
        categoryCombo.setValue(item.getCategory());
    }

    private void clearForm() {
        nameField.clear();
        priceField.clear();
        categoryCombo.setValue("Meals");
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
