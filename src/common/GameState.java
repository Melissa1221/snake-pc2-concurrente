package common;

import java.io.Serializable;
import java.util.*;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Map<String, Snake> snakes;
    private List<Fruit> fruits;
    private int width;
    private int height;
    private int level;
    private boolean gameRunning;
    private long gameStartTime;
    private String winnerId;
    private int[][] walls;
    
    public GameState(int width, int height) {
        this.width = width;
        this.height = height;
        this.snakes = new HashMap<>();
        this.fruits = new ArrayList<>();
        this.level = 3; // Ponemos el level que queremos iniciar
        this.gameRunning = false;
        this.walls = new int[height][width];
        initializeWalls(); 
        /* 
        if (level == 1) {
            initializeWalls();  // solo bordes
        } else if (level == 2) {
            initializeWalls();      // primero bordes
            initializeLevel2();     // ahora paredes internas
        }*/
    }
    
    private void initializeWalls() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (i == 0 || i == height - 1 || j == 0 || j == width - 1) {
                    walls[i][j] = 1;
                } else {
                    walls[i][j] = 0;
                }
            }
        }
    }
    
   /*  private void initializeLevel2() {
    // paredes horizontales en la parte superior e inferior
    for (int i = 5; i < 10; i++) {
        setWall(i, height / 3, true);
        setWall(width - i - 1, height / 3, true);
    }

    for (int i = 5; i < 10; i++) {
        setWall(i, 2 * height / 3, true);
        setWall(width - i - 1, 2 * height / 3, true);
    }

    // pared vertical en el centro
    for (int i = height / 3 + 1; i < 2 * height / 3; i++) {
        setWall(width / 2, i, true);
    }
}*/


    public void addSnake(Snake snake) {
        snakes.put(snake.getPlayerId(), snake);
    }
    
    public void removeSnake(String playerId) {
        snakes.remove(playerId);
    }
    
    public Snake getSnake(String playerId) {
        return snakes.get(playerId);
    }
    
    public Collection<Snake> getSnakes() {
        // Return a copy to ensure proper serialization
        return new ArrayList<>(snakes.values());
    }
    
    public void addFruit(Fruit fruit) {
        fruits.add(fruit);
    }
    
    public void removeFruit(Fruit fruit) {
        fruits.remove(fruit);
    }
    
    public List<Fruit> getFruits() {
        return new ArrayList<>(fruits);
    }
    
    public boolean isPositionOccupied(Position pos) {
        if (isWall(pos)) return true;
        
        for (Snake snake : snakes.values()) {
            if (snake.collidesWith(pos)) {
                return true;
            }
        }
        
        for (Fruit fruit : fruits) {
            if (fruit.getPosition().equals(pos)) {
                return true;
            }
        }
        
        return false;
    }
    
    public boolean isWall(Position pos) {
        if (pos.getX() < 0 || pos.getX() >= width || 
            pos.getY() < 0 || pos.getY() >= height) {
            return true;
        }
        return walls[pos.getY()][pos.getX()] == 1;
    }
    
    public void setWall(int x, int y, boolean isWall) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            walls[y][x] = isWall ? 1 : 0;
        }
    }
    
    public Fruit checkFruitCollision(Position head) {
        for (Fruit fruit : fruits) {
            if (fruit.getPosition().equals(head)) {
                return fruit;
            }
        }
        return null;
    }
    
    public boolean checkSnakeCollision(String playerId, Position head) {
        for (Snake snake : snakes.values()) {
            if (!snake.getPlayerId().equals(playerId) && snake.collidesWith(head)) {
                return true;
            }
        }
        return false;
    }
    
    public Position getRandomEmptyPosition() {
        Random random = new Random();
        Position pos;
        int attempts = 0;
        do {
            pos = new Position(
                1 + random.nextInt(width - 2),
                1 + random.nextInt(height - 2)
            );
            attempts++;
            if (attempts > 1000) return null;
        } while (isPositionOccupied(pos));
        return pos;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
    
    public boolean isGameRunning() {
        return gameRunning;
    }
    
    public void setGameRunning(boolean gameRunning) {
        this.gameRunning = gameRunning;
        if (gameRunning) {
            this.gameStartTime = System.currentTimeMillis();
        }
    }
    
    public long getGameStartTime() {
        return gameStartTime;
    }
    
    public String getWinnerId() {
        return winnerId;
    }
    
    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }
    
    public int[][] getWalls() {
        return walls;
    }
    
    public int getAliveSnakesCount() {
        return (int) snakes.values().stream().filter(Snake::isAlive).count();
    }
}