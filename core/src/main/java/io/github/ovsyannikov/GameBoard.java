package io.github.ovsyannikov;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.TimeUtils;

public class GameBoard {
    private final int cols;
    private final int rows;
    private final int mineCount;
    private Cell[][] cells;
    private boolean gameOver;
    private boolean gameWon;
    private boolean firstClick;
    private long startTime;
    private int flagsPlaced;
    private float cellSize;
    private float boardWidth;
    private float boardHeight;
    private float offsetX;
    private float offsetY;
    private BitmapFont font;
    private GameEndListener endListener;
    private long endTime;
    private boolean paused;
    private long pauseStartTime;
    private long totalPausedTime;

    public GameBoard(int cols, int rows, int mineCount) {
        this.cols = cols;
        this.rows = rows;
        this.mineCount = mineCount;
        this.cells = new Cell[rows][cols];
        this.gameOver = false;
        this.gameWon = false;
        this.firstClick = true;
        this.flagsPlaced = 0;
        this.paused = false;
        this.pauseStartTime = 0;
        this.totalPausedTime = 0;
        this.font = new BitmapFont();
        this.font.getData().setScale(4.0f);

        initializeBoard();
        calculateBoardDimensions();
    }

    public void setGameEndListener(GameEndListener listener) {
        this.endListener = listener;
    }

    public int getCols() {
        return cols;
    }

    public int getRows() {
        return rows;
    }

    public int getMineCount() {
        return mineCount;
    }

    public void setPaused(boolean paused) {
        if (this.paused != paused) {
            this.paused = paused;
            if (paused) {
                pauseStartTime = TimeUtils.millis();
            } else {
                totalPausedTime += TimeUtils.millis() - pauseStartTime;
            }
        }
    }

    private void initializeBoard() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                cells[y][x] = new Cell(x, y);
            }
        }
    }

    public void calculateBoardDimensions() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        cellSize = Math.min(screenWidth / (cols + 2), screenHeight / (rows + 4));
        boardWidth = cols * cellSize;
        boardHeight = rows * cellSize;
        offsetX = (screenWidth - boardWidth) / 2;
        offsetY = (screenHeight - boardHeight) / 2 + 50;
    }

    public void placeMines(int firstClickX, int firstClickY) {
        int minesPlaced = 0;

        while (minesPlaced < mineCount) {
            int x = (int)(Math.random() * cols);
            int y = (int)(Math.random() * rows);

            if ((x >= firstClickX - 1 && x <= firstClickX + 1) &&
                (y >= firstClickY - 1 && y <= firstClickY + 1)) {
                continue;
            }

            if (!cells[y][x].isMine()) {
                cells[y][x].setMine(true);
                minesPlaced++;
            }
        }

        calculateNumbers();
        startTime = TimeUtils.millis();
    }

    private void calculateNumbers() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                if (!cells[y][x].isMine()) {
                    int count = countAdjacentMines(x, y);
                    cells[y][x].setNumber(count);
                }
            }
        }
    }

    private int countAdjacentMines(int x, int y) {
        int count = 0;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;

                int nx = x + dx;
                int ny = y + dy;

                if (nx >= 0 && nx < cols && ny >= 0 && ny < rows && cells[ny][nx].isMine()) {
                    count++;
                }
            }
        }

        return count;
    }

    public boolean handleTouch(float x, float y, int button) {
        if (gameOver || gameWon || paused) return false;

        int cellX = (int)((x - offsetX) / cellSize);
        int cellY = (int)((y - offsetY) / cellSize);

        if (cellX >= 0 && cellX < cols && cellY >= 0 && cellY < rows) {
            if (firstClick) {
                placeMines(cellX, cellY);
                firstClick = false;
            }

            Cell cell = cells[cellY][cellX];

            if (button == Input.Buttons.LEFT && !cell.isFlagged()) {
                return revealCell(cellX, cellY);
            } else if (button == Input.Buttons.RIGHT && !cell.isRevealed()) {
                toggleFlag(cellX, cellY);
            }
        }

        return false;
    }

    private void toggleFlag(int x, int y) {
        Cell cell = cells[y][x];
        if (cell.isFlagged()) {
            cell.setFlagged(false);
            flagsPlaced--;
        } else if (flagsPlaced < mineCount) {
            cell.setFlagged(true);
            flagsPlaced++;
        }
    }

    private boolean revealCell(int x, int y) {
        Cell cell = cells[y][x];

        if (cell.isRevealed() || cell.isFlagged()) {
            return false;
        }

        cell.setRevealed(true);

        if (cell.isMine()) {
            endTime = TimeUtils.millis();
            gameOver = true;
            revealAllMines();

            if (endListener != null) {
                Gdx.app.postRunnable(() -> endListener.onGameEnd(false, getElapsedTime()));
            }
            return true;
        }

        if (cell.getNumber() == 0) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) continue;

                    int nx = x + dx;
                    int ny = y + dy;

                    if (nx >= 0 && nx < cols && ny >= 0 && ny < rows) {
                        revealCell(nx, ny);
                    }
                }
            }
        }

        checkWin();
        return false;
    }

    private void checkWin() {
        int unrevealedSafeCells = 0;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                if (!cells[y][x].isMine() && !cells[y][x].isRevealed()) {
                    unrevealedSafeCells++;
                }
            }
        }

        if (unrevealedSafeCells == 0) {
            endTime = TimeUtils.millis();
            gameWon = true;
            flagAllMines();

            if (endListener != null) {
                Gdx.app.postRunnable(() -> endListener.onGameEnd(true, getElapsedTime()));
            }
        }
    }

    private void revealAllMines() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                if (cells[y][x].isMine()) {
                    cells[y][x].setRevealed(true);
                }
            }
        }
    }

    private void flagAllMines() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                if (cells[y][x].isMine() && !cells[y][x].isFlagged()) {
                    cells[y][x].setFlagged(true);
                    flagsPlaced++;
                }
            }
        }
    }

    public void draw(SpriteBatch batch) {
        ShapeRenderer shapeRenderer = new ShapeRenderer();
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float drawX = offsetX + x * cellSize;
                float drawY = offsetY + y * cellSize;
                cells[y][x].drawShape(shapeRenderer, drawX, drawY, cellSize);
            }
        }
        shapeRenderer.end();

        batch.begin();
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float drawX = offsetX + x * cellSize;
                float drawY = offsetY + y * cellSize;
                cells[y][x].drawText(batch, drawX, drawY, cellSize);
            }
        }
        drawGameInfo(batch);
        batch.end();

        shapeRenderer.dispose();
    }

    private void drawGameInfo(SpriteBatch batch) {
        String flagsText = "Flags: " + flagsPlaced + "/" + mineCount;
        String timeText = "Time: " + getElapsedTime() + " sec";

        font.setColor(Color.BLACK);
        font.draw(batch, flagsText, offsetX, Gdx.graphics.getHeight() - 20);
        font.draw(batch, timeText, offsetX + boardWidth - font.getRegion().getRegionWidth() - 20, Gdx.graphics.getHeight() - 20);

        if (gameOver) {
            font.draw(batch, GameSettings.GAME_OVER_TEXT,
                offsetX + boardWidth / 2 - 100, offsetY - 20);
        } else if (gameWon) {
            font.draw(batch, GameSettings.GAME_WON_TEXT,
                offsetX + boardWidth / 2 - 80, offsetY - 20);
        }
    }

    private int getElapsedTime() {
        if (firstClick) return 0;
        if (gameOver || gameWon) {
            return (int)((endTime - startTime - totalPausedTime) / 1000);
        }
        if (paused) {
            return (int)((pauseStartTime - startTime - totalPausedTime) / 1000);
        }
        return (int)((TimeUtils.millis() - startTime - totalPausedTime) / 1000);
    }

    public void drawCellBackgrounds(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(GameSettings.CELL_HIDDEN_COLOR);
        shapeRenderer.rect(offsetX, offsetY, boardWidth, boardHeight);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float drawX = offsetX + x * cellSize;
                float drawY = offsetY + y * cellSize;

                if (cells[y][x].isRevealed()) {
                    shapeRenderer.setColor(GameSettings.CELL_REVEALED_COLOR);
                } else {
                    shapeRenderer.setColor(GameSettings.CELL_HIDDEN_COLOR);
                }
                shapeRenderer.rect(drawX, drawY, cellSize, cellSize);
            }
        }
    }

    public void drawCellBorders(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(GameSettings.CELL_BORDER_COLOR);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float drawX = offsetX + x * cellSize;
                float drawY = offsetY + y * cellSize;
                shapeRenderer.rect(drawX, drawY, cellSize, cellSize);
            }
        }
    }

    public void drawCellContents(SpriteBatch batch) {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float drawX = offsetX + x * cellSize;
                float drawY = offsetY + y * cellSize;
                cells[y][x].drawContent(batch, drawX, drawY, cellSize);
            }
        }
        drawGameInfo(batch);
    }

    public void dispose() {
        font.dispose();
    }
}
