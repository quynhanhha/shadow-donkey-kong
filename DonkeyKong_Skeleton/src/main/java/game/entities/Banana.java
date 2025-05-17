package game.entities;

import bagel.Image;
import bagel.util.Point;
import game.core.Config;
import game.core.GameObject;

public class Banana extends GameObject {
    private static final Image IMG = new Image("res/banana.png");
    private static final double SPEED = 1.8;
    private static final double MAX_DISTANCE = 300;

    private final double velocity;
    private double travelled = 0;

    public Banana(double x, double y, boolean facingRight) {
        super("res/banana.png", x, y);
        this.velocity = facingRight ? SPEED : -SPEED;
    }

    public boolean updateAndShouldDespawn() {
        position = new Point(position.x + velocity, position.y);
        travelled += Math.abs(velocity);

        return travelled >= MAX_DISTANCE ||
               position.x < 0 || position.x > Config.getAppInt("window.width");
    }
}
