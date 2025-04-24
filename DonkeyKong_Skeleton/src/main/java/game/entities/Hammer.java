package game.entities;

import bagel.Image;
import bagel.util.Point;
import game.core.GameObject;

public class Hammer extends GameObject {
    private boolean pickedUp = false;

    public Hammer(double x, double y) {
        super("res/hammer.png", x, y);
    }

    public void pickUp() {
        pickedUp = true;
    }

    public boolean isPickedUp() {
        return pickedUp;
    }

    public void render() {
        if (!pickedUp) {
            image.drawFromTopLeft(position.x - image.getWidth()/2.0, position.y - image.getHeight()/2.0);
        }
    }
}
