package lk.ijse.chatapplication;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class Server implements Initializable {

    @FXML
    private TextArea showLayout;
    @FXML
    private TextField textBox;

    private ServerSocket serverSocket;
    private static List<Socket> clients = new ArrayList<>();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(3001);
                Platform.runLater(() -> showLayout.appendText("Server started on port 3001...\n"));

                while (true) {
                    Socket socket = serverSocket.accept();
                    Platform.runLater(() -> showLayout.appendText("New client connected: " + socket.getInetAddress() + "\n"));
                    clients.add(socket);
                    new Thread(() -> clientHandler(socket)).start();
                }

            } catch (IOException e) {
                Platform.runLater(() -> showLayout.appendText("Server error: " + e.getMessage() + "\n"));
                e.printStackTrace();
            }
        }).start();
    }

    private void clientHandler(Socket socket) {
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            String message;

            while (true) {
                message = dis.readUTF();
                String finalMessage = message;
                Platform.runLater(() -> showLayout.appendText("Client: " + finalMessage + "\n"));

                broadcast(message);
            }

        } catch (IOException e) {
            Platform.runLater(() -> showLayout.appendText("Client disconnected\n"));
        }
    }

    public static void broadcast(String message) {
        for (Socket client : clients) {
            try {
                DataOutputStream dos = new DataOutputStream(client.getOutputStream());
                dos.writeUTF(message);
                dos.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void send(ActionEvent event) {
        String message = textBox.getText().trim();
        if (message.isEmpty()) return;
        broadcast("Server: " + message);
        textBox.clear();
    }

}