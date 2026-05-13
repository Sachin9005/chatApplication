package lk.ijse.chatapplication;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws IOException {
        Stage stage2 = new Stage();
        FXMLLoader fxmlLoader2 = new FXMLLoader(Application.class.getResource("server.fxml"));
        Scene scene2 = new Scene(fxmlLoader2.load(), 600, 400);
        stage2.setTitle("Chat Application Server");
        stage2.setScene(scene2);
        stage2.show();

        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("client.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        stage.setTitle("Chat Application Client");
        stage.setScene(scene);
        stage.show();

        Stage stage3 = new Stage();
        FXMLLoader fxmlLoader3 = new FXMLLoader(Application.class.getResource("client2.fxml"));
        Scene scene3 = new Scene(fxmlLoader3.load(), 600, 400);
        stage3.setTitle("Chat Application Client2");
        stage3.setScene(scene3);
        stage3.show();


    }
}
