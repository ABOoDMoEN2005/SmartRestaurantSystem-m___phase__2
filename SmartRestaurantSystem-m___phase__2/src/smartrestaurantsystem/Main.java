/*
 * Name: Mohammed Hammouda
 * ID: 120230487
 * Name: Abd Al-Rahman Moen Hemaid
 * ID: 120240672
 * Main entry point for Smart Restaurant System
 */

package smartrestaurantsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(
            getClass().getResource("/fxml/login.fxml")
        );
        primaryStage.setTitle("Smart Restaurant System");
        primaryStage.setScene(new Scene(root, 500, 450));
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
