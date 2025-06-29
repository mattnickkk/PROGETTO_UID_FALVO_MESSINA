package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.Label;
import Controller.UserSession;
import javafx.fxml.Initializable;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.ScrollPane;
import java.util.List;
import Model.Partita;
import Model.DatabaseHelper;

public class HomeController implements Initializable {

    public Button Homebuttonprofile;
    @FXML
    private AnchorPane base;

    @FXML
    private Button buttonhome;

    @FXML
    private Button buttonmatch;

    @FXML
    private Label homeUsernameLabel;

    @FXML
    private VBox partiteContainer;

    @FXML
    void showprofile(ActionEvent event) {
        System.out.println("Button Profilo Cliccato Sono entrato nella funzione");
        try {
            AnchorPane profilePane = FXMLLoader.load(getClass().getResource("/Fxml/profile.fxml"));

            // Bind della dimensione alla root corrente (base)
            profilePane.prefWidthProperty().bind(base.widthProperty());
            profilePane.prefHeightProperty().bind(base.heightProperty());

            base.getChildren().setAll(profilePane);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nel caricamento profile.fxml");
        }
    }

    @FXML
    void showmatch(ActionEvent event) {
        System.out.println("Button Match Cliccato - Vado alla schermata creazione partita");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/create-match.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Mantieni le dimensioni attuali della finestra
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            stage.setScene(new Scene(root));

            // Ripristina le dimensioni
            stage.setWidth(currentWidth);
            stage.setHeight(currentHeight);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nel caricamento create-match.fxml");
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String username = UserSession.getUsername();
        if (username != null && homeUsernameLabel != null) {
            homeUsernameLabel.setText(username);
        }

        // Carica le partite della zona dell'utente
        loadPartiteInZona();
    }

    private void loadPartiteInZona() {
        String username = UserSession.getUsername();
        if (username == null) return;

        // Ottieni la zona dell'utente
        String userZona = DatabaseHelper.getUserZona(username);
        if (userZona == null) return;

        // Ottieni le partite della zona
        List<Partita> partite = DatabaseHelper.getPartiteByZona(userZona);

        // Pulisci il container
        partiteContainer.getChildren().clear();

        if (partite.isEmpty()) {
            // Se non ci sono partite, mostra un messaggio
            Label noPartiteLabel = new Label("Nessuna partita disponibile nella tua zona");
            noPartiteLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-alignment: center;");
            noPartiteLabel.setWrapText(true);
            partiteContainer.getChildren().add(noPartiteLabel);
        } else {
            // Mostra le partite
            for (Partita partita : partite) {
                VBox partitaCard = createPartitaCard(partita);
                partiteContainer.getChildren().add(partitaCard);
            }
        }
    }

    private VBox createPartitaCard(Partita partita) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10; -fx-padding: 10;");

        // Titolo con zona
        Label zonaLabel = new Label("📍 " + partita.getZona());
        zonaLabel.setStyle("-fx-text-fill: #ff512f; -fx-font-weight: bold; -fx-font-size: 12px;");

        // Luogo
        Label luogoLabel = new Label("🏟️ " + partita.getLuogo());
        luogoLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");

        // Orario
        String orario = partita.getOrario().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        Label orarioLabel = new Label("🕐 " + orario);
        orarioLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");

        // Dettagli partita
        HBox dettagliBox = new HBox(15);
        dettagliBox.setAlignment(javafx.geometry.Pos.CENTER);

        Label giocatoriLabel = new Label("👥 " + partita.getNumGiocatori());
        giocatoriLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");

        Label durataLabel = new Label("⏱️ " + partita.getDurata() + " min");
        durataLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");

        Label prezzoLabel = new Label("€" + partita.getPrezzoPerGiocatore());
        prezzoLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold; -fx-font-size: 11px;");

        dettagliBox.getChildren().addAll(giocatoriLabel, durataLabel, prezzoLabel);

        // Creatore
        Label creatoreLabel = new Label("👤 " + partita.getCreatoreUsername());
        creatoreLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 10px;");

        card.getChildren().addAll(zonaLabel, luogoLabel, orarioLabel, dettagliBox, creatoreLabel);

        return card;
    }

}