package io.github.ovsyannikov;

import com.badlogic.gdx.graphics.Color;

public class GameSettings {
    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    public static final int DEFAULT_COLS = 10;
    public static final int DEFAULT_ROWS = 10;
    public static final int DEFAULT_MINES = 15;


    public static final Color CELL_HIDDEN_COLOR = new Color(0.2f, 0.4f, 0.8f, 1);
    public static final Color CELL_REVEALED_COLOR = new Color(0.8f, 0.8f, 0.8f, 1);
    public static final Color CELL_BORDER_COLOR = Color.BLACK;



    public static final String GAME_OVER_TEXT = "Game Over!";
    public static final String GAME_WON_TEXT = "You win!";



    public static Difficulty CURRENT_DIFFICULTY = Difficulty.BEGINNER;

    public enum Difficulty {
        BEGINNER,
        INTERMEDIATE,
        EXPERT
    }
    public static int getCols() {
        switch (CURRENT_DIFFICULTY) {
            case BEGINNER: return 9;
            case INTERMEDIATE: return 16;
            case EXPERT: return 16;
        }
        return DEFAULT_COLS;
    }

    public static int getRows() {
        switch (CURRENT_DIFFICULTY) {
            case BEGINNER: return 9;
            case INTERMEDIATE: return 16;
            case EXPERT: return 30;
        }
        return DEFAULT_ROWS;
    }

    public static int getMines() {
        switch (CURRENT_DIFFICULTY) {
            case BEGINNER: return 10;
            case INTERMEDIATE: return 40;
            case EXPERT: return 99;
        }
        return DEFAULT_MINES;
    }


}
