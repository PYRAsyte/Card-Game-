package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class GameServer {
    private static final int PORT = 12345;
    private static List<ClientHandler> waitingPlayers = new ArrayList<>();
    private static List<ClientHandler> activePlayers = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Server started on port " + PORT);

        new Thread(GameServer::handleServerCommands).start(); // Start admin commands

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New player connected!");

                ClientHandler clientHandler = new ClientHandler(clientSocket);
                waitingPlayers.add(clientHandler);
                new Thread(clientHandler).start();

                if (waitingPlayers.size() >= 2) {
                    startGame();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void startGame() {
        if (waitingPlayers.size() < 2) return;

        ClientHandler player1 = waitingPlayers.remove(0);
        ClientHandler player2 = waitingPlayers.remove(0);

        activePlayers.add(player1);
        activePlayers.add(player2);

        player1.setPlayerName("Player1");
        player2.setPlayerName("Player2");

        GameLogic gameLogic = new GameLogic();
        player1.setGameLogic(gameLogic);
        player2.setGameLogic(gameLogic);

        player1.setOpponent(player2);
        player2.setOpponent(player1);

        player1.sendMessage("Game started! You are Player1.");
        player2.sendMessage("Game started! You are Player2.");
    }

    public static void endGame(ClientHandler player1, ClientHandler player2) {
        activePlayers.remove(player1);
        activePlayers.remove(player2);
        player1.closeConnection();
        player2.closeConnection();
        cleanDisconnectedPlayers(); // ✅ Force cleanup after a game

        if (waitingPlayers.size() >= 2) {
            startGame();
        }
    }

    public static void removePlayer(ClientHandler player) {
        waitingPlayers.remove(player);
        activePlayers.remove(player);
    }

    // ✅ Improved cleanup logic
    private static void cleanDisconnectedPlayers() {
        Iterator<ClientHandler> iterator = waitingPlayers.iterator();
        while (iterator.hasNext()) {
            ClientHandler player = iterator.next();
            if (!player.isConnected()) {
                iterator.remove();
            }
        }

        iterator = activePlayers.iterator();
        while (iterator.hasNext()) {
            ClientHandler player = iterator.next();
            if (!player.isConnected()) {
                iterator.remove();
            }
        }
    }

    private static void handleServerCommands() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "players":
                    cleanDisconnectedPlayers(); // ✅ Ensure accurate count
                    System.out.println("Connected Players: " + (waitingPlayers.size() + activePlayers.size()));
                    break;

                case "games":
                    cleanDisconnectedPlayers();
                    System.out.println("Active Games: " + (activePlayers.size() / 2));
                    break;

                case "exit":
                    System.out.println("Shutting down server...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Unknown command! Available commands: players, games, exit.");
            }
        }
    }
}
