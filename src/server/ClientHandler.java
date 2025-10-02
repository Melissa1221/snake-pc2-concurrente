package server;

import common.protocol.*;
import java.io.*;
import java.net.*;

public class ClientHandler {
    private Socket socket;
    private String playerId;
    private GameServer server;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread readerThread;
    private volatile boolean running;
    
    public ClientHandler(Socket socket, String playerId, GameServer server) {
        this.socket = socket;
        this.playerId = playerId;
        this.server = server;
        this.running = false;
    }
    
    public void start() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            running = true;
            
            readerThread = new Thread(this::readMessages);
            readerThread.start();
        } catch (IOException e) {
            System.err.println("Error starting client handler for " + playerId + ": " + e.getMessage());
            close();
        }
    }
    
    private void readMessages() {
        while (running) {
            try {
                Message message = (Message) in.readObject();
                message.setSenderId(playerId);
                server.handleClientMessage(playerId, message);
            } catch (EOFException e) {
                break;
            } catch (IOException | ClassNotFoundException e) {
                if (running) {
                    System.err.println("Error reading from " + playerId + ": " + e.getMessage());
                }
                break;
            }
        }
        server.removeClient(playerId);
    }
    
    public void sendMessage(Message message) {
        if (!running || out == null) return;

        try {
            out.writeObject(message);
            out.flush();
            out.reset(); // Clear ObjectOutputStream cache to avoid sending stale object references
        } catch (IOException e) {
            System.err.println("Error sending message to " + playerId + ": " + e.getMessage());
            close();
        }
    }
    
    public void close() {
        running = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection for " + playerId + ": " + e.getMessage());
        }
    }
    
    public String getPlayerId() {
        return playerId;
    }
    
    public boolean isRunning() {
        return running;
    }
}