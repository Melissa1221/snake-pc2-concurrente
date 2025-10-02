package client.ui;

import client.GameClient;
import common.*;
import utils.*;
import java.util.*;

public class GameRenderer {
    private GameClient client;
    private String lastNotification;
    private long notificationTime;
    private static final long NOTIFICATION_DURATION = 3000;
    
    public GameRenderer(GameClient client) {
        this.client = client;
    }
    
    public void render() {
        GameState gameState = client.getGameState();
        if (gameState == null) return;
        
        TerminalUtils.clearScreen();
        TerminalUtils.hideCursor();
        
        drawHeader();
        drawGameBoard(gameState);
        drawScoreboard(gameState);
        drawControls();
        drawNotification();
    }
    
    private void drawHeader() {
        String title = "╔══════════════════════════════════════════════════════════════════════════════╗";
        String titleText = "║                        🐍 SNAKE MULTIPLAYER v1.0 🐍                         ║";
        String titleBottom = "╚══════════════════════════════════════════════════════════════════════════════╝";
        
        TerminalUtils.printAt(1, 1, title, Constants.BRIGHT_CYAN);
        TerminalUtils.printAt(2, 1, titleText, Constants.BRIGHT_CYAN);
        TerminalUtils.printAt(3, 1, titleBottom, Constants.BRIGHT_CYAN);
    }
    
    private void drawGameBoard(GameState gameState) {
        int startRow = 5;
        int startCol = 3;
        int width = gameState.getWidth();
        int height = gameState.getHeight();
        
        char[][] board = new char[height][width];
        String[][] colors = new String[height][width];
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (gameState.isWall(new Position(x, y))) {
                    board[y][x] = '▓';
                    colors[y][x] = Constants.BRIGHT_RED;
                } else {
                    board[y][x] = ' ';
                    colors[y][x] = Constants.RESET;
                }
            }
        }
        
        for (Fruit fruit : gameState.getFruits()) {
            Position pos = fruit.getPosition();
            if (pos.getX() >= 0 && pos.getX() < width && pos.getY() >= 0 && pos.getY() < height) {
                String symbol = fruit.getSymbol();
                if (symbol.length() > 0) {
                    board[pos.getY()][pos.getX()] = symbol.charAt(0);
                    colors[pos.getY()][pos.getX()] = getColorForFruit(fruit.getValue());
                }
            }
        }
        
        for (Snake snake : gameState.getSnakes()) {
            if (!snake.isAlive()) continue;
            
            List<Position> body = snake.getBody();
            String snakeColor = snake.getColor();
            
            for (int i = 0; i < body.size(); i++) {
                Position pos = body.get(i);
                if (pos.getX() >= 0 && pos.getX() < width && pos.getY() >= 0 && pos.getY() < height) {
                    if (i == 0) {
                        board[pos.getY()][pos.getX()] = '●';
                    } else {
                        board[pos.getY()][pos.getX()] = snake.getBodyChar();
                    }
                    colors[pos.getY()][pos.getX()] = snakeColor;
                }
            }
        }
        
        for (int y = 0; y < height; y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < width; x++) {
                line.append(colors[y][x]).append(board[y][x]).append(Constants.RESET);
            }
            TerminalUtils.printAt(startRow + y, startCol, line.toString());
        }
    }
    
    private String getColorForFruit(int value) {
        switch (value) {
            case 1: return Constants.BRIGHT_GREEN;
            case 3: return Constants.BRIGHT_YELLOW;
            case 5: return Constants.BRIGHT_MAGENTA;
            case 7: return Constants.BRIGHT_CYAN;
            default: return Constants.BRIGHT_WHITE;
        }
    }
    
    private void drawScoreboard(GameState gameState) {
        int startRow = 5;
        int startCol = 48;
        
        TerminalUtils.printAt(startRow, startCol, "╔═══════════════════════════╗", Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(startRow + 1, startCol, "║      SCOREBOARD           ║", Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(startRow + 2, startCol, "╠═══════════════════════════╣", Constants.BRIGHT_WHITE);
        
        List<Snake> sortedSnakes = new ArrayList<>(gameState.getSnakes());
        sortedSnakes.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        
        int row = startRow + 3;
        int rank = 1;
        for (Snake snake : sortedSnakes) {
            String status = snake.isAlive() ? "●" : "✗";
            String statusColor = snake.isAlive() ? Constants.BRIGHT_GREEN : Constants.BRIGHT_RED;
            String line = String.format("║ %d. %-10s %s %4d   ║", 
                rank++, 
                snake.getPlayerName().substring(0, Math.min(10, snake.getPlayerName().length())),
                status,
                snake.getScore());
            
            TerminalUtils.printAt(row, startCol, line, Constants.BRIGHT_WHITE);
            TerminalUtils.printAt(row, startCol + 17, status, statusColor);
            row++;
            
            if (rank > 8) break;
        }
        
        while (row < startRow + 11) {
            TerminalUtils.printAt(row++, startCol, "║                           ║", Constants.BRIGHT_WHITE);
        }
        
        TerminalUtils.printAt(row, startCol, "╠═══════════════════════════╣", Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(row + 1, startCol, String.format("║ Level: %-2d  Speed: %-7s║", 
            gameState.getLevel(), getSpeedName(gameState.getLevel())), Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(row + 2, startCol, String.format("║ Players: %-2d  Alive: %-2d   ║", 
            gameState.getSnakes().size(), gameState.getAliveSnakesCount()), Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(row + 3, startCol, "╚═══════════════════════════╝", Constants.BRIGHT_WHITE);
    }
    
    private String getSpeedName(int level) {
        switch (level) {
            case 1: return "NORMAL";
            case 2: return "FAST";
            default: return "EXTREME";
        }
    }
    
    private void drawControls() {
        int row = 26;
        String controls = "Controls: [WASD/↑↓←→] Move  [R] Ready  [Q] Quit  [ESC] Menu";
        TerminalUtils.printAt(row, 10, controls, Constants.BRIGHT_YELLOW);
    }
    
    private void drawNotification() {
        if (lastNotification != null) {
            long elapsed = System.currentTimeMillis() - notificationTime;
            if (elapsed < NOTIFICATION_DURATION) {
                int row = 27;
                int col = (80 - lastNotification.length()) / 2;
                TerminalUtils.printAt(row, col, lastNotification, Constants.BRIGHT_CYAN);
            } else {
                lastNotification = null;
            }
        }
    }
    
    public void showConnectionScreen() {
        TerminalUtils.clearScreen();
        TerminalUtils.printTitle();
        
        int row = 12;
        TerminalUtils.printAt(row, 25, "╔════════════════════════════╗", Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(row + 1, 25, "║    CONNECT TO SERVER       ║", Constants.BRIGHT_WHITE);
        TerminalUtils.printAt(row + 2, 25, "╚════════════════════════════╝", Constants.BRIGHT_WHITE);
    }
    
    public void showNotification(String message) {
        lastNotification = message;
        notificationTime = System.currentTimeMillis();
        TerminalUtils.beep();
    }
    
    public void showError(String error) {
        showNotification("ERROR: " + error);
    }
    
    public void showGameOver(String winner) {
        TerminalUtils.printGameOver(winner);
        showNotification("Game Over! Winner: " + winner);
    }
    
    public void cleanup() {
        TerminalUtils.clearScreen();
        TerminalUtils.showCursor();
    }
}