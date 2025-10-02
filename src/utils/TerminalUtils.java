package utils;

import java.io.IOException;

public class TerminalUtils {
    
    public static void clearScreen() {
        System.out.print(Constants.CLEAR_SCREEN);
        System.out.flush();
    }
    
    public static void hideCursor() {
        System.out.print(Constants.HIDE_CURSOR);
        System.out.flush();
    }
    
    public static void showCursor() {
        System.out.print(Constants.SHOW_CURSOR);
        System.out.flush();
    }
    
    public static void moveCursor(int row, int col) {
        System.out.print(Constants.moveCursor(row, col));
        System.out.flush();
    }
    
    public static void printAt(int row, int col, String text) {
        moveCursor(row, col);
        System.out.print(text);
        System.out.flush();
    }
    
    public static void printAt(int row, int col, String text, String color) {
        moveCursor(row, col);
        System.out.print(color + text + Constants.RESET);
        System.out.flush();
    }
    
    public static void drawBox(int startRow, int startCol, int width, int height) {
        moveCursor(startRow, startCol);
        System.out.print(Constants.BORDER_TOP_LEFT);
        for (int i = 0; i < width - 2; i++) {
            System.out.print(Constants.BORDER_HORIZONTAL);
        }
        System.out.print(Constants.BORDER_TOP_RIGHT);
        
        for (int i = 1; i < height - 1; i++) {
            moveCursor(startRow + i, startCol);
            System.out.print(Constants.BORDER_VERTICAL);
            moveCursor(startRow + i, startCol + width - 1);
            System.out.print(Constants.BORDER_VERTICAL);
        }
        
        moveCursor(startRow + height - 1, startCol);
        System.out.print(Constants.BORDER_BOTTOM_LEFT);
        for (int i = 0; i < width - 2; i++) {
            System.out.print(Constants.BORDER_HORIZONTAL);
        }
        System.out.print(Constants.BORDER_BOTTOM_RIGHT);
        System.out.flush();
    }
    
    public static void printTitle() {
        String[] title = {
            " ███████╗███╗   ██╗ █████╗ ██╗  ██╗███████╗",
            " ██╔════╝████╗  ██║██╔══██╗██║ ██╔╝██╔════╝",
            " ███████╗██╔██╗ ██║███████║█████╔╝ █████╗  ",
            " ╚════██║██║╚██╗██║██╔══██║██╔═██╗ ██╔══╝  ",
            " ███████║██║ ╚████║██║  ██║██║  ██╗███████╗",
            " ╚══════╝╚═╝  ╚═══╝╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝",
            "        M U L T I P L A Y E R"
        };
        
        int row = 2;
        for (String line : title) {
            int col = (80 - line.length()) / 2;
            printAt(row++, col, line, Constants.BRIGHT_GREEN);
        }
    }
    
    public static void printGameOver(String winner) {
        String[] gameOver = {
            " ██████╗  █████╗ ███╗   ███╗███████╗     ██████╗ ██╗   ██╗███████╗██████╗ ",
            "██╔════╝ ██╔══██╗████╗ ████║██╔════╝    ██╔═══██╗██║   ██║██╔════╝██╔══██╗",
            "██║  ███╗███████║██╔████╔██║█████╗      ██║   ██║██║   ██║█████╗  ██████╔╝",
            "██║   ██║██╔══██║██║╚██╔╝██║██╔══╝      ██║   ██║╚██╗ ██╔╝██╔══╝  ██╔══██╗",
            "╚██████╔╝██║  ██║██║ ╚═╝ ██║███████╗    ╚██████╔╝ ╚████╔╝ ███████╗██║  ██║",
            " ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚═╝╚══════╝     ╚═════╝   ╚═══╝  ╚══════╝╚═╝  ╚═╝"
        };
        
        clearScreen();
        int row = 8;
        for (String line : gameOver) {
            int col = (80 - line.length()) / 2;
            printAt(row++, col, line, Constants.BRIGHT_RED);
        }
        
        if (winner != null) {
            String winnerText = "Winner: " + winner;
            printAt(row + 2, (80 - winnerText.length()) / 2, winnerText, Constants.BRIGHT_YELLOW);
        }
    }
    
    public static void enableRawMode() {
        try {
            String[] cmd = {"/bin/sh", "-c", "stty raw -echo < /dev/tty"};
            Runtime.getRuntime().exec(cmd).waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    public static void disableRawMode() {
        try {
            String[] cmd = {"/bin/sh", "-c", "stty -raw echo < /dev/tty"};
            Runtime.getRuntime().exec(cmd).waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    public static void beep() {
        System.out.print("\007");
        System.out.flush();
    }
}