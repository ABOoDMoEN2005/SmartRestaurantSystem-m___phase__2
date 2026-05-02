/*
 * Name: Abd Al-Rahman Moen Hemaid
 * ID: 120240672
 * Page: Dashboard Controller
 */

package controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import utils.FileHandler;

import java.util.List;
import javafx.event.ActionEvent;
import javafx.scene.Node;

public class DashboardController {


    @FXML private Label welcomeLabel;
    @FXML private Label tablesCountLabel;
    @FXML private Label menuCountLabel;
    @FXML private Label ordersCountLabel;


    private static final String TABLES_FILE = "data/tables.txt";
    private static final String MENU_FILE   = "data/menuitems.txt";
    private static final String ORDERS_FILE = "data/orders.txt";

    
    public static String currentUserName = "";


    @FXML
    public void initialize() {
        setWelcomeMessage();
        loadStats();
    }

    private void setWelcomeMessage() {
        if (currentUserName != null && !currentUserName.isEmpty()) {
            welcomeLabel.setText("Welcome Back, " + currentUserName + "!");
        } else {
            welcomeLabel.setText("Welcome Back!");
        }
    }

    private void loadStats() {
        tablesCountLabel.setText(String.valueOf(countLines(TABLES_FILE)));
        menuCountLabel.setText(String.valueOf(countLines(MENU_FILE)));
        ordersCountLabel.setText(String.valueOf(countLines(ORDERS_FILE)));
    }

    private int countLines(String filePath) {
        List<String> lines = FileHandler.readLines(filePath);
        return lines.size();
    }


    @FXML
    private void goToTables() {
        navigateTo("/fxml/Tables.fxml");
    }

    @FXML
    private void goToMenu() {
        navigateTo("/fxml/Menu.fxml");
    }

    @FXML
    private void goToOrders() {
        navigateTo("/fxml/Orders.fxml");
    }

    @FXML
    private void handleLogout() {
        currentUserName = "";
        navigateTo("/fxml/login.fxml");
    }

    private void navigateTo(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 950, 620));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to load page.");
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
private void openOrders(ActionEvent event) throws IOException {
    Parent root = FXMLLoader.load(getClass().getResource("/fxml/Orders.fxml"));
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.setScene(new Scene(root));
    stage.show();
}

}
