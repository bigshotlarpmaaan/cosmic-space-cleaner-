package io.github.lifelover.objects;

import static io.github.lifelover.GameSettings.NORMAL_SPEED;
import static io.github.lifelover.GameSettings.SCALE;
import static io.github.lifelover.GameSettings.SLOW_SPEED;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;

import io.github.lifelover.GameSettings;


public class ShipObject extends GameObject {
    long lastShotTime;
    int livesLeft;
    public float slowdownTimer = 0f;
    private float recoveryProgress = -1f; // -1 = восстановление не идёт; от 0 до 1 = идёт разгон
    private static final float RECOVERY_TIME = 1.5f; // длительность плавного разгона в секундах

    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        livesLeft = 3;
    }

    public void move(Vector3 vector3) {
        Vector2 position = body.getPosition();
        float speedFactor = getCurrentSpeed() / NORMAL_SPEED;
        float targetY = MathUtils.clamp(vector3.y, height / 2f, GameSettings.SCREEN_HEIGHT / 2f); // нижняя половина экрана
        body.setLinearVelocity(
            (vector3.x * SCALE - position.x) * GameSettings.SHIP_FOLLOW_RATE * speedFactor,
            (targetY * SCALE - position.y) * GameSettings.SHIP_FOLLOW_RATE * speedFactor
        );
    }

    public void setSlowdown(float seconds) {
        slowdownTimer = seconds;
        recoveryProgress = -1f; // если разгон уже шёл — сбрасываем его
    }

    public void updateSlowdown(float delta) {
        if (slowdownTimer > 0) {
            slowdownTimer -= delta;
            if (slowdownTimer <= 0) {
                slowdownTimer = 0;
                recoveryProgress = 0f; // замедление кончилось — стартуем плавный разгон
            }
        } else if (recoveryProgress >= 0f) {
            recoveryProgress += delta / RECOVERY_TIME;
            if (recoveryProgress >= 1f) {
                recoveryProgress = -1f; // разгон завершён
            }
        }
    }

    public float getCurrentSpeed() {
        if (slowdownTimer > 0) {
            return SLOW_SPEED;
        }
        if (recoveryProgress >= 0f) {
            // линейно ведём скорость от SLOW_SPEED к NORMAL_SPEED
            return SLOW_SPEED + (NORMAL_SPEED - SLOW_SPEED) * recoveryProgress;
        }
        return NORMAL_SPEED;
    }

    private float maxY() {
        return GameSettings.SCREEN_HEIGHT - height / 2f;
    }

    public void putInFrame() {
        Vector2 position = body.getPosition();
        float y = MathUtils.clamp(position.y, height / 2f * SCALE, maxY() * SCALE);
        float x = position.x;
        if (x < -width / 2f * SCALE) {
            x = GameSettings.SCREEN_WIDTH * SCALE;
        } else if (x > (GameSettings.SCREEN_WIDTH + width / 2f) * SCALE) {
            x = 0;
        }
        if (y != position.y) {
            body.setLinearVelocity(body.getLinearVelocity().x, 0);
        }
        if (x != position.x || y != position.y) {
            body.setTransform(x, y, 0);
        }
    }

    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= GameSettings.SHOOTING_COOL_DOWN) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    @Override
    public void hit() {
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public int getLiveLeft() {
        return livesLeft;
    }
}
