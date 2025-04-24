package game.entities;

import bagel.Image;
import bagel.util.Point;
import game.core.GameObject;

public class Hammer extends GameObject {
    private boolean collected = false;

    public Hammer(double x, double y) {
        super("res/hammer.png", x, y);
    }

    public void update(Mario mario) {
        if (!collected && intersects(mario)) {
            collected = true;
            mario.collectHammer();
        }
    }

    @Override
    public void render() {
        if (!collected) {
            super.render();
        }
    }

    private boolean intersects(GameObject other) {
        double dx = Math.abs(position.x - other.getX());
        double dy = Math.abs(position.y - other.getY());
        return dx < (image.getWidth() / 2.0 + other.getImage().getWidth() / 2.0)
            && dy < (image.getHeight() / 2.0 + other.getImage().getHeight() / 2.0);
    }
}
