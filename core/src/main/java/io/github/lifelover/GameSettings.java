package io.github.lifelover;

public class GameSettings {

    // Device settings

    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    // Physics settings

    public static final float STEP_TIME = 1f / 60f;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 6;
    public static final float SCALE = 0.05f;

    public static long STARTING_TRASH_APPEARANCE_COOL_DOWN = 2000; // in [ms] - milliseconds//промежуток времени, через который необходимо заспавнить очередной объект мусора.

    public static final float SHIP_FOLLOW_RATE = 9f;
    public static final float TRASH_VELOCITY = 240f; // world units per second
    public static  final float ICE_BLOCK_VELOCITY = TRASH_VELOCITY;
    public static final float BULLET_VELOCITY = 900f; // world units per second
    public static int SHOOTING_COOL_DOWN = 1000; // in [ms] - milliseconds



    public static final short TRASH_BIT = 1;
    public static final short SHIP_BIT = 2;
    public static final short BULLET_BIT = 4;
    public static short ICE_BLOCK_BIT = 16;

    // Object sizes

    public static final int SHIP_WIDTH = 150;
    public static final int SHIP_HEIGHT = 150;

    public static final int TRASH_WIDTH = 140;
    public static final int TRASH_HEIGHT = 100;


    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;
    public static final int ICE_BLOCK_WIDTH = 60;   // = TRASH_WIDTH
    public static final int ICE_BLOCK_HEIGHT = 60;  // = TRASH_HEIGHT

    public static final float SLOWDOWN_DURATION = 3f; // 3 секунды замедления
    public static final float NORMAL_SPEED = 400f;     // твоя обычная скорость
    public static final float SLOW_SPEED = 100f;      // скорость во время замедления

}
