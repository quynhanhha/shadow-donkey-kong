package game.components;

import game.core.GameObject;
import game.entities.Barrel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages scoring logic for the game.
 * Handles barrel jumping detection and score calculation.
 */
public class ScoreComponent {
    private static final double JUMP_OVER_X_TOLERANCE = 5.0;
    /** Points for jumping over a barrel */
    public static final int BARREL_JUMP_POINTS = 30;
    /** Points for destroying a barrel with the hammer */
    public static final int BARREL_DESTROY_POINTS = 100;
    
    private GameObject owner;
    private int finalScore = 0;
    private int destroyedBarrels = 0;
    private int jumpedBarrels = 0;
    private double prevBottomY = 0;
    private Set<Barrel> jumpedThisJump = new HashSet<>();
    private boolean jumpedRecently = false;
    private static final int JUMP_RECENT_FRAMES = 40;
    private int jumpRecentCounter = 0;
    private double jumpStartX = 0;
    private LadderManager ladderManager;
    private PhysicsComponent physics;
    
    // Track the current jump state
    private boolean inJump = false;
    private boolean jumpScored = false;
    private static final int JUMP_COOLDOWN = 60; // Frames before a new jump can be scored
    private int jumpCooldownCounter = 0;
    
    public ScoreComponent(GameObject owner, PhysicsComponent physics, LadderManager ladderManager) {
        this.owner = owner;
        this.physics = physics;
        this.ladderManager = ladderManager;
        this.prevBottomY = owner.getY() + owner.getImage().getHeight() / 2.0;
    }
    
    /**
     * Awards points for jumping over barrels
     */
    public void awardJumpPoints(List<Barrel> barrels) {
        double currentBottom = physics.getBottomY();
        
        // Decrement cooldown counter
        if (jumpCooldownCounter > 0) {
            jumpCooldownCounter--;
        }
        
        // Track jump state
        boolean isJumping = !physics.isOnGround();
        boolean movingUpward = prevBottomY > currentBottom;
        boolean significantMovement = Math.abs(prevBottomY - currentBottom) > 2.0;
        
        // Detect start of a new jump
        if (isJumping && movingUpward && significantMovement && !inJump) {
            inJump = true;
            jumpScored = false;
            jumpedThisJump.clear();
        }
        
        // Detect end of jump (landing)
        if (physics.isOnGround() && inJump) {
            inJump = false;
        }
        
        // Only process scoring if in an active jump, not scored yet, and cooldown expired
        if (inJump && !jumpScored && jumpCooldownCounter <= 0) {
            // Skip jump scoring in certain cases
            if (shouldSkipJumpScoring()) {
                prevBottomY = currentBottom;
                return;
            }
            
            // Get barrels sorted by proximity
            List<Barrel> sortedBarrels = getSortedBarrelsByProximity(barrels);
            
            for (Barrel barrel : sortedBarrels) {
                if (barrel.isDestroyed() || jumpedThisJump.contains(barrel)) {
                    continue;
                }
                
                // Calculate position relationships
                PositionRelationship relationship = getPositionRelationship(barrel, currentBottom);
                
                boolean properJump = relationship.isOnSamePlatformAsBarrel && 
                                    relationship.hasSignificantVerticalMovement && 
                                    relationship.wasAbove && 
                                    !relationship.movedDownward;
                
                boolean validAlignment = relationship.horizontallyAligned && 
                                       relationship.verticallyAligned && 
                                       relationship.verticallyAboveEnough;
                
                boolean barrelNotNearLadder = !isBarrelNearRecentLadder(barrel);
                
                if ((properJump || validAlignment) && barrelNotNearLadder) {
                    // Mark this barrel as jumped
                    jumpedThisJump.add(barrel);
                    
                    // Award points only once per jump and start cooldown
                    if (!jumpScored) {
                        finalScore += BARREL_JUMP_POINTS;
                        jumpedBarrels++;
                        jumpScored = true;
                        jumpCooldownCounter = JUMP_COOLDOWN;
                    }
                    break; // Exit loop after finding one valid barrel
                }
            }
        }
        
        prevBottomY = currentBottom;
    }
    
    /**
     * Checks if jump scoring should be skipped based on various conditions
     */
    private boolean shouldSkipJumpScoring() {
        // Skip if climbing
        if (ladderManager.isClimbing()) {
            return true;
        }
        
        // Skip if near any ladder (to prevent false positives)
        if (ladderManager.isNearAnyLadder()) {
            return true;
        }
        
        // Skip if just started jumping (need vertical movement to detect jump)
        if (Math.abs(physics.getVelocityY()) < 0.5) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Returns barrels sorted by proximity to owner
     */
    private List<Barrel> getSortedBarrelsByProximity(List<Barrel> barrels) {
        List<Barrel> result = new ArrayList<>(barrels);
        result.sort((b1, b2) -> {
            double d1 = Math.abs(b1.getX() - owner.getX());
            double d2 = Math.abs(b2.getX() - owner.getX());
            return Double.compare(d1, d2);
        });
        return result;
    }
    
    /**
     * Checks if a barrel is on the same vertical layer as owner
     */
    private boolean isOnSameVerticalLayer(Barrel barrel) {
        double ownerBottom = owner.getY() + owner.getImage().getHeight() / 2.0;
        double barrelBottom = barrel.getY() + barrel.getImage().getHeight() / 2.0;
        
        return Math.abs(ownerBottom - barrelBottom) < 20.0;
    }
    
    /**
     * Checks if a barrel is near a ladder that was recently used
     */
    private boolean isBarrelNearRecentLadder(Barrel barrel) {
        double barrelBottom = barrel.getY() + barrel.getImage().getHeight() / 2.0;
        return ladderManager.isPositionNearRecentLadder(barrel.getX(), barrelBottom);
    }
    
    /**
     * Class to store position relationships between owner and a barrel
     */
    private class PositionRelationship {
        boolean isOnSamePlatformAsBarrel;
        boolean hasSignificantVerticalMovement;
        boolean wasAbove;
        boolean movedDownward;
        boolean horizontallyAligned;
        boolean verticallyAligned;
        boolean verticallyAboveEnough;
    }
    
    /**
     * Calculates position relationships between owner and a barrel
     */
    private PositionRelationship getPositionRelationship(Barrel barrel, double currentBottom) {
        PositionRelationship result = new PositionRelationship();
        
        result.isOnSamePlatformAsBarrel = isOnSameVerticalLayer(barrel);
        result.hasSignificantVerticalMovement = Math.abs(prevBottomY - currentBottom) > 2.0;
        result.wasAbove = prevBottomY < barrel.getY() - barrel.getImage().getHeight() / 2.0;
        result.movedDownward = currentBottom > prevBottomY;
        
        // Horizontal alignment check
        double horizontalDistance = Math.abs(barrel.getX() - owner.getX());
        result.horizontallyAligned = horizontalDistance < barrel.getImage().getWidth() + JUMP_OVER_X_TOLERANCE;
        
        // Vertical alignment and position checks
        double ownerTop = owner.getY() - owner.getImage().getHeight() / 2.0;
        double barrelTop = barrel.getY() - barrel.getImage().getHeight() / 2.0;
        result.verticallyAligned = ownerTop < barrelTop;
        result.verticallyAboveEnough = prevBottomY < barrelTop - 5.0;
        
        return result;
    }
    
    /**
     * Adds to the current score
     */
    public void addToScore(int additional) {
        finalScore += additional;
    }
    
    /**
     * Sets the current score
     */
    public void setScore(int newScore) {
        this.finalScore = newScore;
    }
    
    /**
     * Gets the final score
     */
    public int getFinalScore() {
        return finalScore;
    }
    
    /**
     * Increments the count of destroyed barrels
     */
    public void incrementDestroyedBarrels() {
        destroyedBarrels++;
        finalScore += BARREL_DESTROY_POINTS;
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
