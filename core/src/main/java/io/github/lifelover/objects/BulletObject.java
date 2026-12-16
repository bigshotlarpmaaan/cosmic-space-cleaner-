package io.github.lifelover.objects;

import com.badlogic.gdx.physics.box2d.World;

import io.github.lifelover.GameSettings;

public class BulletObject  extends  GameObject {
    public boolean wasHit;
    public BulletObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.BULLET_BIT, world);
        body.setLinearVelocity(0, GameSettings.BULLET_VELOCITY * GameSettings.SCALE);
    }

    public boolean hasToBeDestroyed() {

        return wasHit || (getY() - height / 2 > GameSettings.SCREEN_HEIGHT);
    }
    @Override
      public void hit() {
           wasHit = true;
        }
    }

