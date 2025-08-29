package client;

import javax.swing.*;
import java.awt.*;

public class GameGUI extends JFrame {
    private JTextArea gameLog;
    private JLabel scoreLabel;
    private JButton axeButton, hammerButton, swordButton, arrowButton, passButton;
    private GameClient client;
    private String finalScores = "Scores: Player1 - 0 | Player2 - 0";

    public GameGUI() {
        setTitle("CoExistence - Card Game");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 30, 30));

        // ✅ Score Label (Blinking on update)
        scoreLabel = new JLabel(finalScores, SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setOpaque(true);
        scoreLabel.setBackground(new Color(50, 50, 50));
        add(scoreLabel, BorderLayout.NORTH);

        // ✅ Game Log
        gameLog = new JTextArea();
        gameLog.setEditable(false);
        gameLog.setFont(new Font("Monospaced", Font.PLAIN, 14));
        gameLog.setBackground(new Color(20, 20, 20));
        gameLog.setForeground(Color.GREEN);
        gameLog.setCaretColor(Color.WHITE);
        add(new JScrollPane(gameLog), BorderLayout.CENTER);

        // ✅ Button Panel (Move Animations)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(1, 5, 10, 10));
        buttonPanel.setBackground(new Color(40, 40, 40));

        axeButton = createAnimatedButton("Axe", new Color(200, 50, 50));
        hammerButton = createAnimatedButton("Hammer", new Color(50, 150, 250));
        swordButton = createAnimatedButton("Sword", new Color(250, 200, 50));
        arrowButton = createAnimatedButton("Arrow", new Color(150, 250, 50));
        passButton = createAnimatedButton("Pass", new Color(100, 100, 100));

        buttonPanel.add(axeButton);
        buttonPanel.add(hammerButton);
        buttonPanel.add(swordButton);
        buttonPanel.add(arrowButton);
        buttonPanel.add(passButton);

        add(buttonPanel, BorderLayout.SOUTH);
        client = new GameClient(this);
    }

    // ✅ Animated Button Click Effect
    private JButton createAnimatedButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        button.addActionListener(e -> {
            sendMove(text);
            animateButtonFlash(button);
        });

        return button;
    }

    // ✅ Button Flash Animation
    private void animateButtonFlash(JButton button) {
        Color originalColor = button.getBackground();
        Timer timer = new Timer(100, event -> {
            button.setBackground(button.getBackground() == originalColor ? Color.WHITE : originalColor);
        });
        timer.setRepeats(true);
        timer.start();

        new Timer(500, e -> {
            timer.stop();
            button.setBackground(originalColor);
        }).start();
    }

    // ✅ Score Blink Animation
    private void animateScoreBlink() {
        Color originalColor = scoreLabel.getBackground();
        Timer timer = new Timer(200, event -> {
            scoreLabel.setBackground(scoreLabel.getBackground() == originalColor ? Color.YELLOW : originalColor);
        });
        timer.setRepeats(true);
        timer.start();

        new Timer(1000, e -> {
            timer.stop();
            scoreLabel.setBackground(originalColor);
        }).start();
    }

    private void sendMove(String move) {
        client.sendMove(move);
        gameLog.append("You played: " + move + "\n");
    }

    public void updateGameLog(String message) {
        gameLog.append(message + "\n");
        gameLog.setCaretPosition(gameLog.getDocument().getLength()); // ✅ Auto-scroll

        if (message.contains("Scores:")) {
            finalScores = message.substring(message.indexOf("Scores:"));
            scoreLabel.setText(finalScores);
            animateScoreBlink();
        }

        if (message.contains("Game Over!")) {
            String winnerMessage = message.replace("Game Over!", "").trim();
            boolean isWinner = (winnerMessage.contains("Player1 Wins!") && client.isPlayer1()) ||
                    (winnerMessage.contains("Player2 Wins!") && !client.isPlayer1());

            showGameResult(isWinner); // ✅ Show result on GUI
        }
    }

    // ✅ New method to display "YOU WIN" or "YOU LOSE" on screen
    private void showGameResult(boolean isWinner) {
        JLabel resultLabel = new JLabel(isWinner ? "YOU WIN!" : "YOU LOSE!", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 30));
        resultLabel.setForeground(isWinner ? Color.GREEN : Color.RED);

        getContentPane().removeAll(); // Clear the UI
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(resultLabel, BorderLayout.CENTER);
        revalidate();
        repaint();

        // ✅ Wait for key press before exiting
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                exitGame();
            }
        });
        setFocusable(true);
        requestFocusInWindow();
    }

    // ✅ Method to show exit message
    private void exitGame() {
        JOptionPane.showMessageDialog(this, "Game Over!\n" + finalScores + "\nPress OK to exit.",
                "Game Over", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }





    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameGUI().setVisible(true));
    }
}
