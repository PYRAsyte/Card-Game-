package client;

import java.io.*;
import java.net.Socket;

public class GameClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private GameGUI gui;
    private boolean isPlayer1 = false;  //Track if the client is Player1

    public GameClient(GameGUI gui) {
        this.gui = gui;
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);

            new Thread(this::listenForMessages).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMove(String move) {
        output.println(move);
    }

    private void listenForMessages() {
        try {
            String message;
            while ((message = input.readLine()) != null) {
                if (message.contains("You are Player1")) {
                    isPlayer1 = true;  //Identify this client as Player1
                }
                gui.updateGameLog("Server: " + message);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ✅ Getter method to check if this client is Player1
    public boolean isPlayer1() {
        return isPlayer1;
    }
}
