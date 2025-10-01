package utils;

public class Constants {
    
    public static final int DEFAULT_PORT = 5000;
    
    public static final int BOARD_WIDTH = 40;
    public static final int BOARD_HEIGHT = 20;
    
    public static final int GAME_SPEED_SLOW = 1000;   // 1 movimiento por segundo
    public static final int GAME_SPEED_NORMAL = 800;  // ~1.25 movimientos por segundo
    public static final int GAME_SPEED_FAST = 500;
    public static final int GAME_SPEED_EXTREME = 300;
    
    public static final int MAX_PLAYERS = 4;
    public static final int MIN_PLAYERS = 2;
    
    public static final int MAX_FRUITS = 5;
    public static final int MIN_FRUITS = 3;
    
    public static final int[] FRUIT_VALUES = {1, 3, 5, 7};
    public static final double[] FRUIT_PROBABILITIES = {0.4, 0.3, 0.2, 0.1};
    
    public static final char[] PLAYER_CHARS = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'};
    
    public static final String RESET = "\033[0m";
    public static final String BOLD = "\033[1m";
    public static final String UNDERLINE = "\033[4m";
    public static final String BLINK = "\033[5m";
    
    public static final String BLACK = "\033[30m";
    public static final String RED = "\033[31m";
    public static final String GREEN = "\033[32m";
    public static final String YELLOW = "\033[33m";
    public static final String BLUE = "\033[34m";
    public static final String MAGENTA = "\033[35m";
    public static final String CYAN = "\033[36m";
    public static final String WHITE = "\033[37m";
    
    public static final String BRIGHT_BLACK = "\033[90m";
    public static final String BRIGHT_RED = "\033[91m";
    public static final String BRIGHT_GREEN = "\033[92m";
    public static final String BRIGHT_YELLOW = "\033[93m";
    public static final String BRIGHT_BLUE = "\033[94m";
    public static final String BRIGHT_MAGENTA = "\033[95m";
    public static final String BRIGHT_CYAN = "\033[96m";
    public static final String BRIGHT_WHITE = "\033[97m";
    
    public static final String BG_BLACK = "\033[40m";
    public static final String BG_RED = "\033[41m";
    public static final String BG_GREEN = "\033[42m";
    public static final String BG_YELLOW = "\033[43m";
    public static final String BG_BLUE = "\033[44m";
    public static final String BG_MAGENTA = "\033[45m";
    public static final String BG_CYAN = "\033[46m";
    public static final String BG_WHITE = "\033[47m";
    
    public static final String[] PLAYER_COLORS = {
        "\033[38;5;46m",   // Bright Green
        "\033[38;5;39m",   // Bright Blue
        "\033[38;5;201m",  // Hot Pink
        "\033[38;5;226m",  // Yellow
        "\033[38;5;208m",  // Orange
        "\033[38;5;165m",  // Purple
        "\033[38;5;51m",   // Cyan
        "\033[38;5;196m"   // Red
    };
    
    public static final String CLEAR_SCREEN = "\033[H\033[2J";
    public static final String CURSOR_HOME = "\033[H";
    public static final String HIDE_CURSOR = "\033[?25l";
    public static final String SHOW_CURSOR = "\033[?25h";
    
    public static String moveCursor(int row, int col) {
        return String.format("\033[%d;%dH", row, col);
    }
    
    public static final String SNAKE_HEAD = "●";
    public static final String SNAKE_BODY = "█";
    public static final String SNAKE_TAIL = "▓";
    public static final String WALL = "▓";
    public static final String EMPTY = " ";
    
    public static final String BORDER_TOP_LEFT = "╔";
    public static final String BORDER_TOP_RIGHT = "╗";
    public static final String BORDER_BOTTOM_LEFT = "╚";
    public static final String BORDER_BOTTOM_RIGHT = "╝";
    public static final String BORDER_HORIZONTAL = "═";
    public static final String BORDER_VERTICAL = "║";
    public static final String BORDER_T_DOWN = "╦";
    public static final String BORDER_T_UP = "╩";
    public static final String BORDER_T_RIGHT = "╠";
    public static final String BORDER_T_LEFT = "╣";
    public static final String BORDER_CROSS = "╬";
}