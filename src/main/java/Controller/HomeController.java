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
import javafx.scene.layout.GridPane;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;
import javafx.beans.binding.Bindings;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.Map;
import java.util.HashMap;
import javafx.scene.layout.StackPane;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ButtonType;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.TextField;
import javafx.scene.paint.Paint;
import javafx.scene.control.ComboBox;

public class  HomeController implements Initializable {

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
    private VBox calendarioContainer; // Da aggiungere in home.fxml come placeholder per il calendario

    @FXML
    private HBox mainCardsHBox;
    @FXML
    private VBox calendarioCard;
    @FXML
    private VBox partiteCard;

    @FXML
    private Label cambiaZonaLabel;

    private LocalDate calendarioCurrentDate = LocalDate.now(); // Stato del mese visualizzato

    // Mappa che associa LocalDate a lista di partite prenotate in quel giorno
    private Map<LocalDate, List<Partita>> partitePrenotatePerGiorno = new HashMap<>();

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

        // Collega evento click alla label Cambiala! sopra la card partite nella zona
        if (cambiaZonaLabel != null) {
            cambiaZonaLabel.setOnMouseClicked((MouseEvent e) -> showCambiaZonaPopup());
        }

        String username = UserSession.getUsername();
        if (username != null && homeUsernameLabel != null) {
            homeUsernameLabel.setText(username);
        }

        // Limita la larghezza delle due card a metà della schermata home
        if (mainCardsHBox != null && calendarioCard != null && partiteCard != null) {
            calendarioCard.maxWidthProperty().bind(mainCardsHBox.widthProperty().multiply(0.491));
            partiteCard.maxWidthProperty().bind(mainCardsHBox.widthProperty().multiply(0.509));
            VBox.setVgrow(mainCardsHBox, Priority.ALWAYS);
            VBox.setVgrow(calendarioCard, Priority.ALWAYS);
            VBox.setVgrow(partiteCard, Priority.ALWAYS);
            // Rimuovo qualsiasi vincolo di maxHeight
            calendarioCard.maxHeightProperty().unbind();
            calendarioCard.setMaxHeight(Double.MAX_VALUE);
            partiteCard.maxHeightProperty().unbind();
            partiteCard.setMaxHeight(Double.MAX_VALUE);
        }

        // Carica le partite della zona dell'utente
        loadPartiteInZona();

        // Carica le partite prenotate dell'utente e popola la mappa
        loadPartitePrenotatePerGiorno();

        // Aggiungi listener per il pulsante refresh se esiste
        if (refreshButton != null) {
            refreshButton.setOnAction(event -> handleRefresh());
        }

        // Inizializza il calendario mensile responsive con header mese/anno e navigazione
        if (calendarioContainer != null) {
            renderCalendarioWithHeader();
        }

        System.out.println("=== INIZIALIZZAZIONE COMPLETATA ===");
    }

    private void renderCalendarioWithHeader() {
        calendarioContainer.getChildren().clear();
        // Label mese/anno centrata senza limiti di larghezza
        Label monthLabel = new Label(getMonthYearString(calendarioCurrentDate));
        monthLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        monthLabel.setAlignment(Pos.CENTER);
        HBox monthBox = new HBox(monthLabel);
        monthBox.setAlignment(Pos.CENTER);
        monthBox.setStyle("-fx-padding: 0 0 10 0;");

        // Header con bottoni più esterni
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER);
        header.setSpacing(0);
        header.setStyle("-fx-padding: 0 0 10 0;");
        Button prevBtn = new Button("◀");
        Button nextBtn = new Button("▶");
        prevBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-text-fill: #00c3ff; -fx-cursor: hand;");
        nextBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-text-fill: #00c3ff; -fx-cursor: hand;");
        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        header.getChildren().addAll(prevBtn, leftSpacer, monthLabel, rightSpacer, nextBtn);
        // Azioni pulsanti
        prevBtn.setOnAction(e -> {
            calendarioCurrentDate = calendarioCurrentDate.minusMonths(1);
            renderCalendarioWithHeader();
        });
        nextBtn.setOnAction(e -> {
            calendarioCurrentDate = calendarioCurrentDate.plusMonths(1);
            renderCalendarioWithHeader();
        });
        // Calendario vero e proprio
        GridPane calendarGrid = createMonthlyCalendar(calendarioCurrentDate);
        VBox.setVgrow(calendarGrid, Priority.ALWAYS);
        // Prima la label mese/anno centrata, poi l'header con i bottoni più esterni, poi il calendario
        calendarioContainer.getChildren().addAll(monthBox, header, calendarGrid);
    }

    private String getMonthYearString(LocalDate date) {
        String nomeMese = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
        nomeMese = nomeMese.substring(0, 1).toUpperCase() + nomeMese.substring(1); // Maiuscola iniziale
        return nomeMese + " " + date.getYear();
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
            noPartiteBox.setAlignment(javafx.geometry.Pos.CENTER);
            noPartiteBox.setFillWidth(true);
            Label noPartiteLabel = new Label("Nessuna partita disponibile nella tua zona");
            noPartiteLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-alignment: center;");
            noPartiteLabel.setWrapText(true);
            noPartiteLabel.setMaxWidth(Double.MAX_VALUE);
            noPartiteBox.getChildren().add(noPartiteLabel);
            partiteContainer.setAlignment(javafx.geometry.Pos.CENTER); // Allinea tutto il contenuto al centro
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

        // === BOTTONE ELIMINA SOLO PER ORGANIZZATORE ===
        if (currentUsername != null && currentUsername.equals(partita.getCreatoreUsername())) {
            Button eliminaButton = new Button("Elimina");
            eliminaButton.setStyle("-fx-background-color: #ff4b2b; -fx-background-radius: 8; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 4 0 4 0; margin-top: 6px;");
            eliminaButton.setMinWidth(80);
            eliminaButton.setPrefWidth(100);
            eliminaButton.setMaxWidth(120);
            eliminaButton.setMinHeight(25);
            eliminaButton.setPrefHeight(30);
            eliminaButton.setMaxHeight(35);
            eliminaButton.setOnAction(event -> {
                boolean conferma = showConfermaEliminazione();
                if (conferma) {
                    boolean deleted = Model.DatabaseHelper.deletePartita(partita.getId());
                    if (deleted) {
                        showFeedback(new Label(), "Partita eliminata con successo", true);
                        loadPartiteInZona();
                    } else {
                        showFeedback(new Label(), "Errore nell'eliminazione della partita", false);
                    }
                }
            });
            rightContent.getChildren().add(eliminaButton);
        }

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

                // AGGIUNTA: aggiorna la mappa e refresha il calendario
                loadPartitePrenotatePerGiorno();
                renderCalendarioWithHeader();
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

                // AGGIUNTA: aggiorna la mappa e refresha il calendario
                loadPartitePrenotatePerGiorno();
                renderCalendarioWithHeader();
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

    /**
     * Crea un calendario mensile responsive per il mese di una data specifica.
     * @param date Data di riferimento (mese/anno)
     * @return GridPane con il calendario
     */
    private GridPane createMonthlyCalendar(LocalDate date) {
        YearMonth yearMonth = YearMonth.of(date.getYear(), date.getMonth());
        LocalDate firstOfMonth = yearMonth.atDay(1);
        int daysInMonth = yearMonth.lengthOfMonth();
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // 1=Lunedì, 7=Domenica

        GridPane calendarGrid = new GridPane();
        calendarGrid.setGridLinesVisible(true);
        calendarGrid.setStyle("-fx-background-color: transparent;");
        calendarGrid.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        calendarGrid.setPrefSize(0, 0);
        calendarGrid.prefWidthProperty().bind(calendarioContainer.widthProperty());
        calendarGrid.prefHeightProperty().bind(calendarioContainer.heightProperty());

        // Colonne (7 giorni)
        for (int i = 0; i < 7; i++) {
            ColumnConstraints colConst = new ColumnConstraints();
            colConst.setPercentWidth(100.0 / 7);
            colConst.setHgrow(Priority.ALWAYS);
            calendarGrid.getColumnConstraints().add(colConst);
        }
        // Righe (1 per i nomi dei giorni + max 6 settimane)
        for (int i = 0; i < 7; i++) {
            RowConstraints rowConst = new RowConstraints();
            rowConst.setPercentHeight(100.0 / 7);
            rowConst.setVgrow(Priority.ALWAYS);
            calendarGrid.getRowConstraints().add(rowConst);
        }
        // Nomi dei giorni: LUN, MAR, ... DOM (Lunedì come primo giorno)
        DayOfWeek[] daysOfWeek = DayOfWeek.values();
        for (int i = 0; i < 7; i++) {
            DayOfWeek day = daysOfWeek[(i + 0) % 7]; // 0=LUN, 6=DOM
            String nomeGiorno = day.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ITALIAN).toUpperCase();
            // Prendi solo le prime 3 lettere
            if (nomeGiorno.length() > 3) nomeGiorno = nomeGiorno.substring(0, 3);
            Label dayLabel = new Label(nomeGiorno);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #00c3ff; -fx-alignment: center;");
            dayLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            dayLabel.setPrefSize(0, 0);
            dayLabel.setAlignment(Pos.CENTER);
            GridPane.setFillWidth(dayLabel, true);
            GridPane.setFillHeight(dayLabel, true);
            calendarGrid.add(dayLabel, i, 0);
        }
        // Giorni del mese
        int dayCounter = 1;
        int firstCol = (firstDayOfWeek + 5) % 7; // 1(LUN)->0, 7(DOM)->6
        boolean finished = false;
        for (int row = 1; row <= 6; row++) {
            for (int col = 0; col < 7; col++) {
                if (row == 1 && col < firstCol) {
                    // Celle vuote prima del primo giorno del mese
                    Label emptyCell = new Label("");
                    emptyCell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    emptyCell.setMinWidth(28);
                    emptyCell.setPrefWidth(32);
                    emptyCell.setPrefSize(0, 0);
                    GridPane.setFillWidth(emptyCell, true);
                    GridPane.setFillHeight(emptyCell, true);
                    calendarGrid.add(emptyCell, col, row);
                } else if (dayCounter <= daysInMonth) {
                    LocalDate giorno = LocalDate.of(date.getYear(), date.getMonth(), dayCounter);
                    boolean hasPartite = partitePrenotatePerGiorno.containsKey(giorno);
                    HBox dayBox = new HBox(4);
                    dayBox.setAlignment(Pos.CENTER);
                    dayBox.setMinWidth(32);
                    dayBox.setPrefWidth(36);
                    dayBox.setMinHeight(32);
                    dayBox.setPrefHeight(36);
                    Label dayCell = new Label(String.valueOf(dayCounter));
                    dayCell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    dayCell.setMinWidth(28);
                    dayCell.setPrefWidth(32);
                    dayCell.setPrefSize(0, 0);
                    dayCell.setAlignment(Pos.CENTER);
                    dayCell.setStyle("-fx-background-radius: 8; -fx-background-color: transparent; -fx-font-size: 15px; "+
                            (hasPartite ? "-fx-text-fill: white;" : "-fx-text-fill:rgb(255, 255, 255);") );
                    if (hasPartite) {
                        ImageView soccerIcon = new ImageView(new Image(getClass().getResource("/Icons/soccerball512px.png").toExternalForm()));
                        soccerIcon.setFitHeight(16);
                        soccerIcon.setFitWidth(16);
                        soccerIcon.setPreserveRatio(true);
                        dayBox.getChildren().addAll(dayCell, soccerIcon);
                        dayBox.setStyle("-fx-cursor: hand;");
                        dayBox.setOnMouseClicked(e -> showPartitePrenotateDialog(giorno));
                    } else {
                        dayBox.getChildren().add(dayCell);
                        dayBox.setDisable(false);
                    }
                    if (hasPartite && !(date.getDayOfMonth() == dayCounter && LocalDate.now().getMonth() == date.getMonth() && LocalDate.now().getYear() == date.getYear())) {
                        // Sfondo azzurro trasparente per i giorni con partita prenotata (ma non il giorno corrente)
                        dayBox.setStyle(dayBox.getStyle() + "-fx-background-color: rgba(0,195,255,0.18); -fx-background-radius: 8;");
                    }
                    // SOLO DOPO aver aggiunto i figli, applica lo sfondo blu al giorno corrente
                    if (date.getDayOfMonth() == dayCounter && LocalDate.now().getMonth() == date.getMonth() && LocalDate.now().getYear() == date.getYear()) {
                        dayBox.setStyle(dayBox.getStyle() + "-fx-background-color: #00c3ff; -fx-background-radius: 8; -fx-cursor: default;");
                    }
                    GridPane.setFillWidth(dayBox, true);
                    GridPane.setFillHeight(dayBox, true);
                    calendarGrid.add(dayBox, col, row);
                    dayCounter++;
                    if (dayCounter > daysInMonth) finished = true;
                } else {
                    // Celle vuote dopo l'ultimo giorno del mese
                    Label emptyCell = new Label("");
                    emptyCell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    emptyCell.setMinWidth(28);
                    emptyCell.setPrefWidth(32);
                    emptyCell.setPrefSize(0, 0);
                    GridPane.setFillWidth(emptyCell, true);
                    GridPane.setFillHeight(emptyCell, true);
                    calendarGrid.add(emptyCell, col, row);
                }
            }
            if (finished) break;
        }
        return calendarGrid;
    }

    // Mostra un dialog moderno con le partite prenotate in quel giorno
    private void showPartitePrenotateDialog(LocalDate giorno) {
        List<Partita> partite = partitePrenotatePerGiorno.get(giorno);
        if (partite == null || partite.isEmpty()) return;

        javafx.stage.Stage dialogStage = new javafx.stage.Stage();
        dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialogStage.setResizable(false);
        dialogStage.setTitle("Partite prenotate");

        javafx.scene.layout.VBox root = new javafx.scene.layout.VBox(18);
        root.setStyle(
                "-fx-effect: dropshadow(gaussian, #00c3ff55, 18, 0.12, 0, 6);"
        );
        root.setAlignment(Pos.TOP_CENTER);

        javafx.scene.control.Label title = new javafx.scene.control.Label("Partite prenotate il " + giorno.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        title.setStyle("-fx-font-size: 22px; -fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-font-weight: bold; -fx-text-fill: linear-gradient(to right, #00c3ff, #ffff1c); -fx-padding: 0 0 16 0; -fx-effect: dropshadow(gaussian, #00c3ff44, 2, 0.1, 0, 1);");
        root.getChildren().add(title);

        for (Partita p : partite) {
            javafx.scene.layout.VBox partitaBox = new javafx.scene.layout.VBox(6);
            partitaBox.setStyle(
                    "-fx-background-color: rgba(0,195,255,0.10);"
                            + "-fx-background-radius: 18;"
                            + "-fx-padding: 12 20 10 20;" // padding leggermente ridotto
                            + "-fx-effect: dropshadow(gaussian, #00c3ff22, 4, 0.1, 0, 1);"
            );
            partitaBox.setAlignment(Pos.TOP_LEFT);

            javafx.scene.control.Label luogo = new javafx.scene.control.Label("\uD83C\uDFDF️  " + p.getLuogo());
            luogo.setStyle("-fx-font-size: 16px; -fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-text-fill: #00c3ff; -fx-font-weight: bold;");
            javafx.scene.control.Label orario = new javafx.scene.control.Label("\uD83D\uDD52  " + p.getOrario().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
            orario.setStyle("-fx-font-size: 15px; -fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-text-fill: #fff; -fx-font-weight: 600;");
            javafx.scene.control.Label zona = new javafx.scene.control.Label("\uD83D\uDCCD  " + p.getZona());
            zona.setStyle("-fx-font-size: 14px; -fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-text-fill: #bbbbbb; -fx-font-weight: 500;");
            partitaBox.getChildren().addAll(luogo, orario, zona);
            root.getChildren().add(partitaBox);
        }

        javafx.scene.control.Button closeBtn = new javafx.scene.control.Button("Chiudi");
        closeBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #00c3ff, #ffff1c);"
                        + "-fx-background-radius: 12;"
                        + "-fx-text-fill: #232526;"
                        + "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 16px;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 8 32 8 32;"
                        + "-fx-effect: dropshadow(gaussian, #00c3ff44, 4, 0.1, 0, 1);"
        );
        closeBtn.setOnAction(e -> dialogStage.close());
        javafx.scene.layout.HBox btnBox = new javafx.scene.layout.HBox(closeBtn);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.setPadding(new javafx.geometry.Insets(24,0,0,0));
        root.getChildren().add(btnBox);

        // Ottieni la dimensione della finestra del popup
        double width = 440;
        double minHeight = 220; // Altezza minima elegante
        root.setPrefWidth(width);
        root.setMinWidth(width);
        root.setMinHeight(minHeight);
        // Rimuovo setPrefSize, setMaxSize e setMaxHeight per lasciare il VBox adattarsi al contenuto

        // Crea uno StackPane come root della scena e applica il background qui
        javafx.scene.layout.StackPane stackRoot = new javafx.scene.layout.StackPane();
        stackRoot.setStyle("-fx-background-color: linear-gradient(to bottom right, #232526, #414345 90%); -fx-background-radius: 18; -fx-padding: 0;");
        stackRoot.getChildren().add(root);
        StackPane.setAlignment(root, Pos.CENTER);

        javafx.scene.Scene scene = new javafx.scene.Scene(stackRoot, width, javafx.scene.layout.Region.USE_COMPUTED_SIZE);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        dialogStage.setScene(scene);
        dialogStage.setWidth(width);
        // Non imposto l'altezza dello stage: si adatta al contenuto
        dialogStage.sizeToScene();
        dialogStage.centerOnScreen();
        dialogStage.showAndWait();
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

    private void loadPartitePrenotatePerGiorno() {
        partitePrenotatePerGiorno.clear();
        String username = UserSession.getUsername();
        if (username == null) return;
        int userId = DatabaseHelper.getUserId(username);
        List<Partita> partitePrenotate = DatabaseHelper.getPartitePrenotateByUser(userId);
        for (Partita partita : partitePrenotate) {
            LocalDate giorno = partita.getOrario().toLocalDate();
            partitePrenotatePerGiorno.computeIfAbsent(giorno, k -> new java.util.ArrayList<>()).add(partita);
        }
    }

    // Mostra un dialog moderno di conferma eliminazione
    private boolean showConfermaEliminazione() {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Conferma eliminazione partita");
        alert.setHeaderText(" Sei sicuro di voler eliminare questa partita?");
        alert.setContentText("Questa azione è irreversibile e la partita verrà rimossa per tutti i giocatori.");
        // Personalizzazione estetica robusta
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #232526, #414345 90%); " +
                "-fx-border-radius: 18; -fx-background-radius: 18; -fx-effect: dropshadow(gaussian, #ff512f55, 18, 0.12, 0, 6);"+
                "-fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-font-size: 15px;");
        try {
            // Applica lo stile dopo il rendering della dialog
            javafx.application.Platform.runLater(() -> {
                Node headerLabel = dialogPane.lookup(".header-panel .label");
                if (headerLabel != null) {
                    headerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-padding: 8 0 8 0;");
                }
                Node headerPanel = dialogPane.lookup(".header-panel");
                if (headerPanel != null) {
                    headerPanel.setStyle("-fx-background-color: transparent;");
                    for (Node n : headerPanel.lookupAll(".label")) {
                        if (n instanceof javafx.scene.control.Label) {
                            n.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-padding: 8 0 8 0;");
                        }
                    }
                }
            });
            ButtonType okButtonType = ButtonType.OK;
            ButtonType cancelButtonType = ButtonType.CANCEL;
            Button okBtn = (Button) dialogPane.lookupButton(okButtonType);
            if (okBtn != null) {
                okBtn.setStyle("-fx-background-color: linear-gradient(to right, #ff512f, #dd2476); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-font-size: 15px; -fx-cursor: hand; -fx-padding: 6 24 6 24; margin-right: 8px;");
            }
            Button cancelBtn = (Button) dialogPane.lookupButton(cancelButtonType);
            if (cancelBtn != null) {
                cancelBtn.setStyle("-fx-background-color: #bbbbbb; -fx-text-fill: #232526; -fx-font-weight: bold; -fx-background-radius: 12; -fx-font-size: 15px; -fx-cursor: hand; -fx-padding: 6 24 6 24; margin-left: 8px;");
            }
        } catch (Exception e) {
            // Se qualcosa va storto, mostra comunque il dialog senza personalizzazione avanzata
        }
        // Rimuovi l'icona di default della finestra di dialogo
        alert.setGraphic(null);
        java.util.Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // Popup per cambiare la zona
    private void showCambiaZonaPopup() {
        javafx.stage.Stage dialogStage = new javafx.stage.Stage();
        dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialogStage.setResizable(false);
        dialogStage.setTitle("Cambia zona");
        dialogStage.setWidth(500); // aumentata la larghezza
        dialogStage.setHeight(320); // aumentata l'altezza
        VBox root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        // Sfondo grigio pieno, senza radius
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #232526, #414345 90%);");
        Label title = new Label("Seleziona la nuova zona (Provincia):");
        title.setStyle("-fx-text-fill: #00c3ff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 0 0 8 0;");
        ComboBox<String> provinciaComboBox = new ComboBox<>();
        provinciaComboBox.setPromptText("Seleziona zona");
        provinciaComboBox.setStyle("-fx-background-radius: 10; -fx-background-color: #f5f5f7; -fx-font-size: 15px; -fx-padding: 8 12 8 12;");
        provinciaComboBox.setMaxWidth(220);
        provinciaComboBox.getItems().addAll(
                "Agrigento", "Alessandria", "Ancona", "Aosta", "Arezzo", "Ascoli Piceno", "Asti", "Avellino", "Bari", "Barletta-Andria-Trani", "Belluno", "Benevento", "Bergamo", "Biella", "Bologna", "Bolzano", "Brescia", "Brindisi", "Cagliari", "Caltanissetta", "Campobasso", "Carbonia-Iglesias", "Caserta", "Catania", "Catanzaro", "Chieti", "Como", "Cosenza", "Cremona", "Crotone", "Cuneo", "Enna", "Fermo", "Ferrara", "Firenze", "Foggia", "Forlì-Cesena", "Frosinone", "Genova", "Gorizia", "Grosseto", "Imperia", "Isernia", "La Spezia", "L'Aquila", "Latina", "Lecce", "Lecco", "Livorno", "Lodi", "Lucca", "Macerata", "Mantova", "Massa-Carrara", "Matera", "Medio Campidano", "Messina", "Milano", "Modena", "Monza e della Brianza", "Napoli", "Novara", "Nuoro", "Ogliastra", "Olbia-Tempio", "Oristano", "Padova", "Palermo", "Parma", "Pavia", "Perugia", "Pesaro e Urbino", "Pescara", "Piacenza", "Pisa", "Pistoia", "Pordenone", "Potenza", "Prato", "Ragusa", "Ravenna", "Reggio Calabria", "Reggio Emilia", "Rieti", "Rimini", "Roma", "Rovigo", "Salerno", "Sassari", "Savona", "Siena", "Siracusa", "Sondrio", "Taranto", "Teramo", "Terni", "Torino", "Trapani", "Trento", "Treviso", "Trieste", "Udine", "Varese", "Venezia", "Verbano-Cusio-Ossola", "Vercelli", "Verona", "Vibo Valentia", "Vicenza", "Viterbo"
        );
        HBox btnBox = new HBox(16);
        btnBox.setAlignment(Pos.CENTER);
        javafx.scene.control.Button confermaBtn = new javafx.scene.control.Button("Conferma");
        confermaBtn.setStyle("-fx-background-color: linear-gradient(to right, #00c3ff, #ffff1c); -fx-background-radius: 12; -fx-text-fill: #232526; -fx-font-weight: bold; -fx-font-size: 15px; -fx-cursor: hand; -fx-padding: 6 24 6 24;");
        javafx.scene.control.Button annullaBtn = new javafx.scene.control.Button("Annulla");
        annullaBtn.setStyle("-fx-background-color: #bbbbbb; -fx-text-fill: #232526; -fx-font-weight: bold; -fx-background-radius: 12; -fx-font-size: 15px; -fx-cursor: hand; -fx-padding: 6 24 6 24;");
        btnBox.getChildren().addAll(confermaBtn, annullaBtn);
        Label feedback = new Label("");
        feedback.setStyle("-fx-text-fill: #ff512f; -fx-font-size: 13px; -fx-padding: 6 0 0 0;");
        root.getChildren().addAll(title, provinciaComboBox, btnBox, feedback);
        Scene scene = new Scene(root);
        dialogStage.setScene(scene);
        confermaBtn.setOnAction(e -> {
            String nuovaZona = provinciaComboBox.getValue();
            if (nuovaZona == null || nuovaZona.isEmpty()) {
                feedback.setText("Seleziona una zona valida.");
                return;
            }
            String username = Controller.UserSession.getUsername();
            String zonaAttuale = null;
            if (username != null) {
                zonaAttuale = Model.DatabaseHelper.getUserZona(username);
            }
            if (zonaAttuale != null && nuovaZona.equalsIgnoreCase(zonaAttuale)) {
                feedback.setTextFill(Paint.valueOf("#ff512f"));
                feedback.setText("Questa è già la tua zona attuale!");
                return;
            }
            if (username != null && Model.DatabaseHelper.updateUserZona(username, nuovaZona)) {
                feedback.setTextFill(Paint.valueOf("#4CAF50"));
                feedback.setText("Zona aggiornata con successo!");
                // Mostra il messaggio per 1 secondo prima di chiudere la finestra
                new Thread(() -> {
                    try {
                        Thread.sleep(2500);
                        javafx.application.Platform.runLater(dialogStage::close);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                        javafx.application.Platform.runLater(dialogStage::close);
                    }
                }).start();
                // Aggiorna la schermata
                loadPartiteInZona();
            } else {
                feedback.setTextFill(Paint.valueOf("#ff512f"));
                feedback.setText("Errore nell'aggiornamento della zona.");
            }
        });
        annullaBtn.setOnAction(e -> dialogStage.close());
        dialogStage.showAndWait();
    }
}