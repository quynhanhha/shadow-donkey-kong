package game.core;

import bagel.Image;
import bagel.Input;
import bagel.util.Point;
import java.util.List;
import game.entities.Platform;

/**
 * Abstract base class for all game objects.
 * Encapsulates position and rendering logic.
 */
public abstract class GameObject {
    protected Point position;
    protected Image image;

    public GameObject(String imagePath, double x, double y) {
        this.image = new Image(imagePath);
        this.position = new Point(x, y);
    }

    public void render() {
        image.draw(position.x, position.y);
    }

    public void update(Input input) {
        // Optional override in subclasses
    }

    public double getX() {
        return position.x;
    }

    public double getY() {
        return position.y;
    }

    public Point getPosition() {
        return position;
    }

    public Image getImage() {
        return image;
    }
    
    /**
     * Check if this object overlaps with another object horizontally
     */
    protected boolean isHorizontallyOverlapping(GameObject other) {
        double thisLeft = position.x - image.getWidth() / 2.0;
        double thisRight = position.x + image.getWidth() / 2.0;
        double otherLeft = other.position.x - other.image.getWidth() / 2.0;
        double otherRight = other.position.x + other.image.getWidth() / 2.0;
        
        return thisRight > otherLeft && thisLeft < otherRight;
    }
    
    /**
     * Check if this object is close to standing on top of another object
     */
    protected boolean isCloseToTopOf(GameObject other, double tolerance) {
        double thisBottom = position.y + image.getHeight() / 2.0;
        double otherTop = other.position.y - other.image.getHeight() / 2.0;
        
        return Math.abs(thisBottom - otherTop) < tolerance;
    }
    
    /**
     * Snap this object to stand on top of a platform
     */
    public void snapToPlatform(List<Platform> platforms) {
        double objectBottom = position.y + image.getHeight() / 2.0;
    
        Platform candidate = platforms.stream()
            .filter(p -> isHorizontallyOverlapping(p))
            .filter(p -> {
                double top = p.getY() - p.getImage().getHeight() / 2.0;
                return top >= objectBottom;
            })
            .min((p1, p2) -> {
                double top1 = p1.getY() - p1.getImage().getHeight() / 2.0;
                double top2 = p2.getY() - p2.getImage().getHeight() / 2.0;
                return Double.compare(top1, top2);
            })
            .orElse(null);
    
        if (candidate != null) {
            double top = candidate.getY() - candidate.getImage().getHeight() / 2.0;
            position = new Point(position.x, top - image.getHeight() / 2.0);
        }
    }
    
    public boolean intersects(GameObject other, double xMargin, double yMargin) {
        double dx = Math.abs(position.x - other.getX());
        double dy = Math.abs(position.y - other.getY());
        return dx < (image.getWidth() / 2.0 + other.getImage().getWidth() / 2.0 - xMargin)
            && dy < (image.getHeight() / 2.0 + other.getImage().getHeight() / 2.0 - yMargin);
    }    
}
