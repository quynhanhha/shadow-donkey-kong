package game.entities;

import bagel.util.Point;
import game.core.Config;
import game.core.GameObject;
import java.util.List;
import bagel.Input;
import bagel.Keys;
import bagel.Image;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
/**
 * Represents Mario, the main player character.
 */
public class Mario extends GameObject {

    // Physics constants
    private static final double GRAVITY = 0.2;
    private static final double MAX_FALL_SPEED = 10;
    private static final double JUMP_VELOCITY = -5;
    private static final double MOVE_SPEED = 5.0;
    private static final double JUMP_OVER_X_TOLERANCE = 5.0; 
    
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
    private int climbingCooldownFrames = 0;
    
    // Game state
    private List<Platform> platforms;
    private List<Ladder> ladders = new ArrayList<>();
    private List<Barrel> barrels = new ArrayList<>();
    private boolean hasHammer = false;
    private int destroyedBarrels = 0;
    private int jumpedBarrels = 0;
    private double prevBottomY = 0;  // Initialize to prevent first-frame issues
    private Set<Barrel> jumpedThisJump = new HashSet<>(); // Track barrels jumped in current jump
    
    // Climbing state
    private boolean isClimbing = false;
    private boolean canClimb = false;
    private boolean isOnLadder = false;
    private boolean wasInAir = false;
    private static final double CLIMB_SPEED = 2.0;
    private static final double LADDER_DETECT_TOLERANCE = 15.0; // Fixed tolerance for ladder detection

    // New fields for blended approach
    private boolean jumpedRecently = false;
    private static final int JUMP_RECENT_FRAMES = 40; // Increase duration to catch the full jump arc
    private int jumpRecentCounter = 0;
    private Ladder lastUsedLadder = null;
    private static final double LADDER_SCORING_EXCLUSION_ZONE = 20.0; // Reduced from 40.0 to be less restrictive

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
        
        // Initialize prevBottomY to starting position
        this.prevBottomY = position.y + getImage().getHeight() / 2.0;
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
        // Store the current position for debugging
        double currentBottom = position.y + getImage().getHeight() / 2.0;

        wasInAir = !onGround;  // Save whether Mario was airborne LAST frame
        
        // Process input first
        handleInput(input);
        
        // First check ladder collisions to detect climbing opportunities
        checkLadderCollisions(ladders, input);

        if (!isOnLadder) {
            if (isClimbing) {
                climbingCooldownFrames = 10;
            }
            isClimbing = false;
        }
        
        // Then handle climbing with consolidated logic
        climb(input, ladders);

        // Update cooldowns
        if (climbingCooldownFrames > 0) {
            climbingCooldownFrames--;
        }
        
        if (jumpRecentCounter > 0) {
            jumpRecentCounter--;
            if (jumpRecentCounter == 0) {
                jumpedRecently = false;
            }
        }
        
        // Reset jumpedRecently if Mario starts climbing, but not just from being on the ground
        if (isClimbing) {
            jumpedRecently = false;
            jumpRecentCounter = 0;
        }
        
        // Only clear jumpedRecently when starting a new jump, not every frame
        // Don't reset on ground contact to allow scoring during landing
        
        // Physics and movement - handle gravity/vertical movement first
        if (isClimbing && isOnLadder) {
            moveVertically();
        } else {
            applyGravity();
            moveVertically();
        }
        
        // Always handle horizontal movement
        moveHorizontally();
        
        // Update sprite based on movement direction
        updateSprite();

        if (onGround && wasInAir) {
            jumpedThisJump.clear();
            System.out.println("✅ Mario landed. Clearing jumped barrels.");
        }        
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
            System.out.println("JUMP INITIATED - setting velocityY from " + velocityY + " to " + JUMP_VELOCITY);
            velocityY = JUMP_VELOCITY;
            onGround = false;
            jumpedRecently = true;
            jumpRecentCounter = JUMP_RECENT_FRAMES;
            // Clear any tracked barrels when starting a new jump (safety measure)
            jumpedThisJump.clear();
        }
    }

    /**
     * Applies gravity when Mario is in the air
     */
    private void applyGravity() {
        if (!onGround && !isClimbing) {
            double oldVelocity = velocityY;
            velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
            System.out.println("Applied gravity: velocityY " + oldVelocity + " -> " + velocityY);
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
        
        // Clear the set of jumped barrels when landing
        if (!jumpedThisJump.isEmpty()) {
            System.out.println("Mario landed, clearing " + jumpedThisJump.size() + " barrels from jump tracking");
            jumpedThisJump.clear();
        }
    }

    /**
     * Gets the bottom Y coordinate of Mario
     */
    public double getBottomY() {
        return position.y + getImage().getHeight() / 2.0;
    }

    /**
     * Awards points for jumping over barrels
     */
    public void awardJumpPoints(List<Barrel> barrels, double oldBottomY) {
        if (barrels == null || barrels.isEmpty()) return;
        
        if (climbingCooldownFrames > 0) {
            System.out.println("Skipping jump scoring due to climbing cooldown (" + climbingCooldownFrames + " frames left)");
            return;
        }        
        
        // Only require jumpedRecently when near a ladder (more targeted fix)
        boolean nearAnyLadder = isNearAnyLadder();
        
        System.out.println("📊 JUMP SCORING STATUS:");
        System.out.println("  - Near any ladder: " + nearAnyLadder);
        System.out.println("  - jumpedRecently: " + jumpedRecently + " (counter: " + jumpRecentCounter + ")");
        System.out.println("  - velocityY: " + velocityY + " (falling: " + (velocityY > 0) + ")");
        System.out.println("  - onGround: " + onGround);
        System.out.println("  - isClimbing: " + isClimbing);
        
        // More forgiving ladder check - only prevent if actually climbing or very close to a ladder
        if (nearAnyLadder && !jumpedRecently && Math.abs(velocityY) < 0.1) {
            System.out.println("Near ladder but has not jumped recently - preventing score");
            return;
        }
        
        // MORE FORGIVING: Allow scoring during more of the jump arc
        // Now checks if either recently jumped OR is falling
        boolean validJumpState = jumpedRecently || velocityY > 0;
        if (!validJumpState && !onGround) {
            System.out.println("Skipping jump scoring: Not in a valid jump state");
            return;
        }
        
        // Current bottom position
        double currentBottom = position.y + getImage().getHeight()/2;
        
        // Can't score points while climbing ladders
        if (isClimbing) {
            System.out.println("Not checking jumps while climbing ladder");
            return;
        }
        
        // STATIONARY FIX: Don't score points while standing still
        if (Math.abs(velocityY) < 0.1 && onGround) {
            System.out.println("Not checking jumps while standing still on ground");
            return;
        }
        
        // Count potential scoring opportunities for debugging
        int barrelsInRange = 0;
        int barrelsNearMissing = 0;
        
        // NEW: Sort barrels by distance to Mario, so we consistently score the closest barrel first
        List<Barrel> sortedBarrels = new ArrayList<>(barrels);
        sortedBarrels.sort((b1, b2) -> {
            double d1 = Math.abs(position.x - b1.getX());
            double d2 = Math.abs(position.x - b2.getX());
            return Double.compare(d1, d2);
        });
        
        for (Barrel barrel : sortedBarrels) {
            if (barrel.isDestroyed()) continue;
            
            // Skip barrels we've already jumped over in this jump
            if (jumpedThisJump.contains(barrel)) {
                System.out.println("  Barrel at (" + barrel.getX() + "," + barrel.getY() + ") already scored in this jump, skipping");
                continue;
            }
            
            // Check if barrel is near the last used ladder
            boolean nearRecentLadder = false;
            if (lastUsedLadder != null) {
                double ladderX = lastUsedLadder.getX();
                double barrelX = barrel.getX();
                double horizontalDistance = Math.abs(ladderX - barrelX);
                
                if (horizontalDistance < LADDER_SCORING_EXCLUSION_ZONE) {
                    nearRecentLadder = true;
                    System.out.println("  Barrel is near a recently used ladder (" + horizontalDistance + " px from " + ladderX + ")");
                }
            }
            
            // Debug barrel check with focus on wasAbove
            double barrelTop = barrel.getY() - barrel.getImage().getHeight()/2;
            double barrelBottom = barrel.getY() + barrel.getImage().getHeight()/2;
            
            // Extra safety checks to prevent infinite scoring:
            // 1. Must not be standing on the ground when near the barrel
            // 2. Must be actually moving (not standing still)
            // 3. Must have some minimum vertical movement
            boolean isOnSamePlatformAsBarrel = Math.abs(currentBottom - barrelBottom) < 40;
            boolean hasSignificantVerticalMovement = Math.abs(currentBottom - oldBottomY) >= 0.5; // MORE FORGIVING: reduced from 1.0
            
            // MORE FORGIVING: Less strict check for being above the barrel
            boolean wasAbove = oldBottomY < barrelTop + 10; // Added tolerance
            
            // MORE FORGIVING: Allow for more generous downward movement check
            boolean movedDownward = currentBottom >= oldBottomY - 3; // Increased tolerance
            
            // ADJUSTED: More consistent horizontal alignment checking
            boolean horizontallyAligned = Math.abs(position.x - barrel.getX()) <= 25; // Reduced from 30 to be more precise
            boolean verticallyAligned = Math.abs(currentBottom - barrelTop) <= 20; // Reduced from 25 to be more precise
            
            // FIXED: Require more clearance to prevent scoring on standing barrels
            boolean verticallyAboveEnough = currentBottom < barrelBottom - 5; // Increased from 3 back to 5
            
            // Don't allow scoring when standing still on same level as barrel
            boolean validJumpingState = (!onGround || !isOnSamePlatformAsBarrel) && hasSignificantVerticalMovement;
            
            // Count barrels that are candidates for scoring (in proper range)
            if (horizontallyAligned && verticallyAligned) {
                barrelsInRange++;
                
                // Check for near misses - barrels that should score but are missing one condition
                boolean almostScored = horizontallyAligned && 
                               (wasAbove || verticallyAboveEnough) && 
                               movedDownward && 
                               validJumpingState && 
                               !nearRecentLadder && 
                               barrel.canBeScoredAgain();
                               
                if (almostScored) {
                    barrelsNearMissing++;
                    System.out.println("⚠️ NEAR MISS - Barrel at (" + barrel.getX() + "," + barrel.getY() + "):");
                    
                    // Only print conditions that are false
                    if (!wasAbove && !verticallyAboveEnough) System.out.println("  ❌ wasAbove/verticallyAboveEnough: false");
                    if (!movedDownward) System.out.println("  ❌ movedDownward: false");
                    if (!horizontallyAligned) System.out.println("  ❌ horizontallyAligned: false");
                    if (!validJumpingState) System.out.println("  ❌ validJumpingState: false");
                    if (nearRecentLadder) System.out.println("  ❌ nearRecentLadder: true");
                    if (!barrel.canBeScoredAgain()) System.out.println("  ❌ canBeScoredAgain: false");
                }
            }
            
            // Simplified debug output to focus only on what's relevant
            System.out.println("🛢️ Checking barrel at (" + barrel.getX() + "," + barrel.getY() + ")");
            
            // NEW: Must require actual jumping motion, improved condition checks
            if ((wasAbove || verticallyAboveEnough) && 
                movedDownward && 
                horizontallyAligned && 
                validJumpingState && 
                barrel.canBeScoredAgain() && 
                !nearRecentLadder) {
                
                jumpedBarrels++;
                barrel.markScored();
                // Add to our per-jump tracking
                jumpedThisJump.add(barrel);
                System.out.println("✅ JUMP scored over barrel at (" + barrel.getX() + "," + barrel.getY() + "), total jumps: " + jumpedBarrels);
                // Break after scoring one barrel to prevent multi-scoring in same frame
                break;
            } else {
                // Only print failed conditions to reduce noise
                System.out.println("  ❌ NO SCORE - Failed conditions:");
                if (!wasAbove && !verticallyAboveEnough) System.out.println("    - Not above barrel");
                if (!movedDownward) System.out.println("    - Not moving downward");
                if (!horizontallyAligned) System.out.println("    - Not horizontally aligned");
                if (!validJumpingState) System.out.println("    - Not in valid jumping state");
                if (nearRecentLadder) System.out.println("    - Too close to recently used ladder");
                if (!barrel.canBeScoredAgain()) System.out.println("    - Barrel already scored");
            }
        }
        
        if (barrelsInRange > 0) {
            System.out.println("🔍 " + barrelsInRange + " barrels were in range for scoring checks");
        }
        
        if (barrelsNearMissing > 0) {
            System.out.println("⚠️ " + barrelsNearMissing + " barrels were near misses");
        }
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
        this.barrels = barrels;
        
        // Only check physical collisions
        for (Barrel barrel : barrels) {
            if (intersects(barrel)) {
                if (hasHammer && !barrel.isDestroyed()) {
                    // Destroy barrel with hammer
                    barrel.destroy();
                    destroyedBarrels++;
                } else if (!hasHammer) {
                    // Game over handled in ShadowDonkeyKong class
                }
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
     * Calculates and returns the final score
     * 100 points per destroyed barrel, 50 points per jumped barrel
     */
    public int getFinalScore() {
        return destroyedBarrels * 100 + jumpedBarrels * 50;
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
        isOnLadder = false;
        
        // Find the best ladder to interact with
        Ladder bestLadder = findBestLadder(input);
        
        if (bestLadder != null) {
            canClimb = true;
            isOnLadder = intersects(bestLadder);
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
        boolean wasClimbing = isClimbing;
        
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
        
        // Store reference to current ladder when climbing
        if (isClimbing && bestLadder != null) {
            lastUsedLadder = bestLadder;
        }
        
        // Clear ladder reference if not climbing for a while
        if (!isClimbing && wasClimbing) {
            // Start cooldown but keep ladder reference for proximity check
            climbingCooldownFrames = 10;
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
            
                // 💥 Stabilize if standing on platform after ladder climb
                for (Platform platform : platforms) {
                    if (isStandingOn(platform)) {
                        snapToTopOfPlatform(platform);
                        break;
                    }
                }
            
                // 💥 Also clear jump tracking when exiting ladder
                if (!jumpedThisJump.isEmpty()) {
                    System.out.println("Clearing " + jumpedThisJump.size() + " barrels because of ladder dismount stabilization");
                    jumpedThisJump.clear();
                }
            }            
        }
    }

    /**
     * Returns whether Mario is currently climbing a ladder
     */
    public boolean isClimbing() {
        return isClimbing;
    }

    /**
     * Checks if Mario is near any ladder in the game
     * Now checks both horizontal proximity and vertical alignment
     */
    private boolean isNearAnyLadder() {
        for (Ladder ladder : ladders) {
            double horizontalDistance = Math.abs(position.x - ladder.getX());
            
            // Only consider ladders that are horizontally close
            if (horizontalDistance < LADDER_SCORING_EXCLUSION_ZONE) {
                // Check if Mario is vertically aligned with the ladder
                double marioBottom = position.y + getImage().getHeight() / 2.0;
                double ladderTop = ladder.getY() - ladder.getImage().getHeight() / 2.0;
                double ladderBottom = ladder.getY() + ladder.getImage().getHeight() / 2.0;
                
                // Only count as "near" if Mario is vertically aligned with the ladder
                if (marioBottom >= ladderTop - 10 && marioBottom <= ladderBottom + 10) {
                    // Debug which ladder is causing the proximity detection
                    System.out.println("🪜 Near ladder at (" + ladder.getX() + "," + ladder.getY() + 
                                      "), distance: " + horizontalDistance + "px");
                    return true;
                }
            }
        }
        return false;
    }
}