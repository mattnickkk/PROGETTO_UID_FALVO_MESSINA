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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String username = UserSession.getUsername();
        if (username != null && homeUsernameLabel != null) {
            homeUsernameLabel.setText(username);
        }
    }

}


