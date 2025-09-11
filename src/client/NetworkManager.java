package client;

import common.protocol.Message;
import java.io.*;

public class NetworkManager {
    private GameClient client;
    private Thread readerThread;
    private volatile boolean running;
    
    public NetworkManager(GameClient client) {
        this.client = client;
        this.running = false;
    }
    
    public void start(ObjectInputStream in) {
        running = true;
        readerThread = new Thread(() -> readMessages(in));
        readerThread.start();
    }
    
    private void readMessages(ObjectInputStream in) {
        while (running) {
            try {
                Message message = (Message) in.readObject();
                client.handleMessage(message);
            } catch (EOFException e) {
                break;
            } catch (IOException | ClassNotFoundException e) {
                if (running) {
                    System.err.println("Error reading from server: " + e.getMessage());
                }
                break;
            }
        }
        
        if (running) {
            System.out.println("\nConnection to server lost!");
            client.disconnect();
        }
    }
    
    public void stop() {
        running = false;
        if (readerThread != null) {
            try {
                readerThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}