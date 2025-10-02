package common;

import java.io.Serializable;

public enum Direction implements Serializable {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    NONE;
    
    public Direction opposite() {
        switch (this) {
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            case LEFT:
                return RIGHT;
            case RIGHT:
                return LEFT;
            default:
                return NONE;
        }
    }
    
    public boolean isOpposite(Direction other) {
        return this.opposite() == other;
    }
    
    public static Direction fromKey(char key) {
        switch (Character.toLowerCase(key)) {
            case 'w':
                return UP;
            case 's':
                return DOWN;
            case 'a':
                return LEFT;
            case 'd':
                return RIGHT;
            default:
                return NONE;
        }
    }
    
    public static Direction fromArrowKey(String keyCode) {
        switch (keyCode) {
            case "\033[A":
                return UP;
            case "\033[B":
                return DOWN;
            case "\033[D":
                return LEFT;
            case "\033[C":
                return RIGHT;
            default:
                return NONE;
        }
    }
}