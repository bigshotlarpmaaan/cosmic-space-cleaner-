package io.github.lifelover.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import static io.github.lifelover.GameSettings.SCALE;
public class GameObject {
    public boolean isDestroyed = false;
    public short cBits;

    public int width;
    public int height;

    public Body body;
    Texture texture;


    public GameObject(String texturePath, int x, int y, int width, int height, short cBits, World world) {
        this.width = width;
        this.height = height;
        this.cBits = cBits;


        texture = new Texture(texturePath);
        body = createBody(x, y, world);
    }
    public void draw(SpriteBatch batch) {
        batch.draw(texture, body.getPosition().x / SCALE - width / 2f, body.getPosition().y / SCALE - height / 2f, width, height);
    }
    public void hit() {
        isDestroyed = true;
        // all physics objects could be hit
    }


    public int getX() {
        return Math.round(body.getPosition().x / SCALE);
    }

    public int getY() {
        return Math.round(body.getPosition().y / SCALE);
    }

    public void setX(int x) {
        body.setTransform(x * SCALE, body.getPosition().y, 0);
    }

    public void setY(int y) {
        body.setTransform(body.getPosition().x, y * SCALE, 0);
    }
    private Body createBody(float x, float y, World world) {
        BodyDef def = new BodyDef(); // def - defenition (определение) это объект, который содержит все данные, необходимые для посторения тела

        def.type = BodyDef.BodyType.DynamicBody; // тип тела, который имеет массу и может быть подвинут под действием сил
        def.fixedRotation = true; // запрещаем телу вращаться вокруг своей оси
        Body body = world.createBody(def); // создаём в мире world объект по описанному нами определению

        CircleShape circleShape = new CircleShape(); // задаём коллайдер в форме круга
        float radiusInMeters = Math.max(width, height) / 2f * SCALE;
        circleShape.setRadius(radiusInMeters);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = circleShape; // устанавливаем коллайдер
        fixtureDef.density = 0.1f; // устанавливаем плотность тела
        fixtureDef.friction = 1f; // устанвливаем коэффициент трения
        fixtureDef.filter.categoryBits = cBits;


        Fixture fixture =  body.createFixture(fixtureDef); // создаём fixture по описанному нами определению
        fixture.setUserData(this);
        circleShape.dispose(); // так как коллайдер уже скопирован в fixutre, то circleShape может быть отчищена, чтобы не забивать оперативную память.

        body.setTransform(x * SCALE, y * SCALE, 0); // устанавливаем позицию тела по координатным осям и угол поворота
        return body;
    }
}

