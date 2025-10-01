package client.ui;

import client.GameClient;
import common.Direction;
import java.io.*;

public class InputHandler {
    private GameClient client;
    private Thread inputThread;
    private volatile boolean running;
    
    public InputHandler(GameClient client) {
        this.client = client;
        this.running = false;
    }
    
    public void start() {
        running = true;
        inputThread = new Thread(this::handleInput);
        inputThread.start();
    }
    
    private void handleInput() {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            
            while (running && client.isConnected()) {
                if (reader.ready()) {
                    int key = reader.read();
                    processKey((char) key);
                }
                Thread.sleep(50);
            }
        } catch (IOException | InterruptedException e) {
            if (running) {
                System.err.println("Input handler error: " + e.getMessage());
            }
        }
    }
    
    private void processKey(char key) {
        Direction direction = Direction.fromKey(key);
        
        if (direction != Direction.NONE) {
            client.sendMove(direction);
        } else {
            switch (Character.toLowerCase(key)) {
                case 'r':
                    client.sendReady();
                    // Don't print in raw mode - interferes with rendering
                    break;
                case 'q':
                    // Don't print in raw mode - just quit
                    client.stop();
                    break;
                case '\033':
                    handleEscapeSequence();
                    break;
            }
        }
    }
    
    private void handleEscapeSequence() {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            if (reader.ready()) {
                char next = (char) reader.read();
                if (next == '[') {
                    if (reader.ready()) {
                        char arrow = (char) reader.read();
                        Direction direction = null;
                        switch (arrow) {
                            case 'A': direction = Direction.UP; break;
                            case 'B': direction = Direction.DOWN; break;
                            case 'C': direction = Direction.RIGHT; break;
                            case 'D': direction = Direction.LEFT; break;
                        }
                        if (direction != null) {
                            client.sendMove(direction);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading arrow key: " + e.getMessage());
        }
    }
    
    public void stop() {
        running = false;
        if (inputThread != null) {
            try {
                inputThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}