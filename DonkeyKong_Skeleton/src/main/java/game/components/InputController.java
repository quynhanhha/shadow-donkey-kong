package game.components;

import bagel.Input;
import bagel.Keys;
import game.entities.Bullet;

/**
 * Handles user input for game entities.
 */
public class InputController {
    private PhysicsComponent physics;
    private PowerUpManager powerUps;
    
    public InputController(PhysicsComponent physics, PowerUpManager powerUps) {
        this.physics = physics;
        this.powerUps = powerUps;
    }
    
    /**
     * Processes keyboard input for movement
     * @return True if shoot key was pressed and entity has blaster
     */
    public boolean handleInput(Input input) {
        boolean shootPressed = false;
        
        // Horizontal movement
        if (input.isDown(Keys.LEFT)) {
            physics.setVelocityX(-physics.getMoveSpeed());
            physics.setFacingRight(false);
        } else if (input.isDown(Keys.RIGHT)) {
            physics.setVelocityX(physics.getMoveSpeed());
            physics.setFacingRight(true);
        } else {
            physics.setVelocityX(0);
        }
        
        // Jumping
        if (input.wasPressed(Keys.SPACE)) {
            physics.jump();
        }
        
        // Shooting
        if (input.wasPressed(Keys.S)) {
            shootPressed = powerUps.hasBlaster();
        }
        
        return shootPressed;
    }
}
