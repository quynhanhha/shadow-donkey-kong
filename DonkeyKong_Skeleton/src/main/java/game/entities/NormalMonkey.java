package game.entities;

import bagel.Image;
import bagel.util.Point;
import game.core.Config;
import game.core.GameObject;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class NormalMonkey extends GameObject {
    private static final Image MONKEY_LEFT = new Image("res/normal_monkey_left.png");
    private static final Image MONKEY_RIGHT = new Image("res/normal_monkey_right.png");    

    protected final List<Integer> route;
    protected int routeIndex = 0;
    protected double walked = 0;

    protected boolean facingRight;
    protected boolean destroyed = false;
    protected List<Platform> platforms;

    protected static final double SPEED = 0.5;

    public NormalMonkey(double x, double y, String direction, String routeStr) {
        super(direction.equals("right") ? "res/normal_monkey_right.png" : "res/normal_monkey_left.png", x, y);
        this.facingRight = direction.equals("right");
        this.route = Arrays.stream(routeStr.split(","))
                           .map(String::trim)
                           .map(Integer::parseInt)
                           .collect(Collectors.toList());
        updateImage();
    }

    public void setPlatforms(List<Platform> platforms) {
        this.platforms = platforms;
    }

    public void update() {
        if (destroyed) return;
        
        // Move
        double dx = facingRight ? SPEED : -SPEED;
        position = new Point(position.x + dx, position.y);
        walked += Math.abs(dx);

        // Check if current route segment is done
        if (walked >= route.get(routeIndex)) {
            walked = 0;
            facingRight = !facingRight;
            updateImage();
            routeIndex = (routeIndex + 1) % route.size();
        }

        // Optional: screen edge bounce
        double halfWidth = image.getWidth() / 2.0;
        double screenW = Config.getAppInt("window.width");
        if ((position.x - halfWidth <= 0 && !facingRight) ||
            (position.x + halfWidth >= screenW && facingRight)) {
            // Reverse immediately
            walked = 0;
            facingRight = !facingRight;
            updateImage();
            // Don't advance routeIndex; treat as bounce
        }

        //snapToPlatform(platforms);

        boolean standing = platforms.stream().anyMatch(p -> isHorizontallyOverlapping(p) && isCloseToTopOf(p, 5.0));

        if (!standing) {
            handleNoPlatformBelow(platforms);
        }

        snapToPlatform(platforms);
    }

    public void destroy() {
        destroyed = true;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public void render() {
        if (!destroyed) {
            super.render();
        }
    }

    public boolean intersectsMario(Mario mario) {
        return intersects(mario, 5.0, 5.0);
    }

    public void flipDirection() {
        walked = 0;
        routeIndex = (routeIndex + 1) % route.size();
        facingRight = !facingRight;
        updateImage();
    }
    
    protected void updateImage() {
        image = facingRight ? MONKEY_RIGHT : MONKEY_LEFT;
    }    
    
    @Override
    protected void handleNoPlatformBelow(List<Platform> platforms) {
        // When no platform is found below, flip direction
        flipDirection();
    }
}
