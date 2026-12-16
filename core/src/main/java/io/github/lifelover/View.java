package io.github.lifelover;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

public class View implements Disposable {

    public float x, y;
    public float width, height;

    public View(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public View(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean isHit(float tx, float ty) {
        return tx >= x && tx <= x + width
            && ty >= y && ty <= y + height;

    }

    public float getWidth() {
        return width;
    }

    public void draw(
        SpriteBatch batch) {
    }

    @Override

    public void dispose() {
    }
}

