package client;

import client.ui.*;
import common.*;
import common.protocol.*;
import utils.Constants;
import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.concurrent.*;

public class GameClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String playerId;
    private String playerName;
    private GameState gameState;
    private GameRenderer renderer;
    private InputHandler inputHandler;
    private NetworkManager networkManager;
    private volatile boolean connected;
    private volatile boolean running;
    
    public GameClient() {
        this.connected = false;
        this.running = true;
        this.renderer = new GameRenderer(this);
        this.inputHandler = new InputHandler(this);
        this.networkManager = new NetworkManager(this);
    }
    
    public boolean connect(String serverIp, int port, String playerName) {
        try {
            this.playerName = playerName;
            socket = new Socket(serverIp, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            connected = true;
            
            networkManager.start(in);
            
            Message connectMsg = new Message(MessageType.CONNECT);
            connectMsg.put("playerName", playerName);
            sendMessage(connectMsg);
            
            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }
    
    public void disconnect() {
        if (connected) {
            Message disconnectMsg = new Message(MessageType.DISCONNECT);
            sendMessage(disconnectMsg);
            close();
        }
    }
    
    public void sendMessage(Message message) {
        if (!connected || out == null) return;
        
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.err.println("Error sending message: " + e.getMessage());
            close();
        }
    }
    
    public void handleMessage(Message message) {
        switch (message.getType()) {
            case GAME_STATE:
                gameState = message.get("gameState", GameState.class);
                if (gameState != null) {
                    renderer.render();
                }
                break;
                
            case PLAYER_JOINED:
                String joinedName = message.get("playerName", String.class);
                renderer.showNotification(joinedName + " joined the game");
                break;
                
            case PLAYER_LEFT:
                String leftId = message.get("playerId", String.class);
                renderer.showNotification("A player left the game");
                break;
                
            case GAME_START:
                int level = message.get("level", Integer.class);
                renderer.showNotification("Game started! Level " + level);
                break;
                
            case GAME_OVER:
                String winnerName = message.get("winnerName", String.class);
                renderer.showGameOver(winnerName);
                break;
                
            case COLLISION:
                String collisionPlayerId = message.get("playerId", String.class);
                if (playerId != null && playerId.equals(collisionPlayerId)) {
                    renderer.showNotification("You crashed!");
                }
                break;
                
            case ERROR:
                String error = message.get("message", String.class);
                renderer.showError(error);
                break;
                
            default:
                break;
        }
    }
    
    public void sendMove(Direction direction) {
        if (!connected) return;
        
        Message moveMsg = new Message(MessageType.MOVE);
        moveMsg.put("direction", direction);
        sendMessage(moveMsg);
    }
    
    public void sendReady() {
        if (!connected) return;
        
        Message readyMsg = new Message(MessageType.PLAYER_READY);
        sendMessage(readyMsg);
    }
    
    private void close() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    public void run() {
        renderer.showConnectionScreen();
        
        Scanner scanner = new Scanner(System.in);
        
        while (running) {
            if (!connected) {
                System.out.print("\nEnter server IP (or 'localhost'): ");
                String ip = scanner.nextLine().trim();
                if (ip.isEmpty()) ip = "localhost";
                
                System.out.print("Enter port (default 5000): ");
                String portStr = scanner.nextLine().trim();
                int port = Constants.DEFAULT_PORT;
                if (!portStr.isEmpty()) {
                    try {
                        port = Integer.parseInt(portStr);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid port, using default: " + Constants.DEFAULT_PORT);
                    }
                }
                
                System.out.print("Enter your name: ");
                String name = scanner.nextLine().trim();
                if (name.isEmpty()) name = "Player";
                
                System.out.println("\nConnecting to " + ip + ":" + port + "...");
                
                if (connect(ip, port, name)) {
                    System.out.println("Connected successfully!");
                    System.out.println("\nControls:");
                    System.out.println("  WASD or Arrow Keys - Move");
                    System.out.println("  R - Ready to start");
                    System.out.println("  Q - Quit");
                    System.out.println("\nPress R when ready to start the game!");

                    // Enable raw mode for immediate key capture
                    utils.TerminalUtils.enableRawMode();
                    utils.TerminalUtils.hideCursor();

                    inputHandler.start();
                } else {
                    System.out.println("Failed to connect. Press Enter to retry or type 'quit' to exit.");
                    String retry = scanner.nextLine();
                    if (retry.equalsIgnoreCase("quit")) {
                        running = false;
                    }
                }
            } else {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        if (connected) {
            disconnect();
        }
        inputHandler.stop();
        networkManager.stop();
        renderer.cleanup();

        // Restore terminal settings
        utils.TerminalUtils.disableRawMode();
        utils.TerminalUtils.showCursor();
    }
    
    public boolean isConnected() {
        return connected;
    }
    
    public GameState getGameState() {
        return gameState;
    }
    
    public String getPlayerId() {
        return playerId;
    }
    
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
    
    public void stop() {
        running = false;
        utils.TerminalUtils.disableRawMode();
        utils.TerminalUtils.showCursor();
        disconnect();
    }
    
    public static void main(String[] args) {
        GameClient client = new GameClient();
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            client.stop();
        }));
        
        client.run();
    }
}