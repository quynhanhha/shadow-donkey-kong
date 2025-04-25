package game.entities;

import bagel.util.Point;
import game.core.Config;
import game.core.GameObject;
import java.util.List;
import bagel.Input;
import bagel.Keys;
import bagel.Image;
import java.util.ArrayList;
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
    private List<Ladder> ladders = new ArrayList<>();
    private boolean hasHammer = false;
    private int destroyedBarrels = 0;
    private int jumpedBarrels = 0;
    
    // Climbing state
    private boolean isClimbing = false;
    private boolean canClimb = false;
    private static final double CLIMB_SPEED = 2.0;
    private static final double LADDER_DETECT_TOLERANCE = 15.0; // Fixed tolerance for ladder detection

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
        
        // Check ladder interactions first
        checkLadderCollisions(ladders, input);
        
        // Handle climbing with consolidated logic
        climb(input, ladders);
        
        // Physics and movement - only if not climbing
        if (!isClimbing) {
            applyGravity();
            moveVertically();
            checkPlatformCollision(platforms);
        } else {
            moveVertically(); // Just move vertically when climbing
        }
        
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
        if (!onGround && !isClimbing) {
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

        if (isClimbing) {
            return; 
        }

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

    /**
     * Gets center X position of Mario
     */
    public double getCenter() {
        return position.x;
    }

    /**
     * Sets whether Mario can climb ladders
     */
    public void setCanClimb(boolean value) {
        this.canClimb = value;
        if (!value) {
            isClimbing = false; // auto-dismount when no ladder is available
        }
    }

    /**
     * Checks if Mario is near ladders to enable climbing
     * Uses precise collision detection with horizontal alignment
     */
    public void checkLadderCollisions(List<Ladder> ladders, Input input) {
        this.ladders = ladders;
        boolean canClimb = false;
        
        // Find the best ladder to interact with
        Ladder bestLadder = findBestLadder(input);
        
        if (bestLadder != null) {
            canClimb = true;
        }
        
        setCanClimb(canClimb);
    }
    
    /**
     * Find the best ladder for Mario to interact with based on position and input
     */
    private Ladder findBestLadder(Input input) {
        Ladder bestLadder = null;
        double bestScore = Double.MAX_VALUE;
        
        for (Ladder ladder : ladders) {
            double score = getLadderScore(ladder, input);
            
            // Lower score is better (represents distance/priority)
            if (score < bestScore) {
                bestScore = score;
                bestLadder = ladder;
            }
        }
        
        // Only return a ladder if the score is within a reasonable range
        return (bestScore < 100) ? bestLadder : null;
    }
    
    /**
     * Calculate a score for a ladder based on Mario's position and input
     * Lower scores mean better matches
     */
    private double getLadderScore(Ladder ladder, Input input) {
        double marioBottom = position.y + getImage().getHeight() / 2.0;
        double ladderTop = ladder.getY() - ladder.getImage().getHeight() / 2.0;
        double ladderBottom = ladder.getY() + ladder.getImage().getHeight() / 2.0;
        
        // Check horizontal alignment first - if not aligned, very high score
        boolean horizontallyAligned = getCenter() >= ladder.getLeft() && 
                                     getCenter() <= ladder.getRight();
        if (!horizontallyAligned) {
            return Double.MAX_VALUE;
        }
        
        // At bottom of ladder
        boolean atBottomOfLadder = Math.abs(marioBottom - ladderBottom) < LADDER_DETECT_TOLERANCE;
        
        // At top of ladder
        boolean atTopOfLadder = Math.abs(marioBottom - ladderTop) < LADDER_DETECT_TOLERANCE && onGround;
        
        // On the ladder
        boolean onLadder = intersects(ladder);
        
        // Calculate score based on position and input
        if (input.isDown(Keys.UP)) {
            // For UP key, prioritize bottom of ladder and being on ladder
            if (atBottomOfLadder) return 10;
            if (onLadder) return 20;
            return 100;
        } 
        else if (input.isDown(Keys.DOWN)) {
            // For DOWN key, prioritize top of ladder and being on ladder
            if (atTopOfLadder) return 10;
            if (onLadder) return 20;
            return 100;
        }
        else {
            // No input, just prioritize being on a ladder
            if (onLadder) return 10;
            return 100;
        }
    }

    public void climb(Input input, List<Ladder> ladders) {
        if (!canClimb) {
            isClimbing = false;
            return;
        }
        
        // Find the best ladder again (most reliable approach)
        Ladder bestLadder = findBestLadder(input);
        if (bestLadder == null) {
            isClimbing = false;
            return;
        }
        
        double marioTop = position.y - getImage().getHeight() / 2.0;
        double marioBottom = position.y + getImage().getHeight() / 2.0;
        double ladderTop = bestLadder.getY() - bestLadder.getImage().getHeight() / 2.0;
        double ladderBottom = bestLadder.getY() + bestLadder.getImage().getHeight() / 2.0;
        
        boolean atBottomOfLadder = Math.abs(marioBottom - ladderBottom) < LADDER_DETECT_TOLERANCE;
        boolean atTopOfLadder = Math.abs(marioBottom - ladderTop) < LADDER_DETECT_TOLERANCE && onGround;
        boolean onLadder = intersects(bestLadder);
        
        // Prevent climbing through bottom of ladder
        if (input.isDown(Keys.DOWN) && marioBottom > ladderBottom - 1.0) {
            isClimbing = false;
            velocityY = 0;
            return;
        }
        
        // Handle climbing up
        if (input.isDown(Keys.UP) && (atBottomOfLadder || onLadder)) {
            isClimbing = true;
            velocityY = -CLIMB_SPEED;
            // Center on ladder for smooth climbing
            position = new Point(bestLadder.getX(), position.y);
            return;
        }
        
        // Handle climbing down
        if (input.isDown(Keys.DOWN)) {
            // Start climbing down from top of platform
            if (atTopOfLadder) {
                isClimbing = true;
                onGround = false;  // Detach from platform
                velocityY = CLIMB_SPEED;
                // Position slightly below top of ladder
                position = new Point(bestLadder.getX(), ladderTop + 1.0);
                return;
            }
            // Continue climbing down on ladder
            else if (onLadder) {
                isClimbing = true;
                velocityY = CLIMB_SPEED;
                // Center on ladder for smooth climbing
                position = new Point(bestLadder.getX(), position.y);
                return;
            }
        }
        
        // Exit ladder if player moves left or right mid-climb
        if (isClimbing && (input.isDown(Keys.LEFT) || input.isDown(Keys.RIGHT))) {
            isClimbing = false;
            return;
        }

        // Stop movement when no climbing keys pressed
        if (onLadder && isClimbing && !input.isDown(Keys.UP) && !input.isDown(Keys.DOWN)) {
            velocityY = 0;
            position = new Point(bestLadder.getX(), position.y); // Stay centered
            return;
        }
        
        // Handle snapping to platforms during descent
        if (isClimbing && velocityY > 0) {
            for (Platform platform : platforms) {
                if (isStandingOn(platform)) {
                    snapToTopOfPlatform(platform);
                    isClimbing = false;
                    return;
                }
            }
        }
        
        // Handle dismounting the ladder if not aligned anymore
        if (isClimbing) {
            boolean stillOnLadder = false;
            for (Ladder ladder : ladders) {
                boolean aligned = getCenter() >= ladder.getLeft() && getCenter() <= ladder.getRight();
                boolean touching = intersects(ladder);
                if (aligned && touching) {
                    stillOnLadder = true;
                    break;
                }
            }
            
            if (!stillOnLadder) {
                isClimbing = false;
            }
        }
    }

    /**
     * Returns whether Mario is currently climbing a ladder
     */
    public boolean isClimbing() {
        return isClimbing;
    }
}