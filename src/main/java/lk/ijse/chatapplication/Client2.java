package lk.ijse.chatapplication;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class Client2 implements Initializable {

    @FXML private TextArea showLayout;
    @FXML private TextField textBox;

    private Socket socket;
    private DataOutputStream dos;
    private DataInputStream dis;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        connectToServer();
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                // Wait a bit to ensure server is ready (optional but helpful)
                Thread.sleep(500);
                socket = new Socket("127.0.0.1", 3001);
                dos = new DataOutputStream(socket.getOutputStream());
                dis = new DataInputStream(socket.getInputStream());

                Platform.runLater(() -> showLayout.appendText("Connected to Server!\n"));

                // Start listening for messages from server in a separate thread
                new Thread(this::listenForMessages).start();

            } catch (IOException | InterruptedException e) {
                Platform.runLater(() -> showLayout.appendText("Connection Failed! Make sure server is running.\n"));
                e.printStackTrace();
            }
        }).start();
    }

    private void listenForMessages() {
        try {
            while (true) {
                String message = dis.readUTF();
                Platform.runLater(() -> {
                    showLayout.appendText(message + "\n");
                });
            }
        } catch (IOException e) {
            Platform.runLater(() -> {
                showLayout.appendText("Disconnected from server.\n");
            });
        }
    }

    @FXML
    public void send(ActionEvent event) {
        if (dos == null) {
            showLayout.appendText("Not connected to server!\n");
            return;
        }

        String message = textBox.getText().trim();
        if (message.isEmpty()) return;

        try {
            dos.writeUTF("Client 2: " + message);
            dos.flush();

            // Show own message
            Platform.runLater(() -> {
                showLayout.appendText("You: " + message + "\n");
            });

            textBox.clear();
        } catch (IOException e) {
            showLayout.appendText("Failed to send message.\n");
            e.printStackTrace();
        }
    }
}