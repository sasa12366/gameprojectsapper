package io.github.ovsyannikov.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.ovsyannikov.GameSettings;
import io.github.ovsyannikov.MyGdxGame;

public class DifficultyScreen implements Screen {
    private final MyGdxGame game;
    private Stage stage;
    private Skin skin;

    public DifficultyScreen(MyGdxGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin(Gdx.files.internal("uiskin/uiskin.json"));
        skin.getFont("default-font").getData().setScale(2.0f);

        String[] labels = {"Beginner", "Intermediate", "Expert"};

        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextButton btn = new TextButton(labels[i], skin);
            btn.setSize(300, 100);
            btn.setPosition(
                Gdx.graphics.getWidth() / 2f - 150,
                Gdx.graphics.getHeight() / 2f + 120 - i * 120
            );
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                    switch (index) {
                        case 0: GameSettings.CURRENT_DIFFICULTY = GameSettings.Difficulty.BEGINNER; break;
                        case 1: GameSettings.CURRENT_DIFFICULTY = GameSettings.Difficulty.INTERMEDIATE; break;
                        case 2: GameSettings.CURRENT_DIFFICULTY = GameSettings.Difficulty.EXPERT; break;
                    }
                    game.setScreen(new GameScreen(game));
                }
            });
            stage.addActor(btn);
        }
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
