package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Node;
import Model.DatabaseHelper;
import Model.Partita;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CreateMatchController {
    @FXML
    private ComboBox<String> zonaComboBox;
    @FXML
    private TextField numGiocatoriField;
    @FXML
    private TextField durataField;
    @FXML
    private DatePicker dataPicker;
    @FXML
    private ComboBox<String> oraComboBox;
    @FXML
    private ComboBox<String> minutiComboBox;
    @FXML
    private TextField luogoField;
    @FXML
    private TextField prezzoField;
    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        // Popola la ComboBox delle zone con le province italiane
        zonaComboBox.getItems().addAll(
                "Agrigento", "Alessandria", "Ancona", "Aosta", "Arezzo", "Ascoli Piceno", "Asti", "Avellino", "Bari", "Barletta-Andria-Trani", "Belluno", "Benevento", "Bergamo", "Biella", "Bologna", "Bolzano", "Brescia", "Brindisi", "Cagliari", "Caltanissetta", "Campobasso", "Carbonia-Iglesias", "Caserta", "Catania", "Catanzaro", "Chieti", "Como", "Cosenza", "Cremona", "Crotone", "Cuneo", "Enna", "Fermo", "Ferrara", "Firenze", "Foggia", "Forlì-Cesena", "Frosinone", "Genova", "Gorizia", "Grosseto", "Imperia", "Isernia", "La Spezia", "L'Aquila", "Latina", "Lecce", "Lecco", "Livorno", "Lodi", "Lucca", "Macerata", "Mantova", "Massa-Carrara", "Matera", "Medio Campidano", "Messina", "Milano", "Modena", "Monza e della Brianza", "Napoli", "Novara", "Nuoro", "Ogliastra", "Olbia-Tempio", "Oristano", "Padova", "Palermo", "Parma", "Pavia", "Perugia", "Pesaro e Urbino", "Pescara", "Piacenza", "Pisa", "Pistoia", "Pordenone", "Potenza", "Prato", "Ragusa", "Ravenna", "Reggio Calabria", "Reggio Emilia", "Rieti", "Rimini", "Roma", "Rovigo", "Salerno", "Sassari", "Savona", "Siena", "Siracusa", "Sondrio", "Taranto", "Teramo", "Terni", "Torino", "Trapani", "Trento", "Treviso", "Trieste", "Udine", "Varese", "Venezia", "Verbano-Cusio-Ossola", "Vercelli", "Verona", "Vibo Valentia", "Vicenza", "Viterbo"
        );

        // Popola le ComboBox per ora e minuti
        for (int i = 0; i < 24; i++) {
            oraComboBox.getItems().add(String.format("%02d", i));
        }
        for (int i = 0; i < 60; i++) {
            minutiComboBox.getItems().add(String.format("%02d", i));
        }

        // Imposta la data di oggi come default
        dataPicker.setValue(LocalDate.now());
    }

    @FXML
    private void handleCreateMatch(ActionEvent event) {
        // Validazione dei campi
        if (!validateFields()) {
            return;
        }

        try {
            // Recupera i valori dai campi
            String zona = zonaComboBox.getValue();
            int numGiocatori = Integer.parseInt(numGiocatoriField.getText());
            int durata = Integer.parseInt(durataField.getText());

            LocalDate data = dataPicker.getValue();
            LocalTime ora = LocalTime.of(
                    Integer.parseInt(oraComboBox.getValue()),
                    Integer.parseInt(minutiComboBox.getValue())
            );
            LocalDateTime orario = LocalDateTime.of(data, ora);

            String luogo = luogoField.getText();
            BigDecimal prezzo = new BigDecimal(prezzoField.getText());

            // Ottieni l'ID dell'utente corrente
            String username = UserSession.getUsername();
            int creatoreId = DatabaseHelper.getUserId(username);

            if (creatoreId == -1) {
                messageLabel.setText("Errore: utente non trovato!");
                return;
            }

            // Crea l'oggetto Partita
            Partita partita = new Partita(zona, numGiocatori, durata, orario, luogo, prezzo, creatoreId);

            // Inserisci la partita nel database e prenota automaticamente il creatore
            int partitaId = DatabaseHelper.insertPartita(partita);
            if (partitaId > 0) {
                DatabaseHelper.addPrenotazione(creatoreId, partitaId);
                // Pulisci le partite scadute prima di mostrare il messaggio di successo
                int partiteEliminate = DatabaseHelper.cleanExpiredPartite();
                if (partiteEliminate > 0) {
                    System.out.println("Creazione partita: Eliminate " + partiteEliminate + " partite scadute");
                }

                messageLabel.setText("✅ Partita creata con successo!");
                messageLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 16px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 10;");

                // Pulisci i campi
                clearFields();

                // Torna alla home dopo 3 secondi
                new Thread(() -> {
                    try {
                        Thread.sleep(3000);
                        javafx.application.Platform.runLater(() -> goToHome(event));
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            } else {
                messageLabel.setText("❌ Errore durante la creazione della partita!");
                messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 16px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 10;");
            }

        } catch (NumberFormatException e) {
            messageLabel.setText("Errore: inserisci valori numerici validi!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b;");
        } catch (Exception e) {
            messageLabel.setText("Errore: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: #ff4b2b;");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        goToHome(event);
    }

    @FXML
    private void goToHome(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/home.fxml"));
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
        }
    }

    @FXML
    private void goToProfile(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/profile.fxml"));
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
        }
    }

    @FXML
    private void goToCreateMatch(ActionEvent event) {
        // Rimane nella stessa schermata, quindi non fa nulla
        // Oppure puoi pulire i campi se vuoi
        clearFields();
    }

    private boolean validateFields() {
        if (zonaComboBox.getValue() == null || zonaComboBox.getValue().isEmpty()) {
            messageLabel.setText("❌ Seleziona una zona!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }
        if (numGiocatoriField.getText().isEmpty()) {
            messageLabel.setText("❌ Inserisci il numero di giocatori!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }
        if (durataField.getText().isEmpty()) {
            messageLabel.setText("❌ Inserisci la durata!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }
        if (dataPicker.getValue() == null) {
            messageLabel.setText("❌ Seleziona una data!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }
        if (oraComboBox.getValue() == null || minutiComboBox.getValue() == null) {
            messageLabel.setText("❌ Seleziona orario!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }
        if (luogoField.getText().isEmpty()) {
            messageLabel.setText("❌ Inserisci il luogo!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }
        if (prezzoField.getText().isEmpty()) {
            messageLabel.setText("❌ Inserisci il prezzo!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }

        // Validazione numerica
        try {
            int numGiocatori = Integer.parseInt(numGiocatoriField.getText());
            if (numGiocatori <= 0 || numGiocatori > 22) {
                messageLabel.setText("❌ Numero giocatori deve essere tra 1 e 22!");
                messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
                return false;
            }
        } catch (NumberFormatException e) {
            messageLabel.setText("❌ Numero giocatori deve essere un numero!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }

        try {
            int durata = Integer.parseInt(durataField.getText());
            if (durata <= 0 || durata > 180) {
                messageLabel.setText("❌ Durata deve essere tra 1 e 180 minuti!");
                messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
                return false;
            }
        } catch (NumberFormatException e) {
            messageLabel.setText("❌ Durata deve essere un numero!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }

        try {
            BigDecimal prezzo = new BigDecimal(prezzoField.getText());
            if (prezzo.compareTo(BigDecimal.ZERO) <= 0) {
                messageLabel.setText("❌ Prezzo deve essere maggiore di 0!");
                messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
                return false;
            }
        } catch (NumberFormatException e) {
            messageLabel.setText("❌ Prezzo deve essere un numero valido!");
            messageLabel.setStyle("-fx-text-fill: #ff4b2b; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
            return false;
        }

        return true;
    }

    private void clearFields() {
        zonaComboBox.setValue(null);
        numGiocatoriField.clear();
        durataField.clear();
        dataPicker.setValue(LocalDate.now());
        oraComboBox.setValue(null);
        minutiComboBox.setValue(null);
        luogoField.clear();
        prezzoField.clear();
    }
} 