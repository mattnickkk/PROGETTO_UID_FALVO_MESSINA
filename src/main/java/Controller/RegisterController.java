package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import Model.DatabaseHelper;

public class RegisterController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Label registerMessage;

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (!password.equals(confirmPassword)) {
            registerMessage.setText("Le password non coincidono!");
            return;
        }
        if (username.isEmpty() || password.isEmpty()) {
            registerMessage.setText("Tutti i campi sono obbligatori!");
            return;
        }
        if (DatabaseHelper.checkLogin(username, password)) {
            registerMessage.setText("Utente già esistente!");
            return;
        }
        if (DatabaseHelper.insertUser(username, password)) {
            registerMessage.setText("Registrazione avvenuta con successo!");
        } else {
            registerMessage.setText("Errore durante la registrazione!");
        }
    }

    @FXML
    private void goToLogin(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/Fxml/login.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}