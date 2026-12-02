package game.components;

import bagel.Input;
import bagel.Keys;
import bagel.util.Point;
import game.core.GameObject;
import game.entities.Platform;
import java.util.List;

/**
 * Handles physics-related functionality for game entities.
 * Manages velocity, gravity, jumping, and platform interactions.
 */
public class PhysicsComponent {
    // Physics constants
    private static final double GRAVITY = 0.2;
    private static final double MAX_FALL_SPEED = 10;
    private static final double JUMP_VELOCITY = -5;
    private static final double MOVE_SPEED = 3.5;
    
    // State
    private double velocityY = 0;
    private double velocityX = 0;
    private boolean onGround = false;
    private boolean facingRight = true;
    private GameObject owner;
    private List<Platform> platforms;
    
    // For platform collision
    private final double platformBuffer;
    private final double collisionTolerance;
    
    public PhysicsComponent(GameObject owner, List<Platform> platforms, double platformBuffer, double collisionTolerance) {
        this.owner = owner;
        this.platforms = platforms;
        this.platformBuffer = platformBuffer;
        this.collisionTolerance = collisionTolerance;
    }
    
    /**
     * Applies gravity when entity is in the air
     */
    public void applyGravity() {
        if (!onGround) {
            velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
        }
    }
    
    /**
     * Applies vertical movement
     */
    public void moveVertically() {
        Point position = owner.getPosition();
        owner.setPosition(new Point(position.x, position.y + velocityY));
    }
    
    /**
     * Applies horizontal movement with screen boundary checks
     */
    public void moveHorizontally() {
        Point position = owner.getPosition();
        double newX = position.x + velocityX;
        
        // Prevent moving off screen
        double halfWidth = owner.getImage().getWidth() / 2.0;
        if (newX - halfWidth < 0) {
            newX = halfWidth;
        } else if (newX + halfWidth > bagel.Window.getWidth()) {
            newX = bagel.Window.getWidth() - halfWidth;
        }
        
        owner.setPosition(new Point(newX, position.y));
    }
    
    /**
     * Determines if the entity is standing on (or landing onto) a platform.
     * Entities moving upward never land, so jumping up through a platform does not snap onto it.
     */
    public boolean isStandingOn(Platform platform) {
        if (velocityY < 0) {
            return false;
        }
        double entityBottom = owner.getY() + owner.getImage().getHeight() / 2.0;
        double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
        
        // Check vertical proximity
        boolean verticallyClose = Math.abs(entityBottom - platformTop) <= platformBuffer;
        
        // Check horizontal overlap
        double entityLeft = owner.getX() - owner.getImage().getWidth() / 2.0;
        double entityRight = owner.getX() + owner.getImage().getWidth() / 2.0;
        double platformLeft = platform.getX() - platform.getImage().getWidth() / 2.0;
        double platformRight = platform.getX() + platform.getImage().getWidth() / 2.0;
        
        boolean horizontalOverlap = entityRight > platformLeft + collisionTolerance && 
                                    entityLeft < platformRight - collisionTolerance;
        
        return verticallyClose && horizontalOverlap;
    }
    
    /**
     * Snaps the entity to the top of a platform
     */
    public void snapToTopOfPlatform(Platform platform) {
        double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
        Point currentPosition = owner.getPosition();
        owner.setPosition(new Point(currentPosition.x, platformTop - owner.getImage().getHeight() / 2.0));
        
        velocityY = 0;
        onGround = true;
    }
    
    /**
     * Checks and handles collisions with platforms
     */
    public void checkPlatformCollision() {
        boolean wasOnGround = onGround;
        
        // Check if standing on any platform
        boolean foundPlatform = false;
        for (Platform platform : platforms) {
            if (isStandingOn(platform)) {
                snapToTopOfPlatform(platform);
                foundPlatform = true;
                break;
            }
        }
        
        if (!foundPlatform) {
            onGround = false;
        }
        
        // Detect if just landed on ground
        if (!wasOnGround && onGround) {
            velocityY = 0;
        }
    }
    
    /**
     * Gets the bottom Y coordinate of the entity
     */
    public double getBottomY() {
        return owner.getY() + owner.getImage().getHeight() / 2.0;
    }
    
    /**
     * Applies a jump if on the ground
     */
    public boolean jump() {
        if (onGround) {
            velocityY = JUMP_VELOCITY;
            onGround = false;
            return true;
        }
        return false;
    }
    
    /**
     * Handles the case where entity falls below the screen
     */
    public void checkFallBelowScreen() {
        if (owner.getY() > bagel.Window.getHeight()) {
            // Reset position to top of screen
            double screenHeight = bagel.Window.getHeight();
            double screenWidth = bagel.Window.getWidth();
            
            owner.setPosition(new Point(screenWidth / 2.0, screenHeight * 0.1));
            velocityY = 0;
            
            // Try to find a platform to stand on
            for (Platform platform : platforms) {
                if (Math.abs(platform.getX() - owner.getX()) < platform.getImage().getWidth() / 2.0) {
                    snapToTopOfPlatform(platform);
                    break;
                }
            }
        }
    }
    
    // Getters and setters
    public double getVelocityY() {
        return velocityY;
    }
    
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }
    
    public double getVelocityX() {
        return velocityX;
    }
    
    public void setVelocityX(double velocityX) {
        this.velocityX = velocityX;
    }
    
    public boolean isOnGround() {
        return onGround;
    }
    
    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
    
    public boolean isFacingRight() {
        return facingRight;
    }
    
    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }
    
    public double getMoveSpeed() {
        return MOVE_SPEED;
    }
    
    public double getJumpVelocity() {
        return JUMP_VELOCITY;
    }
}
