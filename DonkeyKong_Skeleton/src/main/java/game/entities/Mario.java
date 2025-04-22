package game.entities;

import bagel.util.Point;
import game.core.Config;
import game.core.GameObject;
import java.util.List;
import bagel.Input;
/**
 * Represents Mario, the main player character.
 */
public class Mario extends GameObject {

    private static final double GRAVITY = 0.2;
    private static final double MAX_FALL_SPEED = 10;
    private double velocityY = 0;
    private boolean onGround = false;

    public Mario() {
        super("res/mario_right.png",
            Config.getAppInt("mario.start.x"),
            Config.getAppInt("mario.start.y")
            );
    }

    @Override
    public void update(Input input) {
        applyGravity();
        moveVertically();
    }

    private void applyGravity() {
        if (!onGround) {
            velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
        }
    }

    private void moveVertically() {
        position = new Point(position.x, position.y + velocityY);
    }

    public void checkPlatformCollision(List<Platform> platforms) {
        onGround = false; 

        for (Platform platform : platforms) {
            if (isStandingOn(platform)) {
                position = new Point(position.x, platform.getY() - getImage().getHeight() / 2.0);
                velocityY = 0;  
                onGround = true;  
                break;  
            }
        }
    }

    private boolean isStandingOn(Platform platform) {
        double marioBottom = position.y + getImage().getHeight() / 2.0;
        double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
        double xDistance = Math.abs(position.x - platform.getX());
        double horizontalThreshold = (getImage().getWidth() + platform.getImage().getWidth()) / 2.0;

        return Math.abs(marioBottom - platformTop) < 1.0 && xDistance < horizontalThreshold;
    }
}
