package common;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Snake implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String playerId;
    private String playerName;
    private LinkedList<Position> body;
    private Direction currentDirection;
    private Direction nextDirection;
    private int score;
    private boolean alive;
    private char bodyChar;
    private String color;
    
    public Snake(String playerId, String playerName, Position startPosition, char bodyChar, String color) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.body = new LinkedList<>();
        this.body.add(startPosition);
        // Start with RIGHT direction so snakes don't crash immediately
        this.currentDirection = Direction.RIGHT;
        this.nextDirection = Direction.RIGHT;
        this.score = 0;
        this.alive = true;
        this.bodyChar = bodyChar;
        this.color = color;

        // Build initial body extending to the left
        for (int i = 1; i <= 3; i++) {
            body.add(new Position(startPosition.getX() - i, startPosition.getY()));
        }
    }
    
    public void move() {
        if (!alive) return;

        Position head = getHead();
        Position newHead = head.move(currentDirection);
        body.addFirst(newHead);
    }
    
    public void grow(int amount) {
        Position tail = body.getLast();
        for (int i = 0; i < amount; i++) {
            body.addLast(new Position(tail));
        }
        score += amount;
    }
    
    public void removeTail() {
        if (body.size() > 1) {
            body.removeLast();
        }
    }
    
    public boolean checkSelfCollision() {
        Position head = getHead();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }
    
    public boolean collidesWith(Position pos) {
        for (Position segment : body) {
            if (segment.equals(pos)) {
                return true;
            }
        }
        return false;
    }
    
    public void setDirection(Direction newDirection) {
        if (alive && !currentDirection.isOpposite(newDirection) && newDirection != Direction.NONE) {
            this.nextDirection = newDirection;
        }
    }
    
    public void updateDirection() {
        if (nextDirection != Direction.NONE && !currentDirection.isOpposite(nextDirection)) {
            currentDirection = nextDirection;
        }
    }
    
    public Position getHead() {
        return body.isEmpty() ? null : body.getFirst();
    }
    
    public List<Position> getBody() {
        return new LinkedList<>(body);
    }
    
    public String getPlayerId() {
        return playerId;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public Direction getCurrentDirection() {
        return currentDirection;
    }
    
    public int getScore() {
        return score;
    }
    
    public boolean isAlive() {
        return alive;
    }
    
    public void setAlive(boolean alive) {
        this.alive = alive;
    }
    
    public char getBodyChar() {
        return bodyChar;
    }
    
    public String getColor() {
        return color;
    }
    
    public int getLength() {
        return body.size();
    }
}