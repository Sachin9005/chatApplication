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

    @FXML private TextArea showLayout;
    @FXML private TextField textBox;

    private ServerSocket serverSocket;
    private static List<ClientHandler> clients = new ArrayList<>();
    private int clientNumber = 0;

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
                    clientNumber += 1;

                    ClientHandler clientHandler = new ClientHandler(socket,clientNumber);
                    clients.add(clientHandler);
                    new Thread(clientHandler).start();
                }

            } catch (IOException e) {
                Platform.runLater(() -> showLayout.appendText("Server error: " + e.getMessage() + "\n"));
                e.printStackTrace();
            }
        }).start();
    }

    public static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    @FXML
    public void send(ActionEvent event) {
        String message = textBox.getText().trim();
        if (message.isEmpty()) return;

        broadcast("Server: " + message);

        Platform.runLater(() -> {
            showLayout.appendText("You: " + message + "\n");
        });

        textBox.clear();
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private DataInputStream dis;
        private DataOutputStream dos;
        private int clientName;

        public ClientHandler(Socket socket ,int clientNumber) {
            try {
                this.socket = socket;
                this.dis = new DataInputStream(socket.getInputStream());
                this.dos = new DataOutputStream(socket.getOutputStream());
                this.clientName = clientNumber;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String message = dis.readUTF();
                    Platform.runLater(() -> showLayout.appendText("Client" + clientName+": "+message + "\n"));
                    broadcast(message);
                }
            } catch (IOException e) {
                Platform.runLater(() -> showLayout.appendText("A client disconnected.\n"));
                clients.remove(this);
                try {
                    socket.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        }

        public void sendMessage(String message) {
            try {
                dos.writeUTF(message);
                dos.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}