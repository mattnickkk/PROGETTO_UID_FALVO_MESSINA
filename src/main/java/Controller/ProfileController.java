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
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import Model.DatabaseHelper;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.GridPane;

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
    private GridPane gridAnagrafica;
    @FXML
    private Label livelloLabel;
    @FXML
    private javafx.scene.control.ProgressBar livelloProgressBar;
    @FXML
    private Label partiteMancantiLabel;
    @FXML
    private Label prossimoLivelloLabel;
    @FXML
    private Label partiteGiocateLabel;
    @FXML
    private Label sogliaLivelloLabel;
    @FXML
    private HBox progressSegmentsBox;
    @FXML
    private Label livelloCorrenteLabel;
    @FXML
    private VBox boxStatistiche;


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
            Parent createMatchPane = FXMLLoader.load(getClass().getResource("/Fxml/create-match.fxml"));

            // Bind della dimensione alla root corrente (base) solo se è una Region
            if (createMatchPane instanceof javafx.scene.layout.Region) {
                javafx.scene.layout.Region region = (javafx.scene.layout.Region) createMatchPane;
                region.prefWidthProperty().bind(baseProfilo.widthProperty());
                region.prefHeightProperty().bind(baseProfilo.heightProperty());
            }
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
        // Aggiorna subito il conteggio delle partite giocate eliminando le partite scadute
        Model.DatabaseHelper.cleanExpiredPartite();
        String username = UserSession.getUsername();
        if (username != null && benvenutoLabel != null) {
            benvenutoLabel.setText("Benvenuto, " + username);
        }
        // Imposta i vincoli minimi sulla finestra (Stage) appena la scena è pronta
        javafx.application.Platform.runLater(() -> {
            Stage stage = (Stage) baseProfilo.getScene().getWindow();
            stage.setMinWidth(900);
            stage.setMinHeight(625);
        });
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
            // Aggiorna dati livello
            LivelloInfo info = calcolaLivello(user.partiteGiocate);
            if (prossimoLivelloLabel != null) prossimoLivelloLabel.setText(String.valueOf(info.livello + 1));
            if (partiteGiocateLabel != null) partiteGiocateLabel.setText(String.valueOf(info.partiteGiocateNelLivello));
            if (sogliaLivelloLabel != null) sogliaLivelloLabel.setText(String.valueOf(info.partiteNecessarieNelLivello));
            if (partiteMancantiLabel != null) partiteMancantiLabel.setText("Partite mancanti al prossimo livello: " + info.partiteMancanti);
            if (livelloCorrenteLabel != null) {
                livelloCorrenteLabel.setText("Livello Corrente: " + info.livello);
                livelloCorrenteLabel.setGraphic(null);
            }
            // Aggiorna barra segmentata custom
            if (progressSegmentsBox != null) {
                progressSegmentsBox.getChildren().clear();
                int tot = info.partiteNecessarieNelLivello;
                int giocate = info.partiteGiocateNelLivello;
                for (int i = 0; i < tot; i++) {
                    Rectangle rect = new Rectangle(16, 8);
                    rect.setArcWidth(6);
                    rect.setArcHeight(6);
                    if (i < giocate) {
                        rect.setFill(Color.WHITE);
                    } else {
                        rect.setFill(Color.web("#cccccc", 0.27));
                    }
                    progressSegmentsBox.getChildren().add(rect);
                }
            }
            // --- LEADERBOARD ---
            if (boxStatistiche != null) {
                boxStatistiche.getChildren().clear();
                Label titolo = new Label("Classifica Partite Giocate - Top 10");
                titolo.getStyleClass().add("leaderboard-title");
                boxStatistiche.getChildren().add(titolo);

                // Switch tra globale e locale
                HBox switchBox = new HBox(10);
                Button btnGlobale = new Button("Globale");
                Button btnLocale = new Button("Zona: " + user.zona);
                btnGlobale.getStyleClass().add("leaderboard-switch");
                btnLocale.getStyleClass().add("leaderboard-switch");
                switchBox.getChildren().addAll(btnGlobale, btnLocale);
                boxStatistiche.getChildren().add(switchBox);

                VBox leaderboardBox = new VBox(4);
                leaderboardBox.getStyleClass().add("leaderboard-box");
                leaderboardBox.setAlignment(javafx.geometry.Pos.TOP_LEFT);
                boxStatistiche.getChildren().add(leaderboardBox);

                // Funzione per popolare la leaderboard
                Runnable aggiornaLeaderboard = () -> {
                    leaderboardBox.getChildren().clear();
                    java.util.List<DatabaseHelper.User> lista;
                    boolean globale = btnGlobale.isDisable();
                    if (globale) {
                        lista = DatabaseHelper.getGlobalLeaderboard();
                    } else {
                        lista = DatabaseHelper.getLocalLeaderboard(user.zona);
                    }
                    int max = Math.min(10, lista.size());
                    int posizioneUtente = -1;
                    for (int i = 0; i < lista.size(); i++) {
                        if (lista.get(i).username.equals(user.username)) {
                            posizioneUtente = i;
                            break;
                        }
                    }
                    for (int i = 0; i < max; i++) {
                        DatabaseHelper.User u = lista.get(i);
                        Label l = new Label((i+1) + ". " + u.username + " - " + u.partiteGiocate + " partite");
                        if (u.username.equals(user.username)) {
                            l.getStyleClass().add("leaderboard-row-me");
                        } else {
                            l.getStyleClass().add("leaderboard-row");
                        }
                        leaderboardBox.getChildren().add(l);
                    }
                    if (posizioneUtente >= 10) {
                        Label sep = new Label("...");
                        sep.getStyleClass().add("leaderboard-sep");
                        leaderboardBox.getChildren().add(sep);
                        DatabaseHelper.User u = lista.get(posizioneUtente);
                        Label l = new Label((posizioneUtente+1) + ". " + u.username + " - " + u.partiteGiocate + " partite");
                        l.getStyleClass().add("leaderboard-row-me");
                        leaderboardBox.getChildren().add(l);
                    }
                };
                // Default: mostra globale
                btnGlobale.setDisable(true);
                btnGlobale.setOnAction(e -> {
                    btnGlobale.setDisable(true);
                    btnLocale.setDisable(false);
                    aggiornaLeaderboard.run();
                });
                btnLocale.setOnAction(e -> {
                    btnGlobale.setDisable(false);
                    btnLocale.setDisable(true);
                    aggiornaLeaderboard.run();
                });
                aggiornaLeaderboard.run();
            }
        }
        hboxCentrale.widthProperty().addListener((obs, oldVal, newVal) -> {
            double half = newVal.doubleValue() / 2.0 - 10; // 10 = metà dello spacing
            boxAnagrafica.setPrefWidth(half);
            colonnaDestra.setPrefWidth(half);
        });
        deleteAccountButton.setOnAction(event -> showDeleteAccountDialog());
    }

    private void showDeleteAccountDialog() {
        // Crea una nuova Stage personalizzata
        javafx.stage.Stage dialogStage = new javafx.stage.Stage();
        dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        javafx.stage.Window owner = baseProfilo.getScene().getWindow();
        if (owner != null) {
            dialogStage.initOwner(owner);
        }
        dialogStage.setResizable(false);
        dialogStage.setWidth(480);
        dialogStage.setHeight(160);
        dialogStage.setFullScreen(false);
        dialogStage.setMaximized(false);
        dialogStage.setAlwaysOnTop(true);
        dialogStage.setTitle("Conferma eliminazione account");

        // Layout
        javafx.scene.layout.VBox root = new javafx.scene.layout.VBox(12);
        root.setStyle("-fx-background-color: rgba(30,30,30,0.98); -fx-background-radius: 12; -fx-padding: 16 24 16 24;");
        javafx.scene.control.Label label = new javafx.scene.control.Label("Sei sicuro di voler eliminare definitivamente il tuo account? Questa azione è irreversibile.");
        label.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
        label.setWrapText(true);
        label.setMaxWidth(432); // 480 - padding laterali
        javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(18);
        buttonBox.setStyle("-fx-alignment: center; -fx-padding: 0 0 0 0;");
        javafx.scene.control.Button eliminaBtn = new javafx.scene.control.Button("Elimina");
        eliminaBtn.setStyle("-fx-background-color: linear-gradient(to right, #ff512f, #dd2476); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-cursor: hand; -fx-padding: 8 24 8 24;");
        javafx.scene.control.Button annullaBtn = new javafx.scene.control.Button("Annulla");
        annullaBtn.setStyle("-fx-background-color: #232526; -fx-text-fill: white; -fx-background-radius: 12; -fx-cursor: hand; -fx-padding: 8 24 8 24;");
        buttonBox.getChildren().addAll(eliminaBtn, annullaBtn);
        root.getChildren().addAll(label, buttonBox);
        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        scene.setFill(javafx.scene.paint.Color.BLACK);
        dialogStage.setScene(scene);
        // Centra rispetto alla finestra principale
        if (owner != null) {
            dialogStage.setX(owner.getX() + (owner.getWidth() - dialogStage.getWidth()) / 2);
            dialogStage.setY(owner.getY() + (owner.getHeight() - dialogStage.getHeight()) / 2);
        }
        // Azioni bottoni
        eliminaBtn.setOnAction(e -> {
            dialogStage.close();
            eliminaAccount();
        });
        annullaBtn.setOnAction(e -> dialogStage.close());
        dialogStage.showAndWait();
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

    /**
     * Calcola livello, partite mancanti e percentuale avanzamento.
     * Progressione: 3, 5, 9, 15, 23, ...
     */
    private static class LivelloInfo {
        int livello;
        int partiteMancanti;
        int sogliaProssimoLivello;
        double percentuale;
        int partiteGiocateNelLivello;
        int partiteNecessarieNelLivello;
        LivelloInfo(int livello, int partiteMancanti, int sogliaProssimoLivello, double percentuale, int partiteGiocateNelLivello, int partiteNecessarieNelLivello) {
            this.livello = livello;
            this.partiteMancanti = partiteMancanti;
            this.sogliaProssimoLivello = sogliaProssimoLivello;
            this.percentuale = percentuale;
            this.partiteGiocateNelLivello = partiteGiocateNelLivello;
            this.partiteNecessarieNelLivello = partiteNecessarieNelLivello;
        }
    }

    private LivelloInfo calcolaLivello(int partiteGiocate) {
        int livello = 1;
        int soglia = 0;
        int incremento = 3;
        while (partiteGiocate >= soglia + incremento) {
            soglia += incremento;
            livello++;
            incremento += 2 * (livello - 1); // progressione: 3, 5, 9, 15, 23...
        }
        int sogliaProssimo = soglia + incremento;
        int partiteMancanti = sogliaProssimo - partiteGiocate;
        double percentuale = (double)(partiteGiocate - soglia) / (incremento);
        if (percentuale < 0) percentuale = 0;
        if (percentuale > 1) percentuale = 1;
        int partiteGiocateNelLivello = partiteGiocate - soglia;
        int partiteNecessarieNelLivello = incremento;
        return new LivelloInfo(livello, partiteMancanti, sogliaProssimo, percentuale, partiteGiocateNelLivello, partiteNecessarieNelLivello);
    }
}
