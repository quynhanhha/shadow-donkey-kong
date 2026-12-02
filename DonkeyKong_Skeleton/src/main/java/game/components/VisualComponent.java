package game.components;

import bagel.Image;
import game.core.GameObject;

/**
 * Manages visual appearance of game entities.
 * Handles sprite selection based on state.
 */
public class VisualComponent {
    // Sprite images
    private static final Image SPRITE_LEFT = new Image("res/mario_left.png");
    private static final Image SPRITE_RIGHT = new Image("res/mario_right.png");
    private static final Image HAMMER_RIGHT = new Image("res/mario_hammer_right.png");
    private static final Image HAMMER_LEFT = new Image("res/mario_hammer_left.png");
    private static final Image BLASTER_RIGHT = new Image("res/mario_blaster_right.png");
    private static final Image BLASTER_LEFT = new Image("res/mario_blaster_left.png");
    
    private GameObject owner;
    private PhysicsComponent physics;
    private PowerUpManager powerUps;
    
    public VisualComponent(GameObject owner, PhysicsComponent physics, PowerUpManager powerUps) {
        this.owner = owner;
        this.physics = physics;
        this.powerUps = powerUps;
    }
    
    /**
     * Updates the entity's sprite based on direction and power-up state
     */
    public void updateSprite() {
        boolean facingRight = physics.isFacingRight();
        
        if (powerUps.hasHammer()) {
            owner.setImage(facingRight ? HAMMER_RIGHT : HAMMER_LEFT);
        } else if (powerUps.hasBlaster()) {
            owner.setImage(facingRight ? BLASTER_RIGHT : BLASTER_LEFT);
        } else {
            owner.setImage(facingRight ? SPRITE_RIGHT : SPRITE_LEFT);
        }
    }
}
