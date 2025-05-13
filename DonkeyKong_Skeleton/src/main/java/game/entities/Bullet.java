package game.entities;

import game.core.GameObject;
import game.core.Config;
import bagel.util.Point;

public class Bullet extends GameObject {
    private final double velocity;
    private double distanceTravelled = 0;
    private static final double MAX_DISTANCE = 300;

    public Bullet(double x, double y, boolean facingRight) {
        super(facingRight ? "res/bullet_right.png" : "res/bullet_left.png", x, y);
        this.velocity = facingRight ? 3.8 : -3.8;
    }

    public boolean updateAndShouldDespawn() {
        position = new Point(position.x + velocity, position.y);
        distanceTravelled += Math.abs(velocity);
        return distanceTravelled >= MAX_DISTANCE ||
               position.x < 0 || position.x > Config.getAppInt("window.width");
    }
}
