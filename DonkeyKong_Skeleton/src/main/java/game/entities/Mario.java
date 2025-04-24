package game.entities;

import bagel.util.Point;
import game.core.Config;
import game.core.GameObject;
import java.util.List;
import bagel.Input;
import bagel.Keys;
import bagel.Image;
/**
 * Represents Mario, the main player character.
 */
public class Mario extends GameObject {

    // Physics constants
    private static final double GRAVITY = 0.2;
    private static final double MAX_FALL_SPEED = 10;
    private static final double JUMP_VELOCITY = -5;
    private static final double MOVE_SPEED = 5.0;
    
    // Collision detection parameters
    private final double PLATFORM_BUFFER;
    private final double COLLISION_TOLERANCE;

    // Sprite images
    private static final Image SPRITE_LEFT = new Image("res/mario_left.png");
    private static final Image SPRITE_RIGHT = new Image("res/mario_right.png");
    private static final Image HAMMER_RIGHT = new Image("res/mario_hammer_right.png");
    private static final Image HAMMER_LEFT = new Image("res/mario_hammer_left.png");
    
    // Physics state
    private double velocityY = 0;
    private double velocityX = 0;
    private boolean onGround = false;
    private boolean facingRight = true;
    
    // Game state
    private List<Platform> platforms;
    private boolean hasHammer = false;
    private int destroyedBarrels = 0;
    private int jumpedBarrels = 0;

    /**
     * Creates a new Mario instance at the configured starting position
     */
    public Mario(List<Platform> platforms) {
        super("res/mario_right.png",
            Config.getAppInt("mario.start.x"),
            Config.getAppInt("mario.start.y")
        );
        this.platforms = platforms;
        
        // Dynamically adjust platform tolerance based on sprite size
        PLATFORM_BUFFER = getImage().getHeight() * 0.1; // 10% height
        COLLISION_TOLERANCE = getImage().getWidth() * 0.05; // 5% width
    }

    /**
     * Returns whether Mario has the hammer powerup
     */
    public boolean hasHammer() {
        return hasHammer;
    }

    /**
     * Gives Mario the hammer powerup
     */
    public void collectHammer() {
        hasHammer = true;
    }

    @Override
    public void update(Input input) {
        handleInput(input);
        applyGravity();
        moveVertically();
        checkPlatformCollision(platforms);
        moveHorizontally();
        updateSprite();
    }

    /**
     * Processes keyboard input for Mario's movement
     */
    private void handleInput(Input input) {
        boolean left = input.isDown(Keys.LEFT);
        boolean right = input.isDown(Keys.RIGHT);
    
        // Horizontal movement
        if (left && !right) {
            velocityX = -MOVE_SPEED;
            facingRight = false;
        } else if (right && !left) {
            velocityX = MOVE_SPEED;
            facingRight = true;
        } else {
            velocityX = 0;
        }
    
        // Jumping
        if (input.wasPressed(Keys.SPACE) && onGround) {
            velocityY = JUMP_VELOCITY;
            onGround = false;
        }
    }
    

    /**
     * Applies gravity when Mario is in the air
     */
    private void applyGravity() {
        if (!onGround) {
            velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
        }
    }

    /**
     * Applies vertical movement
     */
    private void moveVertically() {
        position = new Point(position.x, position.y + velocityY);
    }

    /**
     * Applies horizontal movement with screen boundary checks
     */
    private void moveHorizontally() {
        double newX = position.x + velocityX;
        double halfWidth = getImage().getWidth() / 2.0;
        double screenWidth = Config.getAppInt("window.width");
    
        // Apply screen boundaries
        newX = Math.max(halfWidth, Math.min(newX, screenWidth - halfWidth));
        
        position = new Point(newX, position.y);
    }    

    /**
     * Updates Mario's sprite based on direction and hammer state
     */
    private void updateSprite() {
        if (hasHammer) {
            image = facingRight ? HAMMER_RIGHT : HAMMER_LEFT;
        } else {
            image = facingRight ? SPRITE_RIGHT : SPRITE_LEFT;
        }
    }

    /**
     * Checks and handles collisions with platforms
     */
    public void checkPlatformCollision(List<Platform> platforms) {
        this.platforms = platforms;
        onGround = false;

        // Check for landing on platforms
        for (Platform platform : platforms) {
            if (isStandingOn(platform)) {
                snapToTopOfPlatform(platform);
                break;
            }
        }

        // Handle falling below screen
        checkFallBelowScreen();
    }
    
    /**
     * Snaps Mario to the top of a platform
     */
    private void snapToTopOfPlatform(Platform platform) {
        double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
        double marioHalfHeight = getImage().getHeight() / 2.0;
        
        position = new Point(position.x, platformTop - marioHalfHeight);
        velocityY = 0;
        onGround = true;
    }
    
    /**
     * Handles the case where Mario falls below the screen
     */
    private void checkFallBelowScreen() {
        double screenBottom = Config.getAppInt("window.height");
        
        if (position.y > screenBottom + 200) {
            // Find lowest platform to respawn on
            Platform lowest = platforms.stream()
                .max((p1, p2) -> Double.compare(p1.getY(), p2.getY()))
                .orElse(platforms.get(0));
            
            position = new Point(lowest.getX(), lowest.getY() - getImage().getHeight() / 2.0);
            velocityY = 0;
            onGround = true;
        }
    }

    /**
     * Determines if Mario is standing on a platform
     */
    private boolean isStandingOn(Platform platform) {
        double marioBottom = position.y + getImage().getHeight() / 2.0;
        double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
        
        // Calculate horizontal bounds
        double marioLeft = position.x - getImage().getWidth() / 2.0;
        double marioRight = position.x + getImage().getWidth() / 2.0;
        double platformLeft = platform.getX() - platform.getImage().getWidth() / 2.0;
        double platformRight = platform.getX() + platform.getImage().getWidth() / 2.0;
    
        // Check alignment conditions
        boolean horizontallyAligned = marioRight > platformLeft && marioLeft < platformRight;
        boolean verticallyAligned = Math.abs(marioBottom - platformTop) <= PLATFORM_BUFFER;
        boolean movingDownward = velocityY >= 0;
    
        return movingDownward && horizontallyAligned && verticallyAligned;
    }
    
    /**
     * Checks if there's a platform below a specified x position
     */
    private boolean isPlatformBelow(double x) {
        double marioBottom = position.y + getImage().getHeight() / 2.0;
        
        for (Platform platform : platforms) {
            double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
            double platformLeft = platform.getX() - platform.getImage().getWidth() / 2.0;
            double platformRight = platform.getX() + platform.getImage().getWidth() / 2.0;
            
            // Check if there's a platform below Mario's feet
            if (Math.abs(marioBottom - platformTop) < PLATFORM_BUFFER && 
                x > platformLeft + COLLISION_TOLERANCE && 
                x < platformRight - COLLISION_TOLERANCE) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for collisions with barrels and handles appropriate actions
     */
    public void checkBarrelCollisions(List<Barrel> barrels) {
        for (Barrel barrel : barrels) {
            if (intersects(barrel)) {
                if (hasHammer && !barrel.isDestroyed()) {
                    // Destroy barrel with hammer
                    barrel.destroy();
                    destroyedBarrels++;
                } else if (!hasHammer) {
                    // Game over handled in ShadowDonkeyKong class
                }
            } else if (isJumpingOver(barrel) && !barrel.hasBeenJumpedOver()) {
                // Score points for jumping over barrel
                barrel.setJumpedOver();
                jumpedBarrels++;
            }
        }
    }
    
    /**
     * Public collision detection method
     */
    public boolean intersects(GameObject other) {
        return intersects(other, 2.0, 2.0); 
    }
    
    /**
     * Determines if Mario is jumping over a barrel
     */
    private boolean isJumpingOver(Barrel barrel) {
        double marioBottom = position.y + image.getHeight() / 2.0;
        double barrelTop = barrel.getY() - barrel.getImage().getHeight() / 2.0;
        
        // Calculate horizontal alignment
        double marioLeft = position.x - image.getWidth() / 2.0;
        double marioRight = position.x + image.getWidth() / 2.0;
        double barrelLeft = barrel.getX() - barrel.getImage().getWidth() / 2.0;
        double barrelRight = barrel.getX() + barrel.getImage().getWidth() / 2.0;
        
        boolean falling = velocityY > 0;
        boolean horizontallyAligned = marioRight > barrelLeft && marioLeft < barrelRight;
    
        return falling && horizontallyAligned && marioBottom < barrelTop;
    }
    
    /**
     * Gets the number of barrels destroyed with hammer
     */
    public int getDestroyedBarrelsCount() {
        return destroyedBarrels;
    }
    
    /**
     * Gets the number of barrels jumped over
     */
    public int getJumpedBarrelsCount() {
        return jumpedBarrels;
    }
}
