package io.github.ovsyannikov.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.ovsyannikov.GameSettings;
import io.github.ovsyannikov.MyGdxGame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HighScoreScreen implements Screen {
    private final MyGdxGame game;
    private final int elapsedTime;
    private Stage stage;
    private Skin skin;
    private BitmapFont font;
    private TextField nameInput;
    private TextButton saveButton;
    private List<ScoreEntry> highScores;
    private boolean scoreSaved;

    public HighScoreScreen(MyGdxGame game, int elapsedTime) {
        this.game = game;
        this.elapsedTime = elapsedTime;
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        this.scoreSaved = false;

        font = new BitmapFont();
        font.getData().setScale(4.0f);

        skin = new Skin(Gdx.files.internal("uiskin/uiskin.json"));
        skin.getFont("default-font").getData().setScale(2.0f);

        if (elapsedTime > 0) {
            nameInput = new TextField("", skin);
            nameInput.setSize(400, 100);
            nameInput.setPosition(Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() / 2f + 120);
            nameInput.setMessageText("Enter your name");

            saveButton = new TextButton("Save Score", skin);
            saveButton.setSize(300, 100);
            saveButton.setPosition(Gdx.graphics.getWidth() / 2f - 150, Gdx.graphics.getHeight() / 2f);
            saveButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (!scoreSaved) {
                        saveHighScore(nameInput.getText());
                        scoreSaved = true;
                        nameInput.setDisabled(true);
                        saveButton.setDisabled(true);
                        loadHighScores();
                    }
                }
            });

            stage.addActor(nameInput);
            stage.addActor(saveButton);
        }

        TextButton menuButton = new TextButton("Back to Menu", skin);
        menuButton.setSize(300, 100);
        menuButton.setPosition(
            Gdx.graphics.getWidth() / 2f - 150,
            Gdx.graphics.getHeight() / 2f - (elapsedTime > 0 ? 120 : 60)
        );
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        stage.addActor(menuButton);

        loadHighScores();
    }

    private void loadHighScores() {
        highScores = new ArrayList<>();
        Preferences prefs = Gdx.app.getPreferences("MinesweeperHighScores_" + GameSettings.CURRENT_DIFFICULTY);
        for (int i = 0; i < 5; i++) {
            String name = prefs.getString("name_" + i, "");
            int time = prefs.getInteger("time_" + i, -1);
            if (!name.isEmpty() && time >= 0) {
                highScores.add(new ScoreEntry(name, time));
            }
        }
        Collections.sort(highScores, Comparator.comparingInt(ScoreEntry::getTime));
    }

    private void saveHighScore(String name) {
        if (name.trim().isEmpty()) {
            name = "Unknown";
        }
        highScores.add(new ScoreEntry(name, elapsedTime));
        Collections.sort(highScores, Comparator.comparingInt(ScoreEntry::getTime));
        if (highScores.size() > 5) {
            highScores = highScores.subList(0, 5);
        }

        Preferences prefs = Gdx.app.getPreferences("MinesweeperHighScores_" + GameSettings.CURRENT_DIFFICULTY);
        for (int i = 0; i < highScores.size(); i++) {
            ScoreEntry entry = highScores.get(i);
            prefs.putString("name_" + i, entry.getName());
            prefs.putInteger("time_" + i, entry.getTime());
        }
        prefs.flush();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.3f, 0.3f, 0.3f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        String difficulty = GameSettings.CURRENT_DIFFICULTY.toString();
        font.draw(game.batch, "High Scores - " + difficulty, Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() - 80);
        for (int i = 0; i < highScores.size(); i++) {
            ScoreEntry entry = highScores.get(i);
            font.draw(game.batch, (i + 1) + ". " + entry.getName() + ": " + entry.getTime() + " sec",
                Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() - 160 - i * 60);
        }
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        font.dispose();
    }

    private static class ScoreEntry {
        private final String name;
        private final int time;

        public ScoreEntry(String name, int time) {
            this.name = name;
            this.time = time;
        }

        public String getName() {
            return name;
        }

        public int getTime() {
            return time;
        }
    }
}
