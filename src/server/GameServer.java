package server;

import common.*;
import common.protocol.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import utils.Constants;

public class GameServer {
    private ServerSocket serverSocket;
    private ExecutorService clientThreadPool;
    private Map<String, ClientHandler> clients;
    private GameState gameState;
    private GameLogic gameLogic;
    private ScheduledExecutorService gameLoop;
    private boolean running;
    private int port;
    private int playerCounter = 0;
    
    public GameServer(int port) {
        this.port = port;
        this.clients = new ConcurrentHashMap<>();
        this.clientThreadPool = Executors.newCachedThreadPool();
        this.gameState = new GameState(Constants.BOARD_WIDTH, Constants.BOARD_HEIGHT);
        this.gameLogic = new GameLogic(this);
        this.running = false;
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            
            System.out.println("╔══════════════════════════════════════╗");
            System.out.println("║      SNAKE MULTIPLAYER SERVER        ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║ Server started on port " + port + "          ║");
            System.out.println("║ Waiting for players...               ║");
            System.out.println("╚══════════════════════════════════════╝");
            
            startGameLoop();
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    handleNewConnection(clientSocket);
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }
    
    private void handleNewConnection(Socket clientSocket) {
        clientThreadPool.execute(() -> {
            try {
                String playerId = "player_" + (++playerCounter);
                ClientHandler handler = new ClientHandler(clientSocket, playerId, this);
                clients.put(playerId, handler);
                handler.start();
            } catch (Exception e) {
                System.err.println("Error handling new connection: " + e.getMessage());
            }
        });
    }
    
    public void handleClientMessage(String playerId, Message message) {
        switch (message.getType()) {
            case CONNECT:
                handleConnect(playerId, message);
                break;
            case DISCONNECT:
                handleDisconnect(playerId);
                break;
            case MOVE:
                handleMove(playerId, message);
                break;
            case PLAYER_READY:
                handlePlayerReady(playerId);
                break;
            case CHAT:
                broadcastMessage(message);
                break;
            default:
                break;
        }
    }
    
    private void handleConnect(String playerId, Message message) {
        String playerName = message.get("playerName", String.class);
        if (playerName == null) playerName = "Player " + playerCounter;
        
        if (clients.size() > Constants.MAX_PLAYERS) {
            Message errorMsg = new Message(MessageType.ERROR);
            errorMsg.put("message", "Server is full");
            sendToClient(playerId, errorMsg);
            removeClient(playerId);
            return;
        }
        
        // Calculate safe starting positions for each player
        // Each snake has 4 segments (head + 3 body), body extends to the left
        // So we need at least X=5 to avoid left wall (positions 5,4,3,2 with wall at 0)
        Position startPos;
        int playerIndex = playerCounter - 1; // 0-based index

        switch (playerIndex % 4) {
            case 0: // Top-left area - safe distance from walls
                startPos = new Position(10, 5);
                break;
            case 1: // Top-right area - safe distance from walls
                startPos = new Position(Constants.BOARD_WIDTH - 10, 5);
                break;
            case 2: // Bottom-left area - safe distance from walls
                startPos = new Position(10, Constants.BOARD_HEIGHT - 6);
                break;
            case 3: // Bottom-right area - safe distance from walls
                startPos = new Position(Constants.BOARD_WIDTH - 10, Constants.BOARD_HEIGHT - 6);
                break;
            default:
                startPos = new Position(15, 10);
        }

        char bodyChar = Constants.PLAYER_CHARS[playerCounter % Constants.PLAYER_CHARS.length];
        String color = Constants.PLAYER_COLORS[playerCounter % Constants.PLAYER_COLORS.length];

        Snake snake = new Snake(playerId, playerName, startPos, bodyChar, color);
        gameState.addSnake(snake);


        // First, send player ID to the connecting client
        Message yourIdMsg = new Message(MessageType.PLAYER_JOINED);
        yourIdMsg.put("playerId", playerId);
        yourIdMsg.put("playerName", playerName);
        yourIdMsg.put("bodyChar", bodyChar);
        yourIdMsg.put("color", color);
        sendToClient(playerId, yourIdMsg);

        // Then broadcast to all other clients
        Message joinedMsg = new Message(MessageType.PLAYER_JOINED);
        joinedMsg.put("playerId", playerId);
        joinedMsg.put("playerName", playerName);
        joinedMsg.put("bodyChar", bodyChar);
        joinedMsg.put("color", color);

        for (String clientId : clients.keySet()) {
            if (!clientId.equals(playerId)) {
                sendToClient(clientId, joinedMsg);
            }
        }

        // Send current state to ALL clients when a new player joins
        // Small delay to ensure snake is fully added
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        broadcastGameState();

        System.out.println("Player connected: " + playerName + " (" + playerId + ")");
    }
    
    private void handleDisconnect(String playerId) {
        removeClient(playerId);
    }
    
    private void handleMove(String playerId, Message message) {
        Direction direction = message.get("direction", Direction.class);
        if (direction != null) {
            if (gameState.getLevel() == 3) { // Agregamos esta parte para invertir los controles si es level 3
                direction = direction.opposite();
            }
            Snake snake = gameState.getSnake(playerId);
            if (snake != null && snake.isAlive()) {
                snake.setDirection(direction);
            }
        }
    }
    
    private void handlePlayerReady(String playerId) {
        if (clients.size() >= Constants.MIN_PLAYERS && !gameState.isGameRunning()) {
            startGame();
        }
    }
    
    private void startGame() {
        Message startMsg = new Message(MessageType.GAME_START);
        startMsg.put("level", gameState.getLevel());
        broadcastMessage(startMsg);

        System.out.println("Game starting with " + clients.size() + " players...");

        // Initialize level and broadcast initial state
        gameLogic.initializeLevel(gameState.getLevel());
        broadcastGameState();

        // Delay before actually starting the game loop
        new Thread(() -> {
            try {
                Thread.sleep(2000); // 2 second delay
                gameState.setGameRunning(true);
                System.out.println("Game started!");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    private void startGameLoop() {
        gameLoop = Executors.newScheduledThreadPool(1);
        gameLoop.scheduleAtFixedRate(() -> {
            if (gameState.isGameRunning()) {
                gameLogic.updateGame();
                broadcastGameState();
            }
        }, 0, Constants.GAME_SPEED_NORMAL, TimeUnit.MILLISECONDS);
    }
    
    public void broadcastMessage(Message message) {
        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }
    
    public void broadcastGameState() {
        // Send a fresh message to each client to avoid ObjectOutputStream caching
        for (ClientHandler client : clients.values()) {
            Message stateMsg = new Message(MessageType.GAME_STATE);
            stateMsg.put("gameState", gameState);
            client.sendMessage(stateMsg);
        }
    }
    
    public void sendToClient(String playerId, Message message) {
        ClientHandler client = clients.get(playerId);
        if (client != null) {
            client.sendMessage(message);
        }
    }
    
    public void sendGameState(String playerId) {
        Message stateMsg = new Message(MessageType.GAME_STATE);
        stateMsg.put("gameState", gameState);
        sendToClient(playerId, stateMsg);
    }
    
    public void removeClient(String playerId) {
        ClientHandler client = clients.remove(playerId);
        if (client != null) {
            client.close();
            gameState.removeSnake(playerId);
            
            Message leftMsg = new Message(MessageType.PLAYER_LEFT);
            leftMsg.put("playerId", playerId);
            broadcastMessage(leftMsg);
            
            System.out.println("Player disconnected: " + playerId);
            
            if (clients.isEmpty() && gameState.isGameRunning()) {
                gameState.setGameRunning(false);
                System.out.println("All players disconnected. Game stopped.");
            }
        }
    }
    
    public GameState getGameState() {
        return gameState;
    }
    
    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
            if (gameLoop != null) gameLoop.shutdown();
            clientThreadPool.shutdown();
            for (ClientHandler client : clients.values()) {
                client.close();
            }
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        int port = Constants.DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number. Using default: " + Constants.DEFAULT_PORT);
            }
        }
        
        GameServer server = new GameServer(port);
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.stop();
        }));
        
        server.start();
    }
}