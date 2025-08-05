package io.github.ovsyannikov.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;

import io.github.ovsyannikov.GameBoard;
import io.github.ovsyannikov.GameSettings;
import io.github.ovsyannikov.MyGdxGame;

public class GameScreen implements Screen {
    private final MyGdxGame game;
    private OrthographicCamera camera;
    private GameBoard board;
    private float screenWidth;
    private float screenHeight;
    private ShapeRenderer shapeRenderer;

    private Stage stage;
    private Skin skin;
    private TextButton restartButton;
    private TextButton flagModeButton;
    private boolean flagMode = false;
    private TextButton pauseButton;
    private TextButton menuButton;
    private BitmapFont uiFont;
    private boolean paused = false;

    private Sound clickSound;
    private Sound explosionSound;

    public GameScreen(MyGdxGame game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();
        this.screenWidth = Gdx.graphics.getWidth();
        this.screenHeight = Gdx.graphics.getHeight();
        this.camera = new OrthographicCamera();
        camera.setToOrtho(false, screenWidth, screenHeight);
        this.stage = new Stage(new StretchViewport(screenWidth, screenHeight));
        Gdx.input.setInputProcessor(stage);
        initUI();

        int cols = GameSettings.getCols();
        int rows = GameSettings.getRows();
        int mines = GameSettings.getMines();
        this.board = new GameBoard(cols, rows, mines);

        clickSound = Gdx.audio.newSound(Gdx.files.internal("music/click.mp3"));
        explosionSound = Gdx.audio.newSound(Gdx.files.internal("music/lose.mp3"));

        board.setGameEndListener((hasWon, elapsedTime) -> {
            Gdx.app.postRunnable(() -> game.setScreen(new GameOverScreen(game, hasWon, elapsedTime)));
        });
    }

    private void initUI() {
        try {
            skin = new Skin(Gdx.files.internal("uiskin/uiskin.json"));
            if (skin.getFont("default-font") != null) {
                skin.getFont("default-font").getData().setScale(2f);
            } else if (skin.getFont("default") != null) {
                skin.getFont("default").getData().setScale(2f);
            }
        } catch (Exception e) {
            Gdx.app.error("UI", "Error loading skin", e);
            createBasicSkin();
        }

        restartButton = new TextButton("Restart", skin);
        restartButton.setSize(200, 80);
        restartButton.setPosition(screenWidth / 2f - 320, 20);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartGame();
            }
        });


        flagModeButton = new TextButton("Set the flag", skin);
        flagModeButton.setSize(200, 80);
        flagModeButton.setPosition(screenWidth / 2f - 100, 20);
        flagModeButton.getLabel().setColor(Color.RED);
        flagModeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                flagMode = !flagMode;
                flagModeButton.setText(flagMode ? "Set the flag" : "Open");
                flagModeButton.getLabel().setColor(flagMode ? Color.RED : Color.BLACK);
            }
        });


        menuButton = new TextButton("Menu", skin);
        menuButton.setSize(200, 80);
        menuButton.setPosition(screenWidth / 2f + 120, 20);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });


        pauseButton = new TextButton("Pause", skin);
        pauseButton.setSize(150, 60);
        pauseButton.setPosition(screenWidth/2, screenHeight - 80);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                paused = !paused;
                board.setPaused(paused);
                pauseButton.setText(paused ? "Resume" : "Pause");
            }
        });

        uiFont = new BitmapFont();
        uiFont.getData().setScale(2f);
        uiFont.setColor(Color.BLACK);

        stage.addActor(restartButton);
        stage.addActor(flagModeButton);
        stage.addActor(menuButton);
        stage.addActor(pauseButton);
    }

    private void createBasicSkin() {
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        font.getData().setScale(2f);
        skin.add("default", font);

        Pixmap pixmap = new Pixmap(100, 100, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.fill();
        skin.add("default-round", new Texture(pixmap));

        pixmap.setColor(Color.GRAY);
        pixmap.fill();
        skin.add("default-round-down", new Texture(pixmap));

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = skin.getFont("default");
        textButtonStyle.up = skin.getDrawable("default-round");
        textButtonStyle.down = skin.getDrawable("default-round-down");
        skin.add("default", textButtonStyle);

        pixmap.dispose();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.5f, 0.5f, 0.5f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        if (!paused) {
            handleInput();
        }

        renderGame();

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1/30f));
        stage.draw();
    }

    private void renderGame() {
        game.batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        board.drawCellBackgrounds(shapeRenderer);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.BLACK);
        board.drawCellBorders(shapeRenderer);
        shapeRenderer.end();

        game.batch.begin();
        board.drawCellContents(game.batch);
        game.batch.end();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);

            if (stage.hit(touchPos.x, touchPos.y, true) == null) {
                int button = flagMode ? Input.Buttons.RIGHT : Input.Buttons.LEFT;
                boolean exploded = board.handleTouch(touchPos.x, touchPos.y, button);

                if (exploded) {
                    explosionSound.play();
                } else {
                    clickSound.play();
                }
            }
        }
    }

    private void restartGame() {
        int cols = board.getCols();
        int rows = board.getRows();
        int mines = board.getMineCount();
        board.dispose();
        board = new GameBoard(cols, rows, mines);
    }

    @Override
    public void resize(int width, int height) {
        screenWidth = width;
        screenHeight = height;
        camera.setToOrtho(false, screenWidth, screenHeight);
        board.calculateBoardDimensions();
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
        board.dispose();
        stage.dispose();
        skin.dispose();
        shapeRenderer.dispose();
        clickSound.dispose();
        explosionSound.dispose();
    }
}
