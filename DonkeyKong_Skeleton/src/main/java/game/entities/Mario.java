package main.java.game.entities;

import bagel.util.Point;
import main.java.game.core.Config;
import main.java.game.core.GameObject;

/**
 * Represents Mario, the main player character.
 */
public class Mario extends GameObject {
    public Mario() {
        super("res/mario_right.png",
            Config.getAppInt("mario.start.x"),
            Config.getAppInt("mario.start.y"));
    }
}
