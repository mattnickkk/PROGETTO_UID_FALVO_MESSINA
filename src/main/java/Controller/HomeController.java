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
import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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
    private Button refreshButton; // Pulsante di refresh accanto a 'Partite nella zona'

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
        System.out.println("=== INIZIALIZZAZIONE HOME CONTROLLER ===");

        String username = UserSession.getUsername();
        if (username != null && homeUsernameLabel != null) {
            homeUsernameLabel.setText(username);
        }

        // Carica le partite della zona dell'utente
        loadPartiteInZona();

        // Aggiungi listener per il pulsante refresh se esiste
        if (refreshButton != null) {
            refreshButton.setOnAction(event -> handleRefresh());
        }

        System.out.println("=== INIZIALIZZAZIONE COMPLETATA ===");
    }

    @FXML
    private void handleRefresh() {
        System.out.println("=== REFRESH MANUALE ===");
        // Ricarica le partite (il database si occupa già di eliminare le scadute)
        loadPartiteInZona();
        System.out.println("=== REFRESH COMPLETATO ===");
    }

    private void loadPartiteInZona() {
        System.out.println("=== CARICAMENTO PARTITE ===");
        String username = UserSession.getUsername();
        if (username == null) {
            System.out.println("ERRORE: Username null");
            return;
        }

        // Ottieni la zona dell'utente
        String userZona = DatabaseHelper.getUserZona(username);
        if (userZona == null) {
            System.out.println("ERRORE: Zona utente null");
            return;
        }
        System.out.println("Zona utente: " + userZona);

        // Ottieni le partite della zona (solo future - l'Event Scheduler si occupa già di eliminare le scadute)
        List<Partita> partite = DatabaseHelper.getPartiteByZona(userZona);
        System.out.println("Partite trovate dal database: " + partite.size());

        // Pulisci il container
        partiteContainer.getChildren().clear();

        // Aggiungi indicatore di caricamento
        Label loadingLabel = new Label("Caricamento partite...");
        loadingLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-alignment: center;");
        partiteContainer.getChildren().add(loadingLabel);

        if (partite.isEmpty()) {
            // Se non ci sono partite, mostra un messaggio
            partiteContainer.getChildren().clear(); // Rimuovi il loading
            VBox noPartiteBox = new VBox();
            noPartiteBox.setAlignment(javafx.geometry.Pos.TOP_CENTER);
            noPartiteBox.setFillWidth(true);
            Label noPartiteLabel = new Label("Nessuna partita disponibile nella tua zona");
            noPartiteLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
            noPartiteLabel.setWrapText(true);
            noPartiteBox.getChildren().add(noPartiteLabel);
            partiteContainer.getChildren().add(noPartiteBox);
            System.out.println("Nessuna partita disponibile");
        } else {
            // Mostra le partite (caricamento asincrono per non bloccare l'UI)
            System.out.println("Caricando " + partite.size() + " partite...");

            // Rimuovi il loading e carica le prime 3 partite immediatamente
            partiteContainer.getChildren().clear();
            int initialLoad = Math.min(3, partite.size());
            for (int i = 0; i < initialLoad; i++) {
                VBox partitaCard = createPartitaCard(partite.get(i));
                partiteContainer.getChildren().add(partitaCard);
            }

            // Carica le restanti partite in background
            if (partite.size() > initialLoad) {
                javafx.application.Platform.runLater(() -> {
                    for (int i = initialLoad; i < partite.size(); i++) {
                        VBox partitaCard = createPartitaCard(partite.get(i));
                        partiteContainer.getChildren().add(partitaCard);
                    }
                    System.out.println("Tutte le partite caricate con successo");
                });
            } else {
                System.out.println("Partite caricate con successo");
            }
        }
        System.out.println("=== CARICAMENTO COMPLETATO ===");
    }

    private VBox createPartitaCard(Partita partita) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10; -fx-padding: 10;");

        // Rendi la card responsive (ottimizzato)
        card.setMinHeight(80);
        card.setPrefHeight(120);
        card.setMaxHeight(200);
        card.setFillWidth(true);
        card.setPrefWidth(0);

        // Disabilita il caching per velocizzare il rendering
        card.setCache(false);

        // Contenuto principale (sinistra)
        VBox leftContent = new VBox(3);
        leftContent.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        leftContent.setFillWidth(true);
        HBox.setHgrow(leftContent, Priority.ALWAYS);

        // Titolo con zona
        Label zonaLabel = new Label("📍 " + partita.getZona());
        zonaLabel.setStyle("-fx-text-fill: #ff512f; -fx-font-weight: bold; -fx-font-size: 12px;");
        zonaLabel.setWrapText(true);

        // Luogo
        Label luogoLabel = new Label("🏟️ " + partita.getLuogo());
        luogoLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");

        // Orario
        String orario = partita.getOrario().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        Label orarioLabel = new Label("🕐 " + orario);
        orarioLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");

        // Creatore
        Label creatoreLabel = new Label("👤 " + partita.getCreatoreUsername());
        creatoreLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 10px;");

        // Dettagli partita sulla stessa riga del creatore
        HBox dettagliBox = new HBox(15);
        dettagliBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label giocatoriLabel = new Label("👥 " + partita.getNumGiocatori());
        giocatoriLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");

        Label durataLabel = new Label("⏱️ " + partita.getDurata() + " min");
        durataLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");

        Label prezzoLabel = new Label("€" + partita.getPrezzoPerGiocatore());
        prezzoLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold; -fx-font-size: 11px;");

        dettagliBox.getChildren().addAll(creatoreLabel, giocatoriLabel, durataLabel, prezzoLabel);

        leftContent.getChildren().addAll(zonaLabel, luogoLabel, orarioLabel, dettagliBox);

        // Contenuto destro (counter e bottone)
        VBox rightContent = new VBox(8);
        rightContent.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        // Contatore prenotazioni
        int numPrenotazioniDB = DatabaseHelper.getNumPrenotazioni(partita.getId());
        Label prenotazioniLabel = new Label("📋 " + numPrenotazioniDB + " prenotati");
        prenotazioniLabel.setStyle("-fx-text-fill: #00c3ff; -fx-font-weight: bold; -fx-font-size: 11px;");

        // Bottone Prenotati
        Button prenotatiButton = new Button("Prenotati");
        prenotatiButton.setStyle("-fx-background-color: linear-gradient(to right, #00c3ff, #ffff1c); " +
                "-fx-background-radius: 8; -fx-text-fill: #232526; -fx-font-weight: bold; " +
                "-fx-font-size: 12px; -fx-cursor: hand;");
        prenotatiButton.setMinWidth(80);
        prenotatiButton.setPrefWidth(100);
        prenotatiButton.setMaxWidth(120);
        prenotatiButton.setMinHeight(25);
        prenotatiButton.setPrefHeight(30);
        prenotatiButton.setMaxHeight(35);

        // Verifica se l'utente è già prenotato
        String currentUsername = UserSession.getUsername();
        int currentUserId = DatabaseHelper.getUserId(currentUsername);
        boolean isPrenotato = DatabaseHelper.isUserPrenotato(currentUserId, partita.getId());

        if (isPrenotato) {
            prenotatiButton.setText("Annulla");
            prenotatiButton.setStyle("-fx-background-color: linear-gradient(to right, #ff512f, #dd2476); " +
                    "-fx-background-radius: 8; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-font-size: 12px; -fx-cursor: hand;");
        }

        rightContent.getChildren().addAll(prenotazioniLabel, prenotatiButton);

        // Layout principale con HBox per posizionare contenuto a sinistra e destra
        HBox mainLayout = new HBox(15);
        mainLayout.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        mainLayout.setFillHeight(true);

        // Region per spingere il contenuto destro il più a destra possibile
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        mainLayout.getChildren().addAll(leftContent, spacer, rightContent);

        // Label per il feedback della prenotazione
        Label feedbackLabel = new Label("");
        feedbackLabel.setStyle("-fx-text-fill: transparent; -fx-font-size: 10px; -fx-font-weight: bold; -fx-alignment: center;");
        feedbackLabel.setWrapText(true);
        feedbackLabel.setMaxWidth(Double.MAX_VALUE);

        // Evento click del bottone
        prenotatiButton.setOnAction(event -> handlePrenotazione(partita, prenotatiButton, prenotazioniLabel, feedbackLabel));

        card.getChildren().addAll(mainLayout, feedbackLabel);

        return card;
    }

    private void handlePrenotazione(Partita partita, Button prenotatiButton, Label prenotazioniLabel, Label feedbackLabel) {
        String currentUsername = UserSession.getUsername();
        if (currentUsername == null) {
            showFeedback(feedbackLabel, "Devi effettuare il login per prenotare", false);
            return;
        }

        int currentUserId = DatabaseHelper.getUserId(currentUsername);
        if (currentUserId == -1) {
            showFeedback(feedbackLabel, "Errore nel recupero dell'ID utente", false);
            return;
        }

        boolean isPrenotato = DatabaseHelper.isUserPrenotato(currentUserId, partita.getId());

        if (isPrenotato) {
            // Rimuovi prenotazione
            if (DatabaseHelper.removePrenotazione(currentUserId, partita.getId())) {
                prenotatiButton.setText("Prenotati");
                prenotatiButton.setStyle("-fx-background-color: linear-gradient(to right, #00c3ff, #ffff1c); " +
                        "-fx-background-radius: 8; -fx-text-fill: #232526; -fx-font-weight: bold; " +
                        "-fx-font-size: 12px; -fx-cursor: hand;");

                // Aggiorna il contatore dal database
                int newCount = DatabaseHelper.getNumPrenotazioni(partita.getId());
                partita.setNumPrenotazioni(newCount);
                prenotazioniLabel.setText("📋 " + newCount + " prenotati");

                showFeedback(feedbackLabel, "✅ Prenotazione annullata con successo!", true);
            } else {
                showFeedback(feedbackLabel, "❌ Errore nell'annullamento della prenotazione", false);
            }
        } else {
            // Aggiungi prenotazione
            if (DatabaseHelper.addPrenotazione(currentUserId, partita.getId())) {
                prenotatiButton.setText("Annulla");
                prenotatiButton.setStyle("-fx-background-color: linear-gradient(to right, #ff512f, #dd2476); " +
                        "-fx-background-radius: 8; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 12px; -fx-cursor: hand;");

                // Aggiorna il contatore dal database
                int newCount = DatabaseHelper.getNumPrenotazioni(partita.getId());
                partita.setNumPrenotazioni(newCount);
                prenotazioniLabel.setText("📋 " + newCount + " prenotati");

                showFeedback(feedbackLabel, "✅ Prenotazione confermata! Data: " +
                        partita.getOrario().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), true);
            } else {
                showFeedback(feedbackLabel, "❌ Errore nella prenotazione", false);
            }
        }
    }

    private void showFeedback(Label feedbackLabel, String message, boolean isSuccess) {
        feedbackLabel.setText(message);
        if (isSuccess) {
            feedbackLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 10px; -fx-font-weight: bold; -fx-alignment: center;");
        } else {
            feedbackLabel.setStyle("-fx-text-fill: #f44336; -fx-font-size: 10px; -fx-font-weight: bold; -fx-alignment: center;");
        }

        // Nascondi il messaggio dopo 3 secondi
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(3));
        pause.setOnFinished(event -> {
            feedbackLabel.setText("");
            feedbackLabel.setStyle("-fx-text-fill: transparent; -fx-font-size: 10px; -fx-font-weight: bold; -fx-alignment: center;");
        });
        pause.play();
    }

    // Metodo per fermare il timer quando si chiude l'applicazione (non più necessario)
    public void stopCleanupTimer() {
        // Non più necessario con l'Event Scheduler di MySQL
    }

    // Metodo chiamato quando il controller viene distrutto
    public void cleanup() {
        System.out.println("=== PULIZIA CONTROLLER HOME ===");
        // Non più necessario con l'Event Scheduler di MySQL
    }

    private void showAlert(AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

}