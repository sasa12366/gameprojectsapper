package io.github.ovsyannikov.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.ovsyannikov.MyGdxGame;

public class MenuScreen implements Screen {
    private final MyGdxGame game;
    private Stage stage;
    private Skin skin;

    public MenuScreen(MyGdxGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("uiskin/uiskin.json"));
        skin.getFont("default-font").getData().setScale(2.0f);


        float buttonWidth = 300;
        float buttonHeight = 100;
        float stageWidth = stage.getViewport().getWorldWidth();
        float stageHeight = stage.getViewport().getWorldHeight();


        TextButton playButton = new TextButton("Play", skin);
        playButton.setSize(buttonWidth, buttonHeight);
        playButton.setPosition(
            (stageWidth - buttonWidth) / 2f,
            stageHeight / 2f + 60
        );
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new DifficultyScreen(game));
            }
        });

        TextButton highScoreButton = new TextButton("High Scores", skin);
        highScoreButton.setSize(buttonWidth, buttonHeight);
        highScoreButton.setPosition(
            (stageWidth - buttonWidth) / 2f,
            stageHeight / 2f - 60
        );
        highScoreButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new HighScoreScreen(game, 0));
            }
        });

        stage.addActor(playButton);
        stage.addActor(highScoreButton);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.3f, 0.3f, 0.3f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { Gdx.input.setInputProcessor(null); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void dispose() { stage.dispose(); skin.dispose(); }
}
