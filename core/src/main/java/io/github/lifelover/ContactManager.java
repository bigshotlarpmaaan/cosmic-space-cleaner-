package io.github.lifelover;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;

import io.github.lifelover.objects.GameObject;
import io.github.lifelover.objects.IceBlockObject;
import io.github.lifelover.objects.ShipObject;

public class ContactManager {
    World world;
    GameSession gameSession;
    public int count = 0;
    ShipObject shipObject;

    public ContactManager(World world, GameSession gameSession) {
        this.world = world;
        this.gameSession = gameSession;

        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                Fixture fixA = contact.getFixtureA();
                Fixture fixB = contact.getFixtureB();

                int cDef = fixA.getFilterData().categoryBits;
                int cDef2 = fixB.getFilterData().categoryBits;

                // пара "мусор + пуля": умирают оба
                if ((cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.BULLET_BIT)
                    || (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.BULLET_BIT)) {

                    ((GameObject) fixA.getUserData()).hit();
                    ((GameObject) fixB.getUserData()).hit();

                    count++;
                    gameSession.destructionRegistration();

                    // пара "мусор + корабль": мусор умирает, корабль теряет жизнь
                } else if ((cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.SHIP_BIT)
                    || (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.SHIP_BIT)) {

                    ((GameObject) fixA.getUserData()).hit();
                    ((GameObject) fixB.getUserData()).hit();

                    // пара "лёд + корабль": блок исчезает, корабль замедляется
                } else if ((cDef == GameSettings.ICE_BLOCK_BIT && cDef2 == GameSettings.SHIP_BIT)
                    || (cDef2 == GameSettings.ICE_BLOCK_BIT && cDef == GameSettings.SHIP_BIT)) {

                    IceBlockObject ice;
                    ShipObject ship;

                    if (fixA.getUserData() instanceof IceBlockObject) {
                        ice = (IceBlockObject) fixA.getUserData();

                    } else {
                        ice = (IceBlockObject) fixB.getUserData();

                    }

                    ice.setDead();
                    shipObject.setSlowdown(3f);
                    System.out.println("Ice hit! currentSpeed = " + shipObject.getCurrentSpeed());
                }
            }

            @Override
            public void endContact(Contact contact) {
            }

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {
            }

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {
            }
        });
    }

    // обновляет ссылку на корабль после рестарта
    public void setShipObject(ShipObject shipObject) {
        this.shipObject = shipObject;
    }
}

