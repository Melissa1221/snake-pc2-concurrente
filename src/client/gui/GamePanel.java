package client.gui;

import common.*;
import utils.Constants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class GamePanel extends JPanel {
    private GameState gameState;
    private static final int CELL_SIZE = 20;
    private static final int SCOREBOARD_WIDTH = 250;

    private final Color[] PLAYER_COLORS = {
        new Color(0, 255, 0),      // Green
        new Color(0, 150, 255),    // Blue
        new Color(255, 0, 255),    // Magenta
        new Color(255, 255, 0),    // Yellow
        new Color(255, 128, 0),    // Orange
        new Color(128, 0, 255),    // Purple
        new Color(0, 255, 255),    // Cyan
        new Color(255, 0, 0)       // Red
    };

    private final Color[] FRUIT_COLORS = {
        new Color(144, 238, 144),  // Light Green (1)
        new Color(255, 255, 153),  // Light Yellow (3)
        new Color(255, 182, 193),  // Light Pink (5)
        new Color(173, 216, 230)   // Light Blue (7)
    };

    public GamePanel() {
        setBackground(Color.BLACK);
        setFocusable(true);
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (gameState == null) {
            drawWaitingScreen(g2d);
            return;
        }

        drawGameBoard(g2d);
        drawScoreboard(g2d);
    }

    private void drawWaitingScreen(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 24));
        String text = "Waiting for game state...";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g2d.drawString(text, x, y);
    }

    private void drawGameBoard(Graphics2D g2d) {
        int boardWidth = gameState.getWidth() * CELL_SIZE;
        int boardHeight = gameState.getHeight() * CELL_SIZE;

        // Draw walls
        int[][] walls = gameState.getWalls();
        for (int y = 0; y < gameState.getHeight(); y++) {
            for (int x = 0; x < gameState.getWidth(); x++) {
                if (walls[y][x] == 1) {
                    g2d.setColor(new Color(139, 0, 0)); // Dark red
                    g2d.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    g2d.setColor(new Color(255, 0, 0, 100));
                    g2d.drawRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
                }
            }
        }

        // Draw grid
        g2d.setColor(new Color(50, 50, 50));
        for (int i = 0; i <= gameState.getHeight(); i++) {
            g2d.drawLine(0, i * CELL_SIZE, boardWidth, i * CELL_SIZE);
        }
        for (int i = 0; i <= gameState.getWidth(); i++) {
            g2d.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, boardHeight);
        }

        // Draw fruits
        for (Fruit fruit : gameState.getFruits()) {
            Position pos = fruit.getPosition();
            Color fruitColor = getFruitColor(fruit.getValue());

            g2d.setColor(fruitColor);
            g2d.fillOval(pos.getX() * CELL_SIZE + 2, pos.getY() * CELL_SIZE + 2,
                        CELL_SIZE - 4, CELL_SIZE - 4);

            // Draw value
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            String value = String.valueOf(fruit.getValue());
            FontMetrics fm = g2d.getFontMetrics();
            int tx = pos.getX() * CELL_SIZE + (CELL_SIZE - fm.stringWidth(value)) / 2;
            int ty = pos.getY() * CELL_SIZE + (CELL_SIZE + fm.getAscent()) / 2 - 2;
            g2d.drawString(value, tx, ty);
        }

        // Draw snakes
        int playerIndex = 0;
        for (Snake snake : gameState.getSnakes()) {
            if (snake.isAlive()) {
                Color snakeColor = PLAYER_COLORS[playerIndex % PLAYER_COLORS.length];

                // Draw body
                java.util.List<Position> body = snake.getBody();
                for (int i = 0; i < body.size(); i++) {
                    Position pos = body.get(i);

                    if (i == 0) {
                        // Head
                        g2d.setColor(snakeColor);
                        g2d.fillOval(pos.getX() * CELL_SIZE + 1, pos.getY() * CELL_SIZE + 1,
                                    CELL_SIZE - 2, CELL_SIZE - 2);
                        g2d.setColor(snakeColor.darker());
                        g2d.drawOval(pos.getX() * CELL_SIZE + 1, pos.getY() * CELL_SIZE + 1,
                                    CELL_SIZE - 2, CELL_SIZE - 2);

                        // Draw eyes
                        g2d.setColor(Color.WHITE);
                        Direction dir = snake.getCurrentDirection();
                        int eyeSize = 4;
                        int eyeOffset = 6;

                        if (dir == Direction.UP || dir == Direction.DOWN) {
                            g2d.fillOval(pos.getX() * CELL_SIZE + 5, pos.getY() * CELL_SIZE + eyeOffset, eyeSize, eyeSize);
                            g2d.fillOval(pos.getX() * CELL_SIZE + 11, pos.getY() * CELL_SIZE + eyeOffset, eyeSize, eyeSize);
                        } else {
                            g2d.fillOval(pos.getX() * CELL_SIZE + eyeOffset, pos.getY() * CELL_SIZE + 5, eyeSize, eyeSize);
                            g2d.fillOval(pos.getX() * CELL_SIZE + eyeOffset, pos.getY() * CELL_SIZE + 11, eyeSize, eyeSize);
                        }
                    } else {
                        // Body
                        g2d.setColor(snakeColor.darker());
                        g2d.fillRect(pos.getX() * CELL_SIZE + 2, pos.getY() * CELL_SIZE + 2,
                                    CELL_SIZE - 4, CELL_SIZE - 4);

                        // Draw letter
                        g2d.setColor(Color.WHITE);
                        g2d.setFont(new Font("Arial", Font.BOLD, 10));
                        String letter = String.valueOf(snake.getBodyChar());
                        FontMetrics fm = g2d.getFontMetrics();
                        int tx = pos.getX() * CELL_SIZE + (CELL_SIZE - fm.stringWidth(letter)) / 2;
                        int ty = pos.getY() * CELL_SIZE + (CELL_SIZE + fm.getAscent()) / 2 - 1;
                        g2d.drawString(letter, tx, ty);
                    }
                }
            }
            playerIndex++;
        }
    }

    private void drawScoreboard(Graphics2D g2d) {
        int boardWidth = gameState.getWidth() * CELL_SIZE;
        int x = boardWidth + 20;
        int y = 20;

        // Background
        g2d.setColor(new Color(30, 30, 30, 200));
        g2d.fillRoundRect(x - 10, y - 10, SCOREBOARD_WIDTH, 400, 10, 10);

        // Title
        g2d.setColor(Color.CYAN);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("SCOREBOARD", x, y + 10);

        y += 40;

        // Players
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 14));
        java.util.List<Snake> players = new ArrayList<>(gameState.getSnakes());
        players.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        int rank = 1;
        int playerIndex = 0;
        for (Snake snake : players) {
            Color playerColor = PLAYER_COLORS[playerIndex % PLAYER_COLORS.length];

            // Rank
            g2d.setColor(Color.WHITE);
            g2d.drawString(rank + ".", x, y);

            // Color indicator
            g2d.setColor(playerColor);
            g2d.fillOval(x + 25, y - 10, 15, 15);

            // Name
            g2d.setColor(snake.isAlive() ? Color.WHITE : Color.GRAY);
            g2d.drawString(snake.getPlayerId(), x + 50, y);

            // Score
            g2d.setColor(Color.YELLOW);
            g2d.drawString(String.valueOf(snake.getScore()), x + 180, y);

            // Status
            if (!snake.isAlive()) {
                g2d.setColor(Color.RED);
                g2d.drawString("✗", x + 210, y);
            }

            y += 30;
            rank++;
            playerIndex++;
        }

        // Game info
        y += 20;
        g2d.setColor(Color.CYAN);
        g2d.drawString("━━━━━━━━━━━━━━━━━━━━━", x, y);
        y += 30;

        g2d.setColor(Color.WHITE);
        g2d.drawString("Level: " + gameState.getLevel(), x, y);
        y += 25;

        int alive = gameState.getAliveSnakesCount();
        int total = 0;
        for (Snake s : gameState.getSnakes()) total++;
        g2d.drawString("Alive: " + alive + "/" + total, x, y);
        y += 25;

        g2d.drawString("Fruits: " + gameState.getFruits().size(), x, y);
    }

    private Color getFruitColor(int value) {
        switch (value) {
            case 1: return FRUIT_COLORS[0];
            case 3: return FRUIT_COLORS[1];
            case 5: return FRUIT_COLORS[2];
            case 7: return FRUIT_COLORS[3];
            default: return Color.GREEN;
        }
    }

    @Override
    public Dimension getPreferredSize() {
        if (gameState != null) {
            int width = gameState.getWidth() * CELL_SIZE + SCOREBOARD_WIDTH + 40;
            int height = gameState.getHeight() * CELL_SIZE + 20;
            return new Dimension(width, height);
        }
        return new Dimension(1000, 600);
    }
}
