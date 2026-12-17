package io.github.lifelover.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;

import io.github.lifelover.ButtonView;
import io.github.lifelover.GameResources;
import io.github.lifelover.ImageView;
import io.github.lifelover.Main;
import io.github.lifelover.MemoryManager;
import io.github.lifelover.MovingBackgroundView;
import io.github.lifelover.TextView;

public class SettingsScreen extends ScreenAdapter {
    Main main;
    MovingBackgroundView backgroundView;
    TextView titleTextView;
    ImageView blackoutImageView;
    ButtonView returnButton;
    TextView musicSettingView;
    TextView soundSettingView;
    TextView clearSettingView;

    public SettingsScreen(Main main) {
        this.main = main;
        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        titleTextView = new TextView(main.scoreFont, 256, 956, "Settings");
        blackoutImageView = new ImageView(85, 365, GameResources.BLACKOUT_MIDDLE_IMG_PATH);
        musicSettingView = new TextView(main.commonWhiteFont, 173, 717,
            "music: " + translateStateToText(main.audioManager.isMusicOn));
        soundSettingView = new TextView(main.commonWhiteFont, 173, 658,
            "sound: " + translateStateToText(main.audioManager.isSoundOn));

        clearSettingView = new TextView(main.commonWhiteFont, 173, 599, "clear records");
        returnButton = new ButtonView(
            280, 447,
            160, 70,
            main.blackFont,
            GameResources.SMALL_BUTTON_IMG_PATH,
            "return"
        );
    }

    private String translateStateToText(boolean state) {
        return state ? "ON" : "OFF";
    }

    // BitmapFont draws down from the top of the line. Keep the whole row tappable.
    private boolean hitsRow(TextView label) {
        float centerY = label.y - main.commonWhiteFont.getCapHeight() / 2f;
        return main.touch.x >= 140 && main.touch.x <= 580
            && Math.abs(main.touch.y - centerY) <= 28;
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            main.touch = main.camera.unproject(
                new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            if (returnButton.isHit(main.touch.x, main.touch.y)) {
                main.setScreen(main.menuScreen);
            } else if (hitsRow(clearSettingView)) {
                MemoryManager.saveTableOfRecords(new ArrayList<>());
            } else if (hitsRow(musicSettingView)) {
                MemoryManager.saveMusicSettings(!MemoryManager.loadIsMusicOn());
                musicSettingView.setText("music: " + translateStateToText(MemoryManager.loadIsMusicOn()));
                main.audioManager.updateMusicFlag();
            } else if (hitsRow(soundSettingView)) {
                MemoryManager.saveSoundSettings(!MemoryManager.loadIsSoundOn());
                soundSettingView.setText("sound: " + translateStateToText(MemoryManager.loadIsSoundOn()));
                main.audioManager.updateSoundFlag();
            }
        }
    }


    @Override
    public void render(float delta) {
        main.batch.setProjectionMatrix(main.camera.combined);
        handleInput();

        main.camera.update();
        main.batch.setProjectionMatrix(main.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        main.batch.begin();

        backgroundView.draw(main.batch);
        titleTextView.draw(main.batch);
        blackoutImageView.draw(main.batch);
        returnButton.draw(main.batch);
        musicSettingView.draw(main.batch);
        soundSettingView.draw(main.batch);
        clearSettingView.draw(main.batch);

        main.batch.end();
    }

    @Override
    public void dispose() {
        backgroundView.dispose();
        titleTextView.dispose();
        blackoutImageView.dispose();
        returnButton.dispose();
        musicSettingView.dispose();
        soundSettingView.dispose();
        clearSettingView.dispose();
    }
}


