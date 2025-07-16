package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import Model.DatabaseHelper;

import java.time.LocalDate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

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
    private ComboBox<String> zonaComboBox;
    @FXML
    private TextField nomeField;
    @FXML
    private TextField cognomeField;
    @FXML
    private DatePicker dataNascitaPicker;
    @FXML
    private TextField telefonoField;
    @FXML
    private ComboBox<String> ruoloComboBox;
    @FXML
    private ComboBox<String> piedeComboBox;
    @FXML
    private TextField emailField;

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String zona = zonaComboBox.getValue();
        String nome = nomeField.getText();
        String cognome = cognomeField.getText();
        LocalDate dataNascita = dataNascitaPicker.getValue();
        String telefono = telefonoField.getText();
        String ruolo = ruoloComboBox.getValue();
        String piede = piedeComboBox.getValue();
        String email = emailField.getText();

        if (!password.equals(confirmPassword)) {
            registerMessage.setText("Le password non coincidono!");
            return;
        }
        if (username.isEmpty() || password.isEmpty() || zona == null || zona.isEmpty() || nome.isEmpty() || cognome.isEmpty() || dataNascita == null || telefono.isEmpty() || ruolo == null || piede == null || email.isEmpty()) {
            registerMessage.setText("Tutti i campi sono obbligatori!");
            return;
        }
        if (DatabaseHelper.checkLogin(username, password)) {
            registerMessage.setText("Utente già esistente!");
            return;
        }
        // Cripta la password prima di salvarla
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String encryptedPassword = encoder.encode(password);
        if (DatabaseHelper.insertUser(username, encryptedPassword, zona, nome, cognome, java.sql.Date.valueOf(dataNascita), telefono, ruolo, piede, email)) {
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
            Controller.LoginController.forceLoginStageSize(stage);
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToRegister(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/Fxml/register.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setWidth(600);
            stage.setHeight(600);
            stage.setResizable(false);
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void initialize() {
        // Forza la finestra a 600x600 e non resizable se siamo nella schermata di registrazione
        javafx.application.Platform.runLater(() -> {
            javafx.stage.Stage stage = (javafx.stage.Stage) usernameField.getScene().getWindow();
            stage.setWidth(600);
            stage.setHeight(600);
            stage.setResizable(false);
        });
        zonaComboBox.getItems().addAll(
                "Agrigento", "Alessandria", "Ancona", "Aosta", "Arezzo", "Ascoli Piceno", "Asti", "Avellino", "Bari", "Barletta-Andria-Trani", "Belluno", "Benevento", "Bergamo", "Biella", "Bologna", "Bolzano", "Brescia", "Brindisi", "Cagliari", "Caltanissetta", "Campobasso", "Carbonia-Iglesias", "Caserta", "Catania", "Catanzaro", "Chieti", "Como", "Cosenza", "Cremona", "Crotone", "Cuneo", "Enna", "Fermo", "Ferrara", "Firenze", "Foggia", "Forlì-Cesena", "Frosinone", "Genova", "Gorizia", "Grosseto", "Imperia", "Isernia", "La Spezia", "L'Aquila", "Latina", "Lecce", "Lecco", "Livorno", "Lodi", "Lucca", "Macerata", "Mantova", "Massa-Carrara", "Matera", "Medio Campidano", "Messina", "Milano", "Modena", "Monza e della Brianza", "Napoli", "Novara", "Nuoro", "Ogliastra", "Olbia-Tempio", "Oristano", "Padova", "Palermo", "Parma", "Pavia", "Perugia", "Pesaro e Urbino", "Pescara", "Piacenza", "Pisa", "Pistoia", "Pordenone", "Potenza", "Prato", "Ragusa", "Ravenna", "Reggio Calabria", "Reggio Emilia", "Rieti", "Rimini", "Roma", "Rovigo", "Salerno", "Sassari", "Savona", "Siena", "Siracusa", "Sondrio", "Taranto", "Teramo", "Terni", "Torino", "Trapani", "Trento", "Treviso", "Trieste", "Udine", "Varese", "Venezia", "Verbano-Cusio-Ossola", "Vercelli", "Verona", "Vibo Valentia", "Vicenza", "Viterbo"
        );
        ruoloComboBox.getItems().addAll(
                "PORTIERE", "TERZINO", "DIFENSORE CENTRALE", "MEDIANO", "MEZZALA", "ALA", "PUNTA", "TREQUARTISTA"
        );
        piedeComboBox.getItems().addAll(
                "DESTRO", "SINISTRO", "AMBIDESTRO"
        );
    }
}