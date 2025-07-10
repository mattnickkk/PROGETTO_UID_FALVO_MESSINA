package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import Model.DatabaseHelper;
import javafx.scene.control.ButtonType;

public class ProfileController implements Initializable {
    @FXML
    private AnchorPane baseProfilo;
    @FXML
    private Button Profilebuttonhome;

    @FXML
    private Button Profilebuttonmatch;

    @FXML
    private Button Profilebuttonprofile;

    @FXML
    private Label benvenutoLabel;

    @FXML
    private Button logoutButton;

    @FXML
    private VBox boxAnagrafica;
    @FXML
    private HBox hboxCentrale;
    @FXML
    private VBox colonnaDestra;
    @FXML
    private ImageView profileImageView;
    @FXML
    private Label nomeCognomeLabel;
    @FXML
    private Label telefonoLabel;
    @FXML
    private Label dataNascitaLabel;
    @FXML
    private Label ruoloLabel;
    @FXML
    private Label piedeLabel;
    @FXML
    private Label zonaLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label dataIscrizioneLabel;
    @FXML
    private Button deleteAccountButton;

    @FXML
    void showprofile(ActionEvent event) {
        System.out.println("SI GIA NTRO PROFILE MINCHIU");

    }

    public void showhome(ActionEvent actionEvent) {
        try {
            AnchorPane profilePane = FXMLLoader.load(getClass().getResource("/Fxml/home.fxml"));

            // Bind della dimensione alla root corrente (base)
            profilePane.prefWidthProperty().bind(baseProfilo.widthProperty());
            profilePane.prefHeightProperty().bind(baseProfilo.heightProperty());

            baseProfilo.getChildren().setAll(profilePane);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nel caricamento home.fxml");
        }
    }

    public void showCreateMatch(ActionEvent actionEvent) {
        try {
            AnchorPane createMatchPane = FXMLLoader.load(getClass().getResource("/Fxml/create-match.fxml"));

            // Bind della dimensione alla root corrente (base)
            createMatchPane.prefWidthProperty().bind(baseProfilo.widthProperty());
            createMatchPane.prefHeightProperty().bind(baseProfilo.heightProperty());

            baseProfilo.getChildren().setAll(createMatchPane);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nel caricamento create-match.fxml");
        }
    }

    @FXML
    public void handleLogout(ActionEvent actionEvent) {
        try {
            // Clear user session
            UserSession.setUsername(null);

            // Navigate back to login page using Stage and Scene
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            Controller.LoginController.forceLoginStageSize(stage);
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nel caricamento login.fxml");
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String username = UserSession.getUsername();
        if (username != null && benvenutoLabel != null) {
            benvenutoLabel.setText("Benvenuto, " + username);
        }
        // Popola dati anagrafici
        DatabaseHelper.User user = DatabaseHelper.getUserByUsername(username);
        if (user != null) {
            nomeCognomeLabel.setText(user.nome + " " + user.cognome);
            emailLabel.setText(user.email);
            dataIscrizioneLabel.setText(user.dataIscrizione != null ? user.dataIscrizione.toString() : "");
            telefonoLabel.setText(user.telefono);
            dataNascitaLabel.setText(user.dataNascita != null ? user.dataNascita.toString() : "");
            ruoloLabel.setText(user.ruolo);
            piedeLabel.setText(user.piedePreferito);
            zonaLabel.setText(user.zona);
            profileImageView.setImage(new Image(getClass().getResourceAsStream("/Icons/user-account-home.png")));
        }
        hboxCentrale.widthProperty().addListener((obs, oldVal, newVal) -> {
            double half = newVal.doubleValue() / 2.0 - 10; // 10 = metà dello spacing
            boxAnagrafica.setPrefWidth(half);
            colonnaDestra.setPrefWidth(half);
        });
        deleteAccountButton.setOnAction(event -> showDeleteAccountDialog());
    }

    private void showDeleteAccountDialog() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma eliminazione account");
        alert.setHeaderText(null);
        alert.setContentText("Sei sicuro di voler eliminare definitivamente il tuo account? Questa azione è irreversibile.");
        alert.getDialogPane().setStyle("-fx-background-color: rgba(30,30,30,0.98); -fx-background-radius: 18; -fx-border-radius: 18; -fx-border-color: #ff512f; -fx-border-width: 2px;");
        alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
        alert.getDialogPane().lookup(".label").setStyle("-fx-text-fill: white;");
        alert.getDialogPane().getScene().getWindow().sizeToScene();
        ButtonType elimina = new ButtonType("Elimina", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(elimina, annulla);
        ((Button) alert.getDialogPane().lookupButton(elimina)).setStyle("-fx-background-color: linear-gradient(to right, #ff512f, #dd2476); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-cursor: hand;");
        ((Button) alert.getDialogPane().lookupButton(annulla)).setStyle("-fx-background-color: #232526; -fx-text-fill: white; -fx-background-radius: 12; -fx-cursor: hand;");
        alert.showAndWait().ifPresent(response -> {
            if (response == elimina) {
                eliminaAccount();
            }
        });
    }

    private void eliminaAccount() {
        String username = UserSession.getUsername();
        if (username != null) {
            Model.DatabaseHelper.deleteUserByUsername(username);
            UserSession.setUsername(null);
            // Torna al login
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/login.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) baseProfilo.getScene().getWindow();
                Controller.LoginController.forceLoginStageSize(stage);
                stage.setScene(new Scene(root));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
