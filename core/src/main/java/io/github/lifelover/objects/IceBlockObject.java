package io.github.lifelover.objects;

import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;

import java.util.Random;

import io.github.lifelover.GameSettings;
import io.github.lifelover.Main;

public class IceBlockObject extends GameObject {

    private static final int paddingHorizontal = 30;
    private boolean isAlive;

    public IceBlockObject(int width, int height, String texturePath, World world) {
        super(
            texturePath,
            width / 2 + paddingHorizontal + (new Random()).nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)),
            GameSettings.SCREEN_HEIGHT + height / 2,
            width, height,
            GameSettings.ICE_BLOCK_BIT,
            world
        );
        body.setLinearVelocity(0, -GameSettings.ICE_BLOCK_VELOCITY * GameSettings.SCALE);
        isAlive = true;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    // блок исчезает после касания корабля
    public void setDead() {
        isAlive = false;
    }
}
