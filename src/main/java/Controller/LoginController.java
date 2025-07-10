package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.Label;
import Controller.UserSession;
import Model.DatabaseHelper;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private Label loginMessage;

    @FXML
    private void initialize() {
        // Forza la finestra a 350x350 e non resizable se siamo nella schermata di login
        javafx.application.Platform.runLater(() -> {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            forceLoginStageSize(stage);
        });
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (DatabaseHelper.checkLogin(username, password)) {
            UserSession.setUsername(username);
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/home.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setResizable(true); // Home resizable
                stage.setWidth(800);
                stage.setHeight(600);
                stage.setScene(new Scene(root));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            loginMessage.setText("Credenziali sbagliate!");
        }
    }

    @FXML
    private void goToRegister(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setWidth(800);
            stage.setHeight(600);
            stage.setResizable(false); // Register non resizable
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void forceLoginStageSize(Stage stage) {
        stage.setWidth(350);
        stage.setHeight(350);
        stage.setResizable(false);
    }
}