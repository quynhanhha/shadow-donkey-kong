package game.entities;

import bagel.Image;
import bagel.util.Point;
import game.core.GameObject;
import java.util.List;

public class Barrel extends GameObject {
    private static final double GRAVITY = 0.4;
    private static final double MAX_FALL_SPEED = 8;

    private double velocityY = 0;
    private boolean destroyed = false;
    private boolean scoredThisFrame = false;

    public Barrel(double x, double y) {
        super("res/barrel.png", x, y);
    }

    public void update() {
        // Apply gravity
        velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
        position = new Point(position.x, position.y + velocityY);
    }

    public double getBottom() {
        return position.y + image.getHeight() / 2.0;
    }

    public boolean trySnapToPlatform(List<Platform> platforms) {
        for (Platform p : platforms) {
            if (isHorizontallyOverlapping(p) && isCloseToTopOf(p, image.getHeight())) {
                double platformTop = p.getY() - p.getImage().getHeight() / 2.0;
                position = new Point(position.x, platformTop - image.getHeight() / 2.0);
                velocityY = 0;  // stop falling
                return true;
            }
        }
        return false;
    }      

    public boolean isDestroyed() {
        return destroyed;
    }

    public void destroy() {
        destroyed = true;
    }

    /**
     * Sets the position of the barrel
     */
    public void setPosition(double x, double y) {
        this.position = new Point(x, y);
        this.velocityY = 0; // Reset velocity when repositioning
    }

    public boolean canBeScoredAgain() { return !scoredThisFrame; }
    
    public void markScored() { 
        scoredThisFrame = true;  
        System.out.println("Barrel@(" + position.x + "," + position.y + ") marked as scored");
    }
    
    public void resetFrameFlags() { 
        if (scoredThisFrame) {
            System.out.println("Barrel@(" + position.x + "," + position.y + ") reset flags");
        }
        scoredThisFrame = false; 
    }

    @Override
    public void render() {
        if (!destroyed) {
            super.render();
        }
    }
}
