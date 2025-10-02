package server;

import common.*;
import common.protocol.*;
import java.util.*;
import utils.Constants;

public class GameLogic {
    private GameServer server;
    private Random random;
    private int fruitIdCounter = 0;
    
    public GameLogic(GameServer server) {
        this.server = server;
        this.random = new Random();
    }
    
    public void updateGame() {
        GameState gameState = server.getGameState();

        if (!gameState.isGameRunning()) return;

        // Update directions first
        for (Snake snake : gameState.getSnakes()) {
            if (snake.isAlive()) {
                snake.updateDirection();
            }
        }

        // Then move and check collisions
        for (Snake snake : gameState.getSnakes()) {
            if (!snake.isAlive()) continue;

            Position oldHead = snake.getHead();
            snake.move();
            Position newHead = snake.getHead();

            // Check wall collision
            if (gameState.isWall(newHead)) {
                handleCollision(snake, "wall");
                continue;
            }

            // Check self collision
            if (snake.checkSelfCollision()) {
                handleCollision(snake, "self");
                continue;
            }

            // Check collision with other snakes
            if (gameState.checkSnakeCollision(snake.getPlayerId(), newHead)) {
                handleCollision(snake, "snake");
                continue;
            }

            // Check fruit collision
            Fruit eatenFruit = gameState.checkFruitCollision(newHead);
            if (eatenFruit != null) {
                handleFruitEaten(snake, eatenFruit);
            } else {
                snake.removeTail();
            }
        }

        maintainFruits();

        checkGameOver();
    }
    
    private void handleCollision(Snake snake, String collisionType) {
        snake.setAlive(false);

        Message collisionMsg = new Message(MessageType.COLLISION);
        collisionMsg.put("playerId", snake.getPlayerId());
        collisionMsg.put("collisionType", collisionType);
        server.broadcastMessage(collisionMsg);

        System.out.println("Player " + snake.getPlayerName() + " collided with " + collisionType);
    }
    
    private void handleFruitEaten(Snake snake, Fruit fruit) {
        GameState gameState = server.getGameState();
        
        snake.grow(fruit.getValue());
        gameState.removeFruit(fruit);
        
        Message fruitMsg = new Message(MessageType.FRUIT_EATEN);
        fruitMsg.put("playerId", snake.getPlayerId());
        fruitMsg.put("fruitId", fruit.getId());
        fruitMsg.put("value", fruit.getValue());
        fruitMsg.put("newScore", snake.getScore());
        server.broadcastMessage(fruitMsg);
    }
    
    private void maintainFruits() {
        GameState gameState = server.getGameState();
        int currentFruits = gameState.getFruits().size();
        int targetFruits = (gameState.getLevel() == 1) ? Constants.MIN_FRUITS : Constants.MAX_FRUITS;
        
        while (currentFruits < targetFruits) {
            Position pos = gameState.getRandomEmptyPosition();
            if (pos != null) {
                int value = getRandomFruitValue();
                Fruit fruit = new Fruit(pos, value);
                gameState.addFruit(fruit);
                currentFruits++;
            } else {
                break;
            }
        }
    }
    
    private int getRandomFruitValue() {
        double rand = random.nextDouble();
        double cumulative = 0;
        
        for (int i = 0; i < Constants.FRUIT_VALUES.length; i++) {
            cumulative += Constants.FRUIT_PROBABILITIES[i];
            if (rand < cumulative) {
                return Constants.FRUIT_VALUES[i];
            }
        }
        return Constants.FRUIT_VALUES[0];
    }
    
    private void checkGameOver() {
        GameState gameState = server.getGameState();
        int aliveCount = gameState.getAliveSnakesCount();
        
        if (aliveCount <= 1) {
            gameState.setGameRunning(false);
            
            Snake winner = null;
            int highestScore = -1;
            for (Snake snake : gameState.getSnakes()) {
                if (snake.getScore() > highestScore) {
                    highestScore = snake.getScore();
                    winner = snake;
                }
            }
            
            if (winner != null) {
                gameState.setWinnerId(winner.getPlayerId());
            }
            
            Message gameOverMsg = new Message(MessageType.GAME_OVER);
            gameOverMsg.put("winnerId", gameState.getWinnerId());
            gameOverMsg.put("winnerName", winner != null ? winner.getPlayerName() : "Nobody");
            
            Map<String, Integer> scores = new HashMap<>();
            for (Snake snake : gameState.getSnakes()) {
                scores.put(snake.getPlayerName(), snake.getScore());
            }
            gameOverMsg.put("finalScores", scores);
            
            server.broadcastMessage(gameOverMsg);
            
            System.out.println("Game Over! Winner: " + (winner != null ? winner.getPlayerName() : "Nobody"));
        }
    }
    
    public void initializeLevel(int level) {
        GameState gameState = server.getGameState();
        gameState.setLevel(level);
        
        if (level == 1) {
            initializeLevel1();
        } else if (level == 2) {
            initializeLevel2();
        }
        
        maintainFruits();
    }
    
    private void initializeLevel1() {
    }
    
    private void initializeLevel2() {
        GameState gameState = server.getGameState();
        int width = gameState.getWidth();
        int height = gameState.getHeight();
        
        for (int i = 5; i < 10; i++) {
            gameState.setWall(i, height / 3, true);
            gameState.setWall(width - i - 1, height / 3, true);
        }
        
        for (int i = 5; i < 10; i++) {
            gameState.setWall(i, 2 * height / 3, true);
            gameState.setWall(width - i - 1, 2 * height / 3, true);
        }
        
        for (int i = height / 3 + 1; i < 2 * height / 3; i++) {
            gameState.setWall(width / 2, i, true);
        }
    }



}