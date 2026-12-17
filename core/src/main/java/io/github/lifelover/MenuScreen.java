package io.github.lifelover;

import static io.github.lifelover.GameState.PAUSED;
import static io.github.lifelover.GameState.PLAYING;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

public class MenuScreen extends ScreenAdapter {
    Main main;
    TextView titleView;
    MovingBackgroundView backgroundView;
    ButtonView startButtonView;
    ButtonView settingsButtonView;
    ButtonView exitButtonView;


    public MenuScreen(Main main) {
        this.main = main;
        startButtonView = new ButtonView(140, 646, 440, 70, main.blackFont,
            GameResources.BUTTON_LONG_BG_IMG_PATH, "start");
        settingsButtonView = new ButtonView(140, 551, 440, 70, main.blackFont,
            GameResources.BUTTON_LONG_BG_IMG_PATH, "settings");
        exitButtonView = new ButtonView(140, 456, 440, 70, main.blackFont,
            GameResources.BUTTON_LONG_BG_IMG_PATH, "exit");

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        titleView = new TextView(main.pauseFont, 180, 960, "Space Cleaner");
    }

    @Override
    public void render(float delta) {
        main.batch.setProjectionMatrix(main.camera.combined);
        main.camera.update();
        main.batch.setProjectionMatrix(main.camera.combined);
        ScreenUtils.clear(Color.WHITE);
        handleInput();
        main.batch.begin();

        backgroundView.draw(main.batch);
        titleView.draw(main.batch);
        startButtonView.draw(main.batch);
        settingsButtonView.draw(main.batch);
        exitButtonView.draw(main.batch);

        main.batch.end();
    }
    private void handleInput() {
        if (Gdx.input.justTouched()) {
            main.touch = main.camera.unproject(
                new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (startButtonView.isHit(main.touch.x, main.touch.y)) {
                System.out.println("START HIT");
                main.setScreen(main.gameScreen);
            }
            if (exitButtonView.isHit(main.touch.x, main.touch.y)) {
                Gdx.app.exit();
            }
            if (settingsButtonView.isHit(main.touch.x, main.touch.y)) {
                main.setScreen(main.settingsScreen);
            }

        }
    }




    // show, hide, resume, pause, resize, dispose — пустые, как в других экранах
    @Override
    public void show() {

    }



    @Override
    public void hide() {
    }}
