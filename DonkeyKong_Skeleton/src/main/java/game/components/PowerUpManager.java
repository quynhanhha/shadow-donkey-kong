package game.components;

import bagel.Image;

/**
 * Manages power-up state for game entities.
 * Handles hammer and blaster power-ups.
 */
public class PowerUpManager {
    private boolean hasHammer = false;
    private boolean hasBlaster = false;
    private int bulletCount = 0;
    
    /**
     * Returns whether entity has the hammer powerup
     */
    public boolean hasHammer() {
        return hasHammer;
    }

    /**
     * Gives entity the hammer powerup
     */
    public void collectHammer() {
        hasHammer = true;
        hasBlaster = false; // hammer overrides blaster
        bulletCount = 0;
    }

    /**
     * Gives entity the blaster powerup with bullets
     */
    public void collectBlaster(int bullets) {
        // If already has a blaster, just add bullets
        if (hasBlaster) {
            bulletCount += bullets;
        } else {
            // First time collecting a blaster
            hasBlaster = true;
            bulletCount = bullets;
            hasHammer = false; // blaster overrides hammer
        }
    }
    
    /**
     * Returns whether entity has the blaster powerup
     */
    public boolean hasBlaster() {
        return hasBlaster;
    }
    
    /**
     * Returns whether entity is out of bullets
     */
    public boolean isOutOfBullets() {
        return bulletCount <= 0;
    }
    
    /**
     * Consumes one bullet if available. The blaster is lost when the last bullet is used.
     * @return true if a bullet was consumed, false if out of bullets
     */
    public boolean useBullet() {
        if (bulletCount > 0) {
            bulletCount--;
            if (bulletCount == 0) {
                hasBlaster = false;
            }
            return true;
        }
        return false;
    }
    
    /**
     * Gets the current bullet count
     */
    public int getBulletCount() {
        return bulletCount;
    }
    
    /**
     * Resets all power-ups
     */
    public void reset() {
        hasHammer = false;
        hasBlaster = false;
        bulletCount = 0;
    }
}
