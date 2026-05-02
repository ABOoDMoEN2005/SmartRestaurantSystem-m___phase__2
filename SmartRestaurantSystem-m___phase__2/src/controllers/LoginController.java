/*
 * Name: Mohammed Hammouda
 * ID: 120230487
 */


package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.User;
import utils.FileHandler;
import utils.MD5Util;
import java.util.List;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all fields.");
            return;
        }

        List<String> lines = FileHandler.readLines("data/users.txt");
        User foundUser = null;

        for (String line : lines) {
            User user = User.fromFileString(line);
            if (user.getEmail().equals(email)) {
                foundUser = user;
                break;
            }
        }

        if (foundUser == null) {
            showAlert(Alert.AlertType.ERROR, "No account found with this email.");
            return;
        }

        String hashedInput = MD5Util.encrypt(password);
        if (!foundUser.getPasswordHash().equals(hashedInput)) {
            showAlert(Alert.AlertType.ERROR, "Incorrect password.");
            return;
        }

        DashboardController.currentUserName = foundUser.getFirstName();

        try {
            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/Dashboard.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root, 950, 620));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToSignUp() {
        try {
            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/signup.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}