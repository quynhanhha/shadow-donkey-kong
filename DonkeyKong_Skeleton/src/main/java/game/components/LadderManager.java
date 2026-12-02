package game.components;

import bagel.Input;
import bagel.Keys;
import bagel.util.Point;
import game.core.GameObject;
import game.entities.Ladder;
import game.entities.Platform;
import java.util.List;

/**
 * Manages ladder interaction for game entities.
 */
public class LadderManager {
    private GameObject owner;
    private List<Ladder> ladders;
    private List<Platform> platforms;
    private PhysicsComponent physics;
    
    private boolean isClimbing = false;
    private boolean canClimb = false;
    private boolean isOnLadder = false;
    private static final double CLIMB_SPEED = 2.0;
    private static final double LADDER_DETECT_TOLERANCE = 15.0;
    private Ladder lastUsedLadder = null;
    private static final double LADDER_SCORING_EXCLUSION_ZONE = 20.0;
    
    public LadderManager(GameObject owner, List<Ladder> ladders, List<Platform> platforms, PhysicsComponent physics) {
        this.owner = owner;
        this.ladders = ladders;
        this.platforms = platforms;
        this.physics = physics;
    }
    
    /**
     * Updates the ladder interaction based on input
     */
    public void update(Input input) {
        if (!canClimb || ladders.isEmpty()) {
            return;
        }
        
        Ladder bestLadder = findNearestLadder();
        if (bestLadder == null) {
            return;
        }
        
        double marioBottom = owner.getY() + owner.getImage().getHeight() / 2.0;
        double ladderTop = bestLadder.getY() - bestLadder.getImage().getHeight() / 2.0;
        double ladderBottom = bestLadder.getY() + bestLadder.getImage().getHeight() / 2.0;
        
        boolean atBottomOfLadder = Math.abs(marioBottom - ladderBottom) < LADDER_DETECT_TOLERANCE && physics.isOnGround();
        boolean atTopOfLadder = Math.abs(marioBottom - ladderTop) < LADDER_DETECT_TOLERANCE && physics.isOnGround();
        boolean onLadder = owner.intersects(bestLadder, 0.0, 0.0);
        
        if (input.isDown(Keys.DOWN) && marioBottom > ladderBottom - 1.0) {
            isClimbing = false;
            physics.setVelocityY(0);
            return;
        }
        
        // Handle climbing up
        if (input.isDown(Keys.UP) && (atBottomOfLadder || onLadder)) {
            isClimbing = true;
            physics.setVelocityY(-CLIMB_SPEED);
            owner.setPosition(new Point(bestLadder.getX(), owner.getY()));
            lastUsedLadder = bestLadder;
            return;
        }
        
        // Handle climbing down
        if (input.isDown(Keys.DOWN)) {
            if (atTopOfLadder) {
                isClimbing = true;
                physics.setOnGround(false);  
                physics.setVelocityY(CLIMB_SPEED);
                owner.setPosition(new Point(bestLadder.getX(), ladderTop + 1.0));
                lastUsedLadder = bestLadder;
                return;
            }
            else if (onLadder) {
                isClimbing = true;
                physics.setVelocityY(CLIMB_SPEED);
                owner.setPosition(new Point(bestLadder.getX(), owner.getY()));
                lastUsedLadder = bestLadder;
                return;
            }
        }
        
        if (isClimbing && (input.isDown(Keys.LEFT) || input.isDown(Keys.RIGHT))) {
            isClimbing = false;
            return;
        }

        if (onLadder && isClimbing && !input.isDown(Keys.UP) && !input.isDown(Keys.DOWN)) {
            physics.setVelocityY(0);
            owner.setPosition(new Point(bestLadder.getX(), owner.getY()));
            return;
        }
        
        if (isClimbing && physics.getVelocityY() > 0) {
            for (Platform platform : platforms) {
                if (physics.isStandingOn(platform)) {
                    physics.snapToTopOfPlatform(platform);
                    isClimbing = false;
                    return;
                }
            }
        }
        
        if (isClimbing) {
            boolean stillOnLadder = false;
            for (Ladder ladder : ladders) {
                boolean aligned = getCenter() >= ladder.getLeft() && getCenter() <= ladder.getRight();
                boolean touching = owner.intersects(ladder, 0.0, 0.0);
                if (aligned && touching) {
                    stillOnLadder = true;
                    break;
                }
            }
            
            if (!stillOnLadder) {
                isClimbing = false;
            
                for (Platform platform : platforms) {
                    if (physics.isStandingOn(platform)) {
                        physics.snapToTopOfPlatform(platform);
                        break;
                    }
                }
            }            
        }
    }
    
    /**
     * Find the nearest ladder to interact with
     */
    private Ladder findNearestLadder() {
        Ladder bestLadder = null;
        double bestDistance = Double.MAX_VALUE;
        
        for (Ladder ladder : ladders) {
            double distance = Math.abs(getCenter() - ladder.getX());
            
            // Check if horizontally aligned with ladder
            if (distance < LADDER_DETECT_TOLERANCE) {
                if (bestLadder == null || distance < bestDistance) {
                    bestLadder = ladder;
                    bestDistance = distance;
                }
            }
        }
        
        return bestLadder;
    }
    
    /**
     * Gets the center x-coordinate of the owner
     */
    private double getCenter() {
        return owner.getX();
    }
    
    /**
     * Checks if owner is near any ladder in the game
     */
    public boolean isNearAnyLadder() {
        for (Ladder ladder : ladders) {
            double horizontalDistance = Math.abs(owner.getX() - ladder.getX());
            
            if (horizontalDistance < LADDER_SCORING_EXCLUSION_ZONE) {
                double ownerBottom = owner.getY() + owner.getImage().getHeight() / 2.0;
                double ladderTop = ladder.getY() - ladder.getImage().getHeight() / 2.0;
                double ladderBottom = ladder.getY() + ladder.getImage().getHeight() / 2.0;
                
                if (ownerBottom >= ladderTop - 10 && ownerBottom <= ladderBottom + 10) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Checks if a position is near the last used ladder
     */
    public boolean isPositionNearRecentLadder(double x, double y) {
        if (lastUsedLadder == null) {
            return false;
        }
        
        double horizontalDistance = Math.abs(x - lastUsedLadder.getX());
        if (horizontalDistance < LADDER_SCORING_EXCLUSION_ZONE) {
            double posBottom = y;
            double ladderTop = lastUsedLadder.getY() - lastUsedLadder.getImage().getHeight() / 2.0;
            double ladderBottom = lastUsedLadder.getY() + lastUsedLadder.getImage().getHeight() / 2.0;
            
            return posBottom >= ladderTop - LADDER_SCORING_EXCLUSION_ZONE && 
                   posBottom <= ladderBottom + LADDER_SCORING_EXCLUSION_ZONE;
        }
        return false;
    }
    
    // Getters and setters
    public void setLadders(List<Ladder> ladders) {
        this.ladders = ladders;
    }
    
    public boolean isClimbing() {
        return isClimbing;
    }
    
    public void setCanClimb(boolean canClimb) {
        this.canClimb = canClimb;
    }
    
    public Ladder getLastUsedLadder() {
        return lastUsedLadder;
    }
}
