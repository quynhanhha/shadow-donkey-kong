package game.entities;

import bagel.Input;
import game.core.GameObject;
import game.components.InputController;
import game.components.LadderManager;
import game.components.PhysicsComponent;
import game.components.PowerUpManager;
import game.components.ScoreComponent;
import game.components.VisualComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents Mario, the main player character.
 *
 * Mario coordinates a set of single-purpose components (physics, input, ladders,
 * scoring, power-ups and visuals). {@link #update(Input)} is the single per-frame
 * entry point; the game loop should not call component logic directly.
 */
public class Mario extends GameObject {
    private static final double COLLISION_MARGIN = 5.0;

    // Components that handle specific functionality
    private final PhysicsComponent physics;
    private final PowerUpManager powerUps;
    private final LadderManager ladderManager;
    private final ScoreComponent scoreSystem;
    private final InputController inputController;
    private final VisualComponent visual;

    // Level object references
    private List<Barrel> barrels = new ArrayList<>();

    // Bullet fired during the most recent update, waiting to be collected by the game loop
    private Bullet firedBullet;

    /**
     * Creates a new Mario instance at the specified position
     */
    public Mario(double x, double y, List<Platform> platforms) {
        super("res/mario_right.png", x, y);

        // Calculate collision parameters
        double platformBuffer = getImage().getHeight() * 0.1;
        double collisionTolerance = getImage().getWidth() * 0.05;

        // Initialize components
        this.physics = new PhysicsComponent(this, platforms, platformBuffer, collisionTolerance);
        this.powerUps = new PowerUpManager();
        this.ladderManager = new LadderManager(this, new ArrayList<>(), platforms, physics);
        this.ladderManager.setCanClimb(true);
        this.scoreSystem = new ScoreComponent(this, physics, ladderManager);
        this.inputController = new InputController(physics, powerUps);
        this.visual = new VisualComponent(this, physics, powerUps);
    }

    /**
     * Updates Mario's state for one frame: input, ladders, movement, scoring and barrel collisions.
     */
    @Override
    public void update(Input input) {
        // Handle user input; firing is collected by the game loop via pollFiredBullet()
        if (inputController.handleInput(input)) {
            firedBullet = tryShoot();
        }

        // Ladder interaction
        ladderManager.update(input);

        // Horizontal movement first, so platform checks below see the final position
        physics.moveHorizontally();

        if (ladderManager.isClimbing()) {
            // Climbing: the ladder manager sets the vertical velocity, no gravity
            physics.moveVertically();
        } else {
            physics.applyGravity();
            physics.moveVertically();
            physics.checkPlatformCollision();
            physics.checkFallBelowScreen();
        }

        // Update visual appearance
        visual.updateSprite();

        // Barrel jump scoring (skips internally while climbing or near ladders)
        scoreSystem.awardJumpPoints(barrels);

        // Hammer destroys barrels on contact
        checkBarrelCollisions(barrels);
    }

    /**
     * Returns whether Mario has the hammer powerup
     */
    public boolean hasHammer() {
        return powerUps.hasHammer();
    }

    /**
     * Gives Mario the hammer powerup
     */
    public void collectHammer() {
        powerUps.collectHammer();
        visual.updateSprite();
    }

    /**
     * Gives Mario the blaster powerup with bullets
     */
    public void collectBlaster(int bullets) {
        powerUps.collectBlaster(bullets);
        visual.updateSprite();
    }

    /**
     * Returns whether Mario has the blaster powerup
     */
    public boolean hasBlaster() {
        return powerUps.hasBlaster();
    }

    /**
     * Returns whether Mario is out of bullets
     */
    public boolean isOutOfBullets() {
        return powerUps.isOutOfBullets();
    }

    /**
     * Returns the bullet fired during the last update, if any, and clears it.
     *
     * @return the newly fired bullet, or null if Mario did not fire this frame
     */
    public Bullet pollFiredBullet() {
        Bullet bullet = firedBullet;
        firedBullet = null;
        return bullet;
    }

    /**
     * Consumes a bullet and creates it in Mario's facing direction, if possible
     */
    private Bullet tryShoot() {
        if (powerUps.hasBlaster() && powerUps.useBullet()) {
            return new Bullet(getX(), getY(), physics.isFacingRight());
        }
        return null;
    }

    /**
     * Destroys barrels Mario touches while holding the hammer
     */
    private void checkBarrelCollisions(List<Barrel> barrels) {
        if (!hasHammer()) {
            return;
        }
        for (Barrel barrel : barrels) {
            if (!barrel.isDestroyed() && intersects(barrel)) {
                barrel.destroy();
                scoreSystem.incrementDestroyedBarrels();
            }
        }
    }

    /**
     * Public collision detection method
     */
    public boolean intersects(GameObject other) {
        return super.intersects(other, COLLISION_MARGIN, COLLISION_MARGIN);
    }

    /**
     * Gets the number of barrels destroyed with hammer
     */
    public int getDestroyedBarrelsCount() {
        return scoreSystem.getDestroyedBarrelsCount();
    }

    /**
     * Gets the number of barrels jumped over
     */
    public int getJumpedBarrelsCount() {
        return scoreSystem.getJumpedBarrelsCount();
    }

    /**
     * Gets the final score
     */
    public int getFinalScore() {
        return scoreSystem.getFinalScore();
    }

    /**
     * Sets whether Mario can climb ladders
     */
    public void setCanClimb(boolean value) {
        ladderManager.setCanClimb(value);
    }

    /**
     * Sets the ladders in the level
     */
    public void setLadders(List<Ladder> ladders) {
        ladderManager.setLadders(ladders);
    }

    /**
     * Sets the barrels in the level
     */
    public void setBarrels(List<Barrel> barrels) {
        this.barrels = barrels;
    }

    /**
     * Adds to Mario's score
     */
    public void addToScore(int additional) {
        scoreSystem.addToScore(additional);
    }

    /**
     * Sets Mario's score
     */
    public void setScore(int newScore) {
        scoreSystem.setScore(newScore);
    }

    /**
     * Returns whether Mario is currently climbing a ladder
     */
    public boolean isClimbing() {
        return ladderManager.isClimbing();
    }

    /**
     * Gets the current bullet count
     */
    public int getBulletCount() {
        return powerUps.getBulletCount();
    }
}
