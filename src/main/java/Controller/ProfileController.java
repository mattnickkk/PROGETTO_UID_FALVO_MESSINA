package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

public class ProfileController {
    @FXML
    private AnchorPane baseProfilo;
    @FXML
    private Button Profilebuttonhome;

    @FXML
    private Button Profilebuttonmatch;

    @FXML
    private Button Profilebuttonprofile;

    @FXML
    private Label labelbenvenuto;

    @FXML
    void showprofile(ActionEvent event) {
        System.out.println("SI GIA NTRO PROFILE MINCHIU");

    }

    public void showhome(ActionEvent actionEvent) {
        System.out.println("Button Profilo Cliccato Sono entrato nella funzione");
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
}
