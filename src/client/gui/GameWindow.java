package client.gui;

import common.Direction;
import common.GameState;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

public class GameWindow extends JFrame {
    private GamePanel gamePanel;
    private JLabel statusLabel;
    private Consumer<Direction> moveHandler;
    private Runnable readyHandler;
    private Runnable quitHandler;

    public GameWindow() {
        setTitle("🐍 Snake Multiplayer - GUI Edition");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (quitHandler != null) {
                    quitHandler.run();
                }
                dispose();
                System.exit(0);
            }
        });

        setupUI();
        setupKeyBindings();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));

        // Game panel
        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);

        // Status bar
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(40, 40, 40));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        statusLabel = new JLabel("Connecting...");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        JLabel controlsLabel = new JLabel("Controls: ↑↓←→ or WASD to move | R to ready | Q to quit");
        controlsLabel.setForeground(Color.LIGHT_GRAY);
        controlsLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        statusPanel.add(controlsLabel, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void setupKeyBindings() {
        JPanel contentPane = (JPanel) getContentPane();
        InputMap inputMap = contentPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = contentPane.getActionMap();

        // Arrow keys
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "moveUp");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "moveDown");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "moveLeft");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "moveRight");

        // WASD keys
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "moveUp");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "moveDown");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "moveLeft");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "moveRight");

        // Ready and quit
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "ready");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "quit");

        actionMap.put("moveUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (moveHandler != null) moveHandler.accept(Direction.UP);
            }
        });

        actionMap.put("moveDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (moveHandler != null) moveHandler.accept(Direction.DOWN);
            }
        });

        actionMap.put("moveLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (moveHandler != null) moveHandler.accept(Direction.LEFT);
            }
        });

        actionMap.put("moveRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (moveHandler != null) moveHandler.accept(Direction.RIGHT);
            }
        });

        actionMap.put("ready", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (readyHandler != null) {
                    readyHandler.run();
                    setStatus("Ready signal sent! Waiting for other players...");
                }
            }
        });

        actionMap.put("quit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (quitHandler != null) quitHandler.run();
                dispose();
                System.exit(0);
            }
        });
    }

    public void updateGameState(GameState gameState) {
        SwingUtilities.invokeLater(() -> {
            gamePanel.setGameState(gameState);
        });
    }

    public void setStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(status);
        });
    }

    public void showNotification(String message) {
        SwingUtilities.invokeLater(() -> {
            setStatus(message);
        });
    }

    public void showError(String error) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }

    public void showGameOver(String winner) {
        SwingUtilities.invokeLater(() -> {
            String message = winner != null ? "Game Over! Winner: " + winner : "Game Over!";
            JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void setMoveHandler(Consumer<Direction> handler) {
        this.moveHandler = handler;
    }

    public void setReadyHandler(Runnable handler) {
        this.readyHandler = handler;
    }

    public void setQuitHandler(Runnable handler) {
        this.quitHandler = handler;
    }

    public static String[] showConnectionDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

        JTextField ipField = new JTextField("localhost");
        JTextField portField = new JTextField("5000");
        JTextField nameField = new JTextField("Player");

        panel.add(new JLabel("Server IP:"));
        panel.add(ipField);
        panel.add(new JLabel("Port:"));
        panel.add(portField);
        panel.add(new JLabel("Your Name:"));
        panel.add(nameField);

        int result = JOptionPane.showConfirmDialog(null, panel,
            "Connect to Server", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            return new String[] {
                ipField.getText().trim().isEmpty() ? "localhost" : ipField.getText().trim(),
                portField.getText().trim().isEmpty() ? "5000" : portField.getText().trim(),
                nameField.getText().trim().isEmpty() ? "Player" : nameField.getText().trim()
            };
        }

        return null;
    }
}
