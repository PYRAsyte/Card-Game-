package server;

import java.util.HashMap;
import java.util.Map;

public class GameLogic {
    private static final int WINNING_SCORE = 9;
    private static final int MAX_ROUNDS = 5;

    private int round = 1;
    private Map<String, Integer> scores = new HashMap<>();
    private String lastMove = "";

    public GameLogic() {
        scores.put("Player1", 0);
        scores.put("Player2", 0);
    }

    public synchronized String playMove(String player, String move) {
        if (round > MAX_ROUNDS || scores.get("Player1") >= WINNING_SCORE || scores.get("Player2") >= WINNING_SCORE) {
            return "Game Over! " + getWinner() + "\n" + getScores();
        }

        if (lastMove.isEmpty()) {
            lastMove = move;
            return "Move received. Waiting for opponent...";
        }

        String opponent = player.equals("Player1") ? "Player2" : "Player1";
        String player1Move = lastMove;
        String player2Move = move;
        lastMove = "";

        String result = determineWinner(player1Move, player2Move);
        String roundWinner = "Draw";

        if (result.equals("win")) {
            scores.put(player, scores.get(player) + 3);
            roundWinner = player;
        } else if (result.equals("lose")) {
            scores.put(opponent, scores.get(opponent) + 3);
            roundWinner = opponent;
        } else {
            scores.put(player, scores.get(player) + 1);
            scores.put(opponent, scores.get(opponent) + 1);
        }

        round++;

        if (round > MAX_ROUNDS || scores.get("Player1") >= WINNING_SCORE || scores.get("Player2") >= WINNING_SCORE) {
            return "Round " + (round - 1) + " Winner: " + roundWinner + "\n" +
                    "Both players played!\n" +
                    "Player1: " + player1Move + " | Player2: " + player2Move + "\n" +
                    "Game Over! " + getWinner() + "\n" + getScores();
        }

        return "Round " + (round - 1) + " Winner: " + roundWinner + "\n" +
                "Both players played!\n" +
                "Player1: " + player1Move + " | Player2: " + player2Move + "\n" +
                "Round " + round + " starts...";
    }


    // ✅ Change access modifier to public
    public String getScores() {
        return "Scores: Player1 - " + scores.get("Player1") + " | Player2 - " + scores.get("Player2");
    }

    private String determineWinner(String move1, String move2) {
        if (move1.equals(move2)) return "draw";

        if ((move1.equals("Axe") && move2.equals("Hammer")) ||
                (move1.equals("Hammer") && move2.equals("Sword")) ||
                (move1.equals("Sword") && move2.equals("Axe")) ||
                (move1.equals("Arrow"))) {
            return "win";
        }
        return "lose";
    }

    private String getWinner() {
        if (scores.get("Player1") > scores.get("Player2")) return "Player1 Wins!";
        if (scores.get("Player2") > scores.get("Player1")) return "Player2 Wins!";
        return "It's a draw!";
    }
}
