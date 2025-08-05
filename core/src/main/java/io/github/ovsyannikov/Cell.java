package io.github.ovsyannikov;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Cell {
    private final int x;
    private final int y;
    private boolean isMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private ShapeRenderer shapeRenderer;
    private int number;
    private static BitmapFont font;

    static {
        font = new BitmapFont();
        font.getData().setScale(2.0f);
    }

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.number = 0;
    }

    public boolean isMine() {
        return isMine;
    }

    public void setMine(boolean mine) {
        isMine = mine;
    }

    public boolean isRevealed() {
        return isRevealed;
    }

    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }

    public boolean isFlagged() {
        return isFlagged;
    }

    public void setFlagged(boolean flagged) {
        isFlagged = flagged;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public void drawContent(SpriteBatch batch, float x, float y, float size) {
        GlyphLayout layout = new GlyphLayout();
        if (isRevealed) {
            if (isMine) {
                layout.setText(font, "X");
                font.setColor(Color.RED);
                font.draw(batch, "X", x + (size - layout.width) / 2, y + size / 2 + font.getCapHeight() / 2);
            } else if (number > 0) {
                layout.setText(font, String.valueOf(number));
                font.setColor(getNumberColor(number));
                font.draw(batch, String.valueOf(number), x + (size - layout.width) / 2, y + size / 2 + font.getCapHeight() / 2);
            }
        } else if (isFlagged) {
            layout.setText(font, "F");
            font.setColor(Color.RED);
            font.draw(batch, "F", x + (size - layout.width) / 2, y + size / 2 + font.getCapHeight() / 2);
        }
    }

    public void drawShape(ShapeRenderer shapeRenderer, float x, float y, float size) {
        shapeRenderer.setColor(isRevealed ? Color.WHITE : Color.GRAY);
        shapeRenderer.rect(x, y, size, size);

        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.rect(x, y, size, size, Color.BLACK, Color.BLACK, Color.BLACK, Color.BLACK);

        if (isRevealed && isMine) {
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.circle(x + size / 2, y + size / 2, size / 3);
        } else if (isFlagged) {
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.triangle(
                x + size / 4, y + size / 4,
                x + size / 4, y + 3 * size / 4,
                x + 3 * size / 4, y + size / 2
            );
        }
    }

    public void drawText(SpriteBatch batch, float x, float y, float size) {
        if (isRevealed && !isMine && number > 0) {
            GlyphLayout layout = new GlyphLayout();
            layout.setText(font, String.valueOf(number));
            font.setColor(getNumberColor(number));
            font.draw(batch, String.valueOf(number), x + (size - layout.width) / 2, y + size / 2 + font.getCapHeight() / 2);
        }
    }

    private Color getNumberColor(int number) {
        switch (number) {
            case 1: return Color.BLUE;
            case 2: return Color.GREEN;
            case 3: return Color.RED;
            case 4: return Color.NAVY;
            case 5: return Color.MAROON;
            case 6: return Color.TEAL;
            case 7: return Color.BLACK;
            case 8: return Color.GRAY;
            default: return Color.BLACK;
        }
    }

    public static void dispose() {
        font.dispose();
    }
}
