package io.github.ovsyannikov;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;


import com.badlogic.gdx.Game;

import io.github.ovsyannikov.screens.GameScreen;
import io.github.ovsyannikov.screens.MenuScreen;

public class MyGdxGame extends Game {
    public SpriteBatch batch;

    @Override
    public void create() {
        batch = new SpriteBatch();
        setScreen(new MenuScreen(this));
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
