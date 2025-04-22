package game.core;

import bagel.Image;
import bagel.Input;
import bagel.util.Point;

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
}
