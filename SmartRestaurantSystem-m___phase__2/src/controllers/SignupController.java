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

public class SignupController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    private void handleSignUp() {
        String firstName = firstNameField.getText().trim();
        String lastName  = lastNameField.getText().trim();
        String email     = emailField.getText().trim();
        String password  = passwordField.getText().trim();
        String confirm   = confirmPasswordField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() ||
            email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill in all fields.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showAlert(Alert.AlertType.ERROR, "Please enter a valid email.");
            return;
        }

        if (!password.equals(confirm)) {
            showAlert(Alert.AlertType.ERROR, "Passwords do not match.");
            return;
        }

        List<String> lines = FileHandler.readLines("data/users.txt");
        for (String line : lines) {
            User existing = User.fromFileString(line);
            if (existing.getEmail().equals(email)) {
                showAlert(Alert.AlertType.ERROR, "Email already registered.");
                return;
            }
        }

        int newId = lines.size() + 1;
        String hashed = MD5Util.encrypt(password);
        User newUser = new User(newId, firstName, lastName, email, hashed);
        FileHandler.appendLine("data/users.txt", newUser.toFileString());

        showAlert(Alert.AlertType.INFORMATION, "Account created! Please login.");
        goToLogin();
    }

    @FXML
    private void goToLogin() {
        try {
            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/login.fxml"));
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