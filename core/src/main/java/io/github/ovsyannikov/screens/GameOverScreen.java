package io.github.ovsyannikov.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.ovsyannikov.MyGdxGame;

public class GameOverScreen implements Screen {
    private final MyGdxGame game;
    private final boolean isVictory;
    private final int elapsedTime;
    private Stage stage;
    private Skin skin;
    private BitmapFont font;

    public GameOverScreen(MyGdxGame game, boolean isVictory, int elapsedTime) {
        this.game = game;
        this.isVictory = isVictory;
        this.elapsedTime = elapsedTime;
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        font = new BitmapFont();
        font.getData().setScale(4.0f);

        skin = new Skin(Gdx.files.internal("uiskin/uiskin.json"));
        skin.getFont("default-font").getData().setScale(2.0f);

        TextButton restartButton = new TextButton("Restart", skin);
        restartButton.setSize(300, 100);
        restartButton.setPosition(
            Gdx.graphics.getWidth() / 2f - 150,
            Gdx.graphics.getHeight() / 2f - 180
        );
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        TextButton highScoreButton = new TextButton("High Scores", skin);
        highScoreButton.setSize(300, 100);
        highScoreButton.setPosition(
            Gdx.graphics.getWidth() / 2f - 150,
            Gdx.graphics.getHeight() / 2f - 300
        );
        highScoreButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (isVictory) {
                    game.setScreen(new HighScoreScreen(game, elapsedTime));
                } else {
                    game.setScreen(new MenuScreen(game));
                }
            }
        });

        stage.addActor(restartButton);
        if (isVictory) {
            stage.addActor(highScoreButton);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.5f, 0.5f, 0.5f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        String text = isVictory ? "You Win!" : "Game Over!";
        font.draw(game.batch, text, Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() / 2f + 240);
        font.draw(game.batch, "Time: " + elapsedTime + " sec", Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() / 2f + 120);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { Gdx.input.setInputProcessor(null); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void dispose() {
        stage.dispose();
        skin.dispose();
        font.dispose();
    }
}
