module id.unical.it.progetto_uid_falvo_messina {
    requires javafx.controls;
    requires javafx.fxml;

    opens Controller to javafx.fxml;
    opens id.unical.it.progetto_uid_falvo_messina to javafx.fxml;
    exports id.unical.it.progetto_uid_falvo_messina;
}