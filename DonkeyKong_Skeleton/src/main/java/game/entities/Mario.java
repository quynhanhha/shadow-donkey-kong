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

    private static final double GRAVITY = 0.2;
    private static final double MAX_FALL_SPEED = 10;
    private double PLATFORM_BUFFER;
    private double COLLISION_TOLERANCE;

    private static final Image SPRITE_LEFT = new Image("res/mario_left.png");
    private static final Image SPRITE_RIGHT = new Image("res/mario_right.png");
    
    private double velocityY = 0;
    private double velocityX = 0;
    private boolean onGround = false;
    private boolean facingRight = true;
    private double moveSpeed = 5.0;
    private List<Platform> platforms; 

    private boolean hasHammer = false;

    private int destroyedBarrels = 0;
    private int jumpedBarrels = 0;

    private static final Image HAMMER_RIGHT = new Image("res/mario_hammer_right.png");
    private static final Image HAMMER_LEFT = new Image("res/mario_hammer_left.png");

    public boolean hasHammer() {
        return hasHammer;
    }

    public void collectHammer() {
        hasHammer = true;
    }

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

    @Override
    public void update(Input input) {
        handleInput(input);             
        applyGravity();                 
        moveVertically();              
        checkPlatformCollision(platforms); 
        moveHorizontally();           
        updateSprite(); 
    }

    private void handleInput(Input input) {
        boolean left = input.isDown(Keys.LEFT);
        boolean right = input.isDown(Keys.RIGHT);
    
        if (left && !right) {
            velocityX = -moveSpeed;
            facingRight = false;
        } else if (right && !left) {
            velocityX = moveSpeed;
            facingRight = true;
        } else {
            velocityX = 0;  // Only if no direction held
        }
    
        if (input.wasPressed(Keys.SPACE) && onGround) {
            velocityY = -5;
            onGround = false;
        }
    }
    

    private void applyGravity() {
        if (!onGround) {
            velocityY = Math.min(velocityY + GRAVITY, MAX_FALL_SPEED);
        }
    }

    private void moveVertically() {
        position = new Point(position.x, position.y + velocityY);
    }

    private void moveHorizontally() {
        double newX = position.x + velocityX;
    
        double halfWidth = getImage().getWidth() / 2.0;
        double screenWidth = Config.getAppInt("window.width");
    
        // Prevent going off-screen to the left
        if (newX - halfWidth < 0) {
            newX = halfWidth;
        }
    
        // Prevent going off-screen to the right
        if (newX + halfWidth > screenWidth) {
            newX = screenWidth - halfWidth;
        }
    
        position = new Point(newX, position.y);
    }    

    private void updateSprite() {
        if (hasHammer) {
            image = facingRight ? HAMMER_RIGHT : HAMMER_LEFT;
        } else {
            image = facingRight ? SPRITE_RIGHT : SPRITE_LEFT;
        }
    }

    public void checkPlatformCollision(List<Platform> platforms) {
        this.platforms = platforms;
        onGround = false;

        for (Platform platform : platforms) {
            if (isStandingOn(platform)) {
                double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
                double marioHalfHeight = getImage().getHeight() / 2.0;
                double expectedY = platformTop - marioHalfHeight;
                
                position = new Point(position.x, expectedY);
                velocityY = 0;
                onGround = true;
                break;
            }
        }

        // Detect fall below the screen (but don't auto-snap)
        double screenBottom = Config.getAppInt("window.height");
        
        if (position.y > screenBottom + 200) {
            Platform lowest = platforms.get(0);
            for (Platform p : platforms) {
                if (p.getY() > lowest.getY()) lowest = p;
            }
            
            position = new Point(lowest.getX(), lowest.getY() - getImage().getHeight() / 2.0);
            velocityY = 0;
            onGround = true;
        }
    }    

    private boolean isStandingOn(Platform platform) {
        double marioBottom = position.y + getImage().getHeight() / 2.0;
        double platformTop = platform.getY() - platform.getImage().getHeight() / 2.0;
        double marioLeft = position.x - getImage().getWidth() / 2.0;
        double marioRight = position.x + getImage().getWidth() / 2.0;
        double platformLeft = platform.getX() - platform.getImage().getWidth() / 2.0;
        double platformRight = platform.getX() + platform.getImage().getWidth() / 2.0;
    
        boolean horizontallyAligned = marioRight > platformLeft && marioLeft < platformRight;
        
        // Make vertical check more strict - only detect when actually landing on top
        boolean verticallyAligned = Math.abs(marioBottom - platformTop) <= PLATFORM_BUFFER;
        
        // Only consider it a collision if we're falling (not rising)
        boolean movingDownward = velocityY >= 0;
    
        if (!movingDownward) return false;
        if (!horizontallyAligned) return false;
        if (!verticallyAligned) return false;
        return true;
    }
    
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

    public void checkBarrelCollisions(List<Barrel> barrels) {
        for (Barrel barrel : barrels) {
            boolean overlapping = intersects(barrel);
    
            if (overlapping && hasHammer && !barrel.isDestroyed()) {
                barrel.destroy();
                destroyedBarrels++;
            } else if (overlapping && !hasHammer) {
                // Game over logic handled in ShadowDonkeyKong class
            } else if (isJumpingOver(barrel) && !barrel.hasBeenJumpedOver()) {
                barrel.setJumpedOver();
                jumpedBarrels++;
            }
        }
    }
    
    public boolean intersects(GameObject other) {
        return intersects(other, 2.0, 2.0); 
    }
    
    private boolean isJumpingOver(Barrel barrel) {
        double marioBottom = position.y + image.getHeight() / 2.0;
        double barrelTop = barrel.getY() - barrel.getImage().getHeight() / 2.0;
        boolean falling = velocityY > 0;
        boolean horizontallyAligned = position.x + image.getWidth() / 2.0 > barrel.getX() - barrel.getImage().getWidth() / 2.0
                                    && position.x - image.getWidth() / 2.0 < barrel.getX() + barrel.getImage().getWidth() / 2.0;
    
        return falling && horizontallyAligned && marioBottom < barrelTop;
    }    

}
