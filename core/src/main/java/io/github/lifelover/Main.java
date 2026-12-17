package io.github.lifelover;

import static io.github.lifelover.GameSettings.POSITION_ITERATIONS;
import static io.github.lifelover.GameSettings.STEP_TIME;
import static io.github.lifelover.GameSettings.VELOCITY_ITERATIONS;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.lifelover.screens.GameScreen;
import io.github.lifelover.screens.SettingsScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    public BitmapFont commonWhiteFont;  // размер 24 — мелкий UI
    public BitmapFont blackFont;
    public BitmapFont scoreFont;
    // размер 60 — счёт очков



    public World world;

    public SpriteBatch batch;
    public OrthographicCamera camera;

    public GameScreen gameScreen;
    public MenuScreen menuScreen;

    public SettingsScreen settingsScreen;

    public Vector3 touch = new Vector3();
    public BitmapFont pauseFont;
    public GameSession gameSession;
    public AudioManager audioManager;
    public Viewport viewport;

    float accumulator = 0;

    @Override
    public void create() {
        Box2D.init();
        world = new World(new Vector2(0, 0), true);
        audioManager = new AudioManager();
        audioManager.isSoundOn = MemoryManager.loadIsSoundOn();
        audioManager.isMusicOn = MemoryManager.loadIsMusicOn();
        batch = new SpriteBatch();
        FitViewport viewport = new FitViewport(GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT, camera);
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);
        camera.position.set(GameSettings.SCREEN_WIDTH / 2f, GameSettings.SCREEN_HEIGHT / 2f, 0);
        camera.update();

        commonWhiteFont = FontBuilder.generate(24, Color.WHITE, GameResources.WORD_PATH);
        blackFont = FontBuilder.generate(24, Color.BLACK, GameResources.WORD_PATH);
        scoreFont = FontBuilder.generate(35, Color.WHITE, GameResources.WORD_PATH);
        pauseFont = FontBuilder.generate(48, Color.WHITE, GameResources.WORD_PATH);

        gameScreen = new GameScreen(this);
        menuScreen = new MenuScreen(this);
        settingsScreen = new SettingsScreen(this);
        setScreen(menuScreen);
    }



    @Override
    public void dispose() {
        commonWhiteFont.dispose();
        scoreFont.dispose();
        pauseFont.dispose();
        blackFont.dispose();
        batch.dispose();
    }

    public void stepWorld(float delta, Runnable beforeStep, Runnable afterStep) {
        accumulator += Math.min(delta, 0.25f);

        while (accumulator >= STEP_TIME) {
            beforeStep.run();
            accumulator -= STEP_TIME;
            world.step(STEP_TIME, VELOCITY_ITERATIONS, POSITION_ITERATIONS);
            afterStep.run();

        }

    }
}

