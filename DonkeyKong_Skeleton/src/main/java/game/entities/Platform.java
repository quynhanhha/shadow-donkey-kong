package main.java.game.entities;

import main.java.game.core.GameObject;

/**
 * A platform that other entities can land on.
 */
public class Platform extends GameObject {
    public Platform(double x, double y) {
        super("res/platform.png", x, y); 
    }

    public double getHeight() {
        return image.getHeight();
    }
}
