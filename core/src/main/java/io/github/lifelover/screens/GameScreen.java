package io.github.lifelover.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;

import io.github.lifelover.ButtonView;
import io.github.lifelover.ContactManager;
import io.github.lifelover.GameResources;
import io.github.lifelover.GameSession;
import io.github.lifelover.GameSettings;
import io.github.lifelover.GameState;
import io.github.lifelover.ImageView;
import io.github.lifelover.Main;
import io.github.lifelover.MemoryManager;
import io.github.lifelover.MovingBackgroundView;
import io.github.lifelover.RecordsListView;
import io.github.lifelover.TextView;
import io.github.lifelover.objects.BulletObject;
import io.github.lifelover.objects.IceBlockObject;
import io.github.lifelover.objects.ShipObject;
import io.github.lifelover.objects.TrashObject;

public class GameScreen extends ScreenAdapter {

    Main main;
    ShipObject shipObject;

    GameSession gameSession;
    MovingBackgroundView backgroundView;
    ImageView topBlackoutView;
    ImageView fullBlackoutView;
    LiveView liveView;
    ContactManager contactManager;

    TextView scoreText;
    TextView pauseTextView;
    ButtonView continueButton;
    ButtonView homeButton;
    ButtonView pauseButton;

    // ENDED state UI
    TextView recordsTextView;
    RecordsListView recordsListView;
    ButtonView homeButton2;

    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;
    ArrayList<IceBlockObject> iceArray;
    int lastIceSpawnLevel = 0;

    public GameScreen(Main main) {
        this.main = main;
        gameSession = new GameSession();
        contactManager = new ContactManager(main.world, gameSession);

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        liveView = new LiveView(305, 1215);

        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        fullBlackoutView = new ImageView(0, 0,
            GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT,
            GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseButton = new ButtonView(605, 1200, 46, 54, GameResources.PAUSE_IMG_PATH);

        pauseTextView = new TextView(main.pauseFont,
            GameSettings.SCREEN_WIDTH / 2 - 60, GameSettings.SCREEN_HEIGHT / 2,
            "Pause");

        homeButton = new ButtonView(170, 430, 180, 60, main.blackFont,
            GameResources.SMALL_BUTTON_IMG_PATH, "Home");

        continueButton = new ButtonView(370, 430, 180, 60, main.blackFont,
            GameResources.SMALL_BUTTON_IMG_PATH, "Continue");

        recordsListView = new RecordsListView(main.commonWhiteFont, 690);
        recordsTextView = new TextView(main.scoreFont, 206, 842, "Last records");
        homeButton2 = new ButtonView(280, 365, 160, 70, main.blackFont,
            GameResources.SMALL_BUTTON_IMG_PATH , "Home");

        iceArray = new ArrayList<>();
        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();

        shipObject = new ShipObject(
            GameSettings.SCREEN_WIDTH / 2,
            150,
            GameSettings.SHIP_WIDTH,
            GameSettings.SHIP_HEIGHT,
            GameResources.SHIP_IMG_PATH,
            main.world
        );
        contactManager.setShipObject(shipObject);

        scoreText = new TextView(main.scoreFont,
            80,                                   // левый верхний угол
            GameSettings.SCREEN_HEIGHT - 30,      // верхняя кромка
            "Score:0");

    }

    @Override
    public void show() {
        System.out.println("GameScreen.show(), state = " + gameSession.state);
        restartGame();
    }

    @Override
    public void render(float delta) {
        main.batch.setProjectionMatrix(main.camera.combined);
        handleInput();

        if (gameSession.state == GameState.PLAYING) {

            main.stepWorld(delta, () -> {}, shipObject::putInFrame);

            if (gameSession.shouldSpawnTrash()) {
                TrashObject trashObject = new TrashObject(
                    GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                    GameResources.TRASH_IMG_PATH,
                    main.world
                );
                trashArray.add(trashObject);
            }

            if (shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                    shipObject.getX(), shipObject.getY() + (shipObject.height + GameSettings.BULLET_HEIGHT) / 2 + 2,
                    GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                    GameResources.BULLET_IMG_PATH,
                    main.world
                );
                bulletArray.add(laserBullet);
                if (main.audioManager.isSoundOn) main.audioManager.shootSound.play();
            }

            int currentIceLevel = gameSession.getScore() / 10;
            if (currentIceLevel > lastIceSpawnLevel && iceArray.isEmpty()) {
                lastIceSpawnLevel = currentIceLevel;
                iceArray.add(new IceBlockObject(
                    GameSettings.ICE_BLOCK_WIDTH,
                    GameSettings.ICE_BLOCK_HEIGHT,
                    GameResources.ICE_IMG_PATH,
                    main.world
                ));
            }

            if (!shipObject.isAlive()) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            }

            updateTrash();
            updateIce();
            updateBullets();
            shipObject.updateSlowdown(delta);
            System.out.println("speed now = " + shipObject.getCurrentSpeed()); // временно
            liveView.setLeftLives(shipObject.getLiveLeft());
            scoreText.setText("Count: " + gameSession.getScore());
        }

        draw();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            main.touch = main.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            switch (gameSession.state) {
                case PLAYING:
                    if (pauseButton.isHit(main.touch.x, main.touch.y)) {
                        gameSession.pauseGame();
                    } else {
                        shipObject.move(main.touch);
                    }
                    break;

                case PAUSED:
                    if (continueButton.isHit(main.touch.x, main.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(main.touch.x, main.touch.y)) {
                        main.setScreen(main.menuScreen);
                    }
                    break;

                case END:
                    if (homeButton2.isHit(main.touch.x, main.touch.y)) {
                        main.setScreen(main.menuScreen);
                    }
                    break;
            }
        }
    }

    private void draw() {
        main.camera.update();
        main.batch.setProjectionMatrix(main.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        main.batch.begin();
        backgroundView.move();
        backgroundView.draw(main.batch);
        topBlackoutView.draw(main.batch);
        liveView.draw(main.batch);
        pauseButton.draw(main.batch);
        scoreText.draw(main.batch);

        for (TrashObject trash : trashArray) trash.draw(main.batch);
        shipObject.draw(main.batch);
        for (BulletObject bullet : bulletArray) bullet.draw(main.batch);
        for (IceBlockObject ice : iceArray) ice.draw(main.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(main.batch);
            pauseTextView.draw(main.batch);
            homeButton.draw(main.batch);
            continueButton.draw(main.batch);
        } else if (gameSession.state == GameState.END) {
            fullBlackoutView.draw(main.batch);
            recordsListView.setRecords(MemoryManager.loadRecordsTable());
            recordsTextView.draw(main.batch);
            recordsListView.draw(main.batch);
            homeButton2.draw(main.batch);
        }

        main.batch.end();
    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            boolean hasToBeDestroyed = !trashArray.get(i).isAlive() || !trashArray.get(i).isInFrame();

            if (!trashArray.get(i).isAlive()) {
                gameSession.destructionRegistration();
                if (main.audioManager.isSoundOn) {
                    main.audioManager.explosionSound.play(0.2f);
                }
            }

            if (hasToBeDestroyed) {
                main.world.destroyBody(trashArray.get(i).body);
                trashArray.remove(i--);
            }
        }
    }

    private void updateIce() {
        for (int i = 0; i < iceArray.size(); i++) {
            boolean hasToBeDestroyed = !iceArray.get(i).isAlive() || !iceArray.get(i).isInFrame();
            if (hasToBeDestroyed) {
                main.world.destroyBody(iceArray.get(i).body);
                iceArray.remove(i--);
            }
        }
    }

    private void restartGame() {
        for (int i = 0; i < trashArray.size(); i++) {
            main.world.destroyBody(trashArray.get(i).body);
            trashArray.remove(i--);
        }
        for (int i = 0; i < iceArray.size(); i++) {
            main.world.destroyBody(iceArray.get(i).body);
            iceArray.remove(i--);
        }
        if (shipObject != null) {
            main.world.destroyBody(shipObject.body);
        }
        shipObject = new ShipObject(
            GameSettings.SCREEN_WIDTH / 2,
            150,
            GameSettings.SHIP_WIDTH,
            GameSettings.SHIP_HEIGHT,
            GameResources.SHIP_IMG_PATH,
            main.world
        );
        contactManager.setShipObject(shipObject);
        contactManager.count = 0;
        gameSession.resetScore();
        gameSession.state = GameState.PLAYING;
        bulletArray.clear();
        lastIceSpawnLevel = 0;
        gameSession.startGame();
    }

    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                main.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    @Override
    public void dispose() {
        backgroundView.dispose();
        liveView.dispose();
        topBlackoutView.dispose();
        fullBlackoutView.dispose();
        pauseButton.dispose();
        pauseTextView.dispose();
        continueButton.dispose();
        homeButton.dispose();
        scoreText.dispose();
        recordsTextView.dispose();
        recordsListView.dispose();
        homeButton2.dispose();
    }
}

