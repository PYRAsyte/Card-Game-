package server;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private String playerName;
    private ClientHandler opponent;
    private GameLogic gameLogic;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        try {
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setPlayerName(String name) {
        this.playerName = name;
    }

    public void setOpponent(ClientHandler opponent) {
        this.opponent = opponent;
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
    }

    public void sendMessage(String message) {
        output.println(message);
    }

    @Override
    public void run() {
        try {
            output.println("Welcome to CoExistence! Waiting for a game...");

            String move;
            while ((move = input.readLine()) != null) {
                if (gameLogic == null || opponent == null) {
                    output.println("You are in the waiting queue. Please wait for a game.");
                    continue;
                }

                String result = gameLogic.playMove(playerName, move);

                sendMessage(result + "\n" + gameLogic.getScores());
                opponent.sendMessage(result + "\n" + gameLogic.getScores());

                if (result.contains("Game Over!")) {
                    GameServer.endGame(this, opponent);
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println(playerName + " disconnected.");
        } finally {
            closeConnection();
        }
    }

    public void closeConnection() {
        try {
            if (opponent != null) {
                opponent.sendMessage("Your opponent has disconnected. Game Over.");
                GameServer.endGame(this, opponent);
            }
            GameServer.removePlayer(this);
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ✅ Properly check if player is still connected
    public boolean isConnected() {
        return socket != null && !socket.isClosed();
    }
}
