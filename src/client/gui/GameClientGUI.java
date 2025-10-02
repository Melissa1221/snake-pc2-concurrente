package client.gui;

import common.*;
import common.protocol.*;
import utils.Constants;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class GameClientGUI {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String playerId;
    private String playerName;
    private GameState gameState;
    private GameWindow window;
    private volatile boolean connected;
    private volatile boolean running;
    private Thread networkThread;

    public GameClientGUI() {
        this.connected = false;
        this.running = true;
    }

    public boolean connect(String serverIp, int port, String playerName) {
        try {
            this.playerName = playerName;
            socket = new Socket(serverIp, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            connected = true;

            // Start network listener thread
            startNetworkThread();

            // Send connect message
            Message connectMsg = new Message(MessageType.CONNECT);
            connectMsg.put("playerName", playerName);
            sendMessage(connectMsg);

            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "Failed to connect to server: " + e.getMessage(),
                "Connection Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void startNetworkThread() {
        networkThread = new Thread(() -> {
            try {
                while (connected && running) {
                    Message message = (Message) in.readObject();
                    handleMessage(message);
                }
            } catch (EOFException e) {
                if (connected) {
                    SwingUtilities.invokeLater(() -> {
                        window.showNotification("Server disconnected");
                    });
                }
            } catch (IOException | ClassNotFoundException e) {
                if (connected && running) {
                    SwingUtilities.invokeLater(() -> {
                        window.showError("Network error: " + e.getMessage());
                    });
                }
            } finally {
                connected = false;
            }
        });
        networkThread.setDaemon(true);
        networkThread.start();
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
                if (gameState != null && window != null) {
                    window.updateGameState(gameState);
                }
                break;

            case PLAYER_JOINED:
                String joinedName = message.get("playerName", String.class);
                String joinedId = message.get("playerId", String.class);

                if (window != null) {
                    window.showNotification(joinedName + " joined the game");
                }
                // Extract player ID if this is our join confirmation
                if (playerId == null && joinedName != null && joinedName.equals(playerName)) {
                    playerId = joinedId;
                }
                break;

            case PLAYER_LEFT:
                String leftId = message.get("playerId", String.class);
                if (window != null) {
                    window.showNotification("A player left the game");
                }
                break;

            case GAME_START:
                int level = message.get("level", Integer.class);
                if (window != null) {
                    window.showNotification("Game started! Level " + level);
                }
                break;

            case GAME_OVER:
                String winnerName = message.get("winnerName", String.class);
                if (window != null) {
                    window.showGameOver(winnerName);
                }
                break;

            case COLLISION:
                String collisionPlayerId = message.get("playerId", String.class);
                if (playerId != null && playerId.equals(collisionPlayerId) && window != null) {
                    window.showNotification("You crashed!");
                }
                break;

            case ERROR:
                String error = message.get("message", String.class);
                if (window != null) {
                    window.showError(error);
                }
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
        running = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    public void run() {
        // Show connection dialog
        String[] connectionInfo = GameWindow.showConnectionDialog();

        if (connectionInfo == null) {
            System.exit(0);
            return;
        }

        final String ip = connectionInfo[0];
        int portTemp;
        try {
            portTemp = Integer.parseInt(connectionInfo[1]);
        } catch (NumberFormatException e) {
            portTemp = Constants.DEFAULT_PORT;
        }
        final int port = portTemp;
        final String name = connectionInfo[2];

        // Create window FIRST before connecting
        window = new GameWindow();
        window.setStatus("Connecting to " + ip + ":" + port + "...");

        // Set up handlers
        window.setMoveHandler(this::sendMove);
        window.setReadyHandler(this::sendReady);
        window.setQuitHandler(this::disconnect);

        window.setVisible(true);

        // THEN connect to server (so window is ready to receive updates)
        if (connect(ip, port, name)) {
            window.setStatus("Connected! Press R to ready. Waiting for players...");
        } else {
            System.exit(1);
        }

        // Keep main thread alive
        while (running) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        disconnect();
    }

    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }

        GameClientGUI client = new GameClientGUI();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            client.disconnect();
        }));

        client.run();
    }
}
