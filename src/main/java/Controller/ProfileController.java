package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import java.net.URL;
import java.util.ResourceBundle;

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String username = UserSession.getUsername();
        if (username != null && benvenutoLabel != null) {
            benvenutoLabel.setText("Benvenuto, " + username);
        }
    }
}
