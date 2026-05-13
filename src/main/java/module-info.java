module lk.ijse.chatapplication {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;

    opens lk.ijse.chatapplication to javafx.fxml;
    exports lk.ijse.chatapplication;
}