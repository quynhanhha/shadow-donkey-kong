package game.entities;

import game.core.Config;
import game.core.GameObject;

public class DonkeyKong extends GameObject {
    /**
     * Creates a new Donkey Kong instance at the specified position
     */
    public DonkeyKong(double x, double y) {
        super("res/donkey_kong.png", x, y);
    }

    public DonkeyKong() {
        super("res/donkey_kong.png",
              Config.getAppInt("donkey.x"),
              Config.getAppInt("donkey.y"));
    }

    private int health = 5;

    public int getHealth() {
        return health;
    }

    public void reduceHealth() {
        health = Math.max(0, health - 1);
    }

    public boolean isDead() {
        return health == 0;
    }
}
