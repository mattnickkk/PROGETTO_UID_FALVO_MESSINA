module id.unical.it.progetto_uid_falvo_messina {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires spring.security.crypto;

    opens Controller to javafx.fxml;
    opens id.unical.it.progetto_uid_falvo_messina to javafx.fxml;
    exports id.unical.it.progetto_uid_falvo_messina;
}